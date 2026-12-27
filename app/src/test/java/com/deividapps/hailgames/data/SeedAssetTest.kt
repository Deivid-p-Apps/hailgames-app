package com.deividapps.hailgames.data

import com.deividapps.hailgames.data.model.HailJson
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * O seed embutido real (assets/seed.json, gerado de posts.json +
 * catalog-data.js do site) precisa parsear inteiro: 11 posts, 28 jogos.
 */
class SeedAssetTest {

    @Test
    fun `seed real tem 11 posts e 28 jogos`() {
        val candidates = listOf(
            File("src/main/assets/seed.json"),
            File("app/src/main/assets/seed.json"),
        )
        val file = candidates.firstOrNull { it.exists() }
            ?: error("seed.json nao encontrado a partir de ${File(".").absolutePath}")
        val seed = HailJson.parseSeed(file.readText())
        assertEquals(11, seed.posts.size)
        assertEquals(28, seed.games.size)
        assertTrue(seed.posts.all { it.title.isNotBlank() && it.body.isNotEmpty() })
        assertTrue(seed.games.all { it.videoId.isNotBlank() })
        // Biomutant: capa propria do site; Sonic: download oficial.
        val biomutant = seed.posts.first { it.slug == "biomutant-android-3decker-nx" }
        assertTrue(biomutant.coverUrl!!.startsWith("https://hailgames.pages.dev/assets/covers/"))
        val sonic = seed.posts.first { it.slug == "sonic-rush-rescreened-android" }
        assertTrue(sonic.download!!.url.contains("github.com"))
    }
}
