package com.deividapps.hailgames.data

import com.deividapps.hailgames.data.model.CatalogGame
import com.deividapps.hailgames.data.model.Post
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SearchFormattingTest {

    private fun post(
        slug: String,
        title: String,
        tags: List<String> = emptyList(),
        categories: List<String> = emptyList(),
    ) = Post(
        slug = slug, title = title, summary = "", lead = "", date = "2026-12-27",
        categories = categories, tags = tags, featured = false,
        videoId = null, coverPath = null, download = null,
        body = emptyList(), faq = emptyList(), readingTimeMin = 2, sortOrder = 0,
    )

    private fun game(title: String, method: String) = CatalogGame(
        title = title, videoTitle = "", videoId = title.hashCode().toString(),
        views = 0, methodKey = method, methodLabel = method, chipRef = "888+",
        platformOriginal = "PC", description = "", tags = emptyList(), sortOrder = 0,
    )

    @Test
    fun `busca ignora acento e caixa, exige todos os termos`() {
        // A categoria tambem e campo buscavel (rotulo via categoryLabel),
        // entao cada post precisa da sua: com a mesma categoria nos dois,
        // "classicos sonic" casaria legitimamente com o post b.
        val posts = listOf(
            post("a", "Clássicos do Xbox", listOf("hakuX"), listOf("classicos")),
            post("b", "Sonic Rush nativo", categories = listOf("port-nativo")),
        )
        assertEquals(listOf("a"), Search.filterPosts(posts, "classicos xbox").map { it.slug })
        assertEquals(listOf("a"), Search.filterPosts(posts, "HAKUX").map { it.slug })
        assertTrue(Search.filterPosts(posts, "classicos sonic").isEmpty())
        assertEquals(listOf("b"), Search.filterPosts(posts, "port").map { it.slug })
        assertEquals(2, Search.filterPosts(posts, "  ").size)
    }

    @Test
    fun `filtro de metodo do catalogo`() {
        val games = listOf(
            game("Sonic", "port-nativo"),
            game("Village", "machlator"),
            game("Outro", "port-nativo"),
        )
        assertEquals(2, Search.filterGames(games, methodKey = "port-nativo").size)
        assertEquals(3, Search.filterGames(games).size)
        assertEquals(
            listOf("port-nativo", "machlator"),
            Search.availableMethods(games),
        )
    }

    @Test
    fun `formatacao de data leitura e views`() {
        assertEquals("27 de dez. de 2026", Formatting.formatDate("2026-12-27"))
        assertEquals("", Formatting.formatDate(""))
        assertEquals("lixo", Formatting.formatDate("lixo"))
        assertEquals("2 min de leitura", Formatting.readingTime(2))
        assertEquals("1 min de leitura", Formatting.readingTime(1))
        assertEquals("", Formatting.readingTime(0))
        assertEquals("180", Formatting.compactViews(180))
        assertEquals("4,9 mil", Formatting.compactViews(4_877))
        assertEquals("1 mil", Formatting.compactViews(1_000))
        assertEquals("1,2 mi", Formatting.compactViews(1_234_567))
    }

    @Test
    fun `rotulos de categoria e metodo`() {
        assertEquals("Port nativo", Formatting.categoryLabel("port-nativo"))
        assertEquals("Clássicos", Formatting.categoryLabel("classicos"))
        assertEquals("3decker-NX", Formatting.categoryLabel("3decker-nx"))
        assertEquals("Não informado", Formatting.methodLabel("nao-informado"))
        assertEquals("Coisa nova", Formatting.categoryLabel("coisa-nova"))
    }

    @Test
    fun `campo nao informado e escondido pela UI`() {
        assertFalse(Formatting.isInformed("Não informado"))
        assertFalse(Formatting.isInformed("Não informado no vídeo"))
        assertFalse(Formatting.isInformed("Método não informado no vídeo"))
        assertFalse(Formatting.isInformed(""))
        assertTrue(Formatting.isInformed("Snapdragon 888+"))
        assertTrue(Formatting.isInformed("Port nativo — Rescreened"))
    }

    @Test
    fun `texto do catalogo sem linguagem de bastidor`() {
        // Casos reais do seed: procedencia sai, fato e incerteza ficam.
        assertEquals(
            "Gameplay do clássico do Homem-Aranha no celular. " +
                "Método e aparelho não foram detalhados no vídeo.",
            Formatting.userFacingText(
                "Maior hit verificado na extração: gameplay do clássico do " +
                    "Homem-Aranha no celular. A descrição usa a hashtag " +
                    "#PortAndroid, mas não detalha método nem aparelho."
            ),
        )
        assertEquals(
            "Port nativo — Sonic Rush Rescreened",
            Formatting.userFacingText("Port nativo — Sonic Rush Rescreened (na descrição)"),
        )
        assertEquals(
            "hakuX — Xbox Clássico",
            Formatting.userFacingText("hakuX (no título) — Xbox Clássico (na descrição)"),
        )
        assertEquals(
            "Projeto Rescreened junta as duas telas do DS em tela única " +
                "widescreen, sem emulador. Exige cópia própria do jogo, " +
                "Android 10+ e ARM64.",
            Formatting.userFacingText(
                "Projeto Rescreened junta as duas telas do DS em tela única " +
                    "widescreen, sem emulador. Descrição informa: exige cópia " +
                    "própria do jogo, Android 10+ e ARM64."
            ),
        )
        assertEquals(
            "Teste no Moto Edge 30 Fusion com Snapdragon 888+ via Machlator LD.",
            Formatting.userFacingText(
                "Teste no Moto Edge 30 Fusion com Snapdragon 888+ via " +
                    "Machlator LD, conforme título e descrição do vídeo."
            ),
        )
        assertEquals(
            "“PORT ANDROID” no Snapdragon 888+. Método detalhado, ajustes " +
                "e limitações não foram informados.",
            Formatting.userFacingText(
                "O título anuncia “PORT ANDROID” no Snapdragon 888+. " +
                    "A descrição do vídeo está vazia: método detalhado, " +
                    "ajustes e limitações não foram informados."
            ),
        )
        // Texto ja limpo atravessa intacto; vazio continua vazio.
        assertEquals(
            "Gameplay no Android com capítulos (início, gameplay, tutorial).",
            Formatting.userFacingText(
                "Gameplay no Android com capítulos (início, gameplay, tutorial)."
            ),
        )
        assertEquals("", Formatting.userFacingText(""))
    }
}
