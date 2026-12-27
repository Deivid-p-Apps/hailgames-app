package com.deividapps.hailgames.data.remote

import com.deividapps.hailgames.data.model.CatalogGame
import com.deividapps.hailgames.data.model.HailJson
import com.deividapps.hailgames.data.model.Post
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

/**
 * Cliente PostgREST minimo sobre OkHttp.
 *
 * Por que OkHttp + kotlinx.serialization (e nao Ktor): sao dois GETs
 * publicos sem auth de usuario; OkHttp ja entra no app pelo Coil
 * (coil-network-okhttp), entao nao pagamos um segundo motor HTTP.
 * A chave publishable vai so no header `apikey` (recomendacao do
 * PROJECT.md); nenhuma credencial vai em URL ou log.
 */
class SupabaseApi(
    private val client: OkHttpClient = defaultClient(),
) {
    suspend fun fetchPosts(): List<Post> {
        val url = "${SupabaseConfig.REST_URL}/${SupabaseConfig.POSTS_TABLE}".toHttpUrl()
            .newBuilder()
            .addQueryParameter("select", "*")
            .addQueryParameter("status", "eq.published")
            .addQueryParameter("order", "published_at.desc,sort_order.asc")
            .build()
        return HailJson.parsePosts(get(url.toString()))
    }

    suspend fun fetchGames(): List<CatalogGame> {
        val url = "${SupabaseConfig.REST_URL}/${SupabaseConfig.GAMES_TABLE}".toHttpUrl()
            .newBuilder()
            .addQueryParameter("select", "*")
            .addQueryParameter("order", "sort_order.asc")
            .build()
        return HailJson.parseGames(get(url.toString()))
    }

    private suspend fun get(url: String): String = withContext(Dispatchers.IO) {
        val request = Request.Builder()
            .url(url)
            .header("apikey", SupabaseConfig.PUBLISHABLE_KEY)
            .header("Accept", "application/json")
            .build()
        client.newCall(request).execute().use { response ->
            val body = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                // Mensagem sem corpo da resposta: erro do servidor nao
                // precisa (nem deve) vazar detalhe para a UI/log.
                throw IOException("Supabase respondeu HTTP ${response.code}")
            }
            body
        }
    }

    companion object {
        fun defaultClient(): OkHttpClient = OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .build()
    }
}
