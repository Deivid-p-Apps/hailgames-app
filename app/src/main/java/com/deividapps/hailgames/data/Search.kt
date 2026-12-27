package com.deividapps.hailgames.data

import com.deividapps.hailgames.data.model.CatalogGame
import com.deividapps.hailgames.data.model.Post
import java.text.Normalizer

/** Busca/filtro puros: sem acento, sem caixa, todos os termos precisam casar. */
object Search {

    fun normalize(text: String): String =
        Normalizer.normalize(text.lowercase(), Normalizer.Form.NFD)
            .replace(Regex("\\p{Mn}+"), "")

    private fun matches(query: String, vararg fields: String): Boolean {
        val terms = normalize(query).split(Regex("\\s+")).filter { it.isNotEmpty() }
        if (terms.isEmpty()) return true
        val haystack = normalize(fields.joinToString(" "))
        return terms.all { it in haystack }
    }

    fun filterPosts(posts: List<Post>, query: String): List<Post> =
        if (query.isBlank()) posts else posts.filter { post ->
            matches(
                query,
                post.title, post.summary, post.lead,
                post.categories.joinToString(" ") { Formatting.categoryLabel(it) },
                post.tags.joinToString(" "),
            )
        }

    fun filterGames(
        games: List<CatalogGame>,
        query: String = "",
        methodKey: String? = null,
    ): List<CatalogGame> = games.filter { game ->
        (methodKey == null || game.methodKey == methodKey) &&
            matches(
                query,
                game.title, game.videoTitle, game.description,
                game.methodLabel, game.chipRef, game.platformOriginal,
                game.tags.joinToString(" "),
            )
    }

    /** Metodos presentes no catalogo, na ordem de utilidade para o filtro
     *  (port nativo primeiro; "nao-informado" por ultimo). */
    fun availableMethods(games: List<CatalogGame>): List<String> {
        val order = listOf(
            "port-nativo", "machlator", "lemon-native", "bachata",
            "hakux", "navegador", "nao-informado",
        )
        val present = games.map { it.methodKey }.toSet()
        return order.filter { it in present } +
            present.filter { it !in order }.sorted()
    }
}
