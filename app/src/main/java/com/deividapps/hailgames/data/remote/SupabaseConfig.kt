package com.deividapps.hailgames.data.remote

/**
 * Configuracao central do Supabase (unico lugar com ref/chave).
 * Valores reais de supabase/PROJECT.md (projeto "hailgames", sa-east-1),
 * provados em 27/12/2026: GET posts=11, GET catalog_games=28, HTTP 200.
 *
 * A chave publishable e publica por design (vai no app, header `apikey`);
 * RLS so expoe SELECT de posts publicados e do catalogo. NUNCA colocar
 * service_role/secret aqui.
 */
object SupabaseConfig {
    const val PROJECT_REF = "osmyxjvtiaccsgnyxtrc"
    const val BASE_URL = "https://$PROJECT_REF.supabase.co"
    const val REST_URL = "$BASE_URL/rest/v1"
    const val PUBLISHABLE_KEY = "sb_publishable_xFO81M4rzZxykXn9wXeEcQ_XufW6RcT"

    const val POSTS_TABLE = "posts"
    const val GAMES_TABLE = "catalog_games"

    val isConfigured: Boolean
        get() = PROJECT_REF.isNotBlank() && PUBLISHABLE_KEY.startsWith("sb_publishable_")
}
