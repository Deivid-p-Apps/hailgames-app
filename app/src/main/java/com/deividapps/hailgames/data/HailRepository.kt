package com.deividapps.hailgames.data

import android.content.Context
import com.deividapps.hailgames.data.local.HailDao
import com.deividapps.hailgames.data.local.toEntity
import com.deividapps.hailgames.data.local.toGame
import com.deividapps.hailgames.data.local.toPost
import com.deividapps.hailgames.data.model.CatalogGame
import com.deividapps.hailgames.data.model.HailJson
import com.deividapps.hailgames.data.model.Post
import com.deividapps.hailgames.data.remote.SupabaseApi
import com.deividapps.hailgames.data.remote.SupabaseConfig
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/** Resultado honesto de uma atualizacao: a UI diz exatamente o que houve. */
sealed interface RefreshResult {
    data class Updated(val posts: Int, val games: Int) : RefreshResult
    data object NotConfigured : RefreshResult
    data class Failed(val message: String) : RefreshResult
}

/**
 * Fonte unica de dados: Room (cache) observado pela UI.
 * 1) Primeira abertura: seed embutido entra no cache -> app util sem rede.
 * 2) Atualizar: busca no Supabase e troca o cache atomicamente.
 * Falha de rede nunca apaga o que ja esta na tela.
 */
class HailRepository(
    private val dao: HailDao,
    private val api: SupabaseApi,
    private val seedTextProvider: suspend () -> String,
    private val io: CoroutineDispatcher = Dispatchers.IO,
) {
    val posts: Flow<List<Post>> = dao.observePosts()
        .map { entities -> entities.map { it.toPost() } }

    val games: Flow<List<CatalogGame>> = dao.observeGames()
        .map { entities -> entities.map { it.toGame() } }

    suspend fun ensureSeeded() = withContext(io) {
        val postsMissing = dao.postCount() == 0
        val gamesMissing = dao.gameCount() == 0
        if (postsMissing || gamesMissing) {
            val seed = HailJson.parseSeed(seedTextProvider())
            when {
                postsMissing && gamesMissing -> dao.replaceAll(
                    posts = seed.posts.map { it.toEntity() },
                    games = seed.games.map { it.toEntity() },
                    source = "seed",
                )
                postsMissing -> dao.replacePostsOnly(
                    seed.posts.map { it.toEntity() }, source = "seed",
                )
                else -> dao.replaceGamesOnly(
                    seed.games.map { it.toEntity() }, source = "seed",
                )
            }
        }
    }

    suspend fun refresh(): RefreshResult {
        if (!SupabaseConfig.isConfigured) return RefreshResult.NotConfigured
        return withContext(io) {
            try {
                val posts = api.fetchPosts()
                val games = api.fetchGames()
                when {
                    posts.isEmpty() && games.isEmpty() ->
                        // Resposta vazia nao substitui cache bom (projeto
                        // free pausado/RLS mudado nao pode zerar o app).
                        RefreshResult.Failed(
                            "O servidor respondeu sem conteúdo; mantive o que já estava no aparelho."
                        )
                    posts.isEmpty() -> {
                        // So uma colecao vazia: atualiza a outra e mantem
                        // a boa que ja esta no aparelho.
                        dao.replaceGamesOnly(
                            games.map { it.toEntity() }, source = "supabase",
                        )
                        RefreshResult.Updated(dao.postCount(), games.size)
                    }
                    games.isEmpty() -> {
                        dao.replacePostsOnly(
                            posts.map { it.toEntity() }, source = "supabase",
                        )
                        RefreshResult.Updated(posts.size, dao.gameCount())
                    }
                    else -> {
                        dao.replaceAll(
                            posts = posts.map { it.toEntity() },
                            games = games.map { it.toEntity() },
                            source = "supabase",
                        )
                        RefreshResult.Updated(posts.size, games.size)
                    }
                }
            } catch (e: Exception) {
                RefreshResult.Failed(
                    "Não consegui atualizar agora (${e.message ?: "erro de rede"}). " +
                        "O conteúdo salvo continua disponível."
                )
            }
        }
    }

    companion object {
        /** Seed lido dos assets (gerado por tools/gerar-seed.py). */
        fun seedFromAssets(context: Context): suspend () -> String = {
            withContext(Dispatchers.IO) {
                context.assets.open("seed.json").bufferedReader().use { it.readText() }
            }
        }
    }
}
