package com.deividapps.hailgames.data

import com.deividapps.hailgames.data.local.toEntity
import com.deividapps.hailgames.data.local.toGame
import com.deividapps.hailgames.data.local.toPost
import com.deividapps.hailgames.data.model.BodyBlock
import com.deividapps.hailgames.data.model.BodyLink
import com.deividapps.hailgames.data.model.CatalogGame
import com.deividapps.hailgames.data.model.DownloadInfo
import com.deividapps.hailgames.data.model.FaqItem
import com.deividapps.hailgames.data.model.Post
import org.junit.Assert.assertEquals
import org.junit.Test

/** Ida e volta modelo -> entidade Room -> modelo sem perder campo. */
class CacheMappingTest {

    @Test
    fun `post completo sobrevive ao cache`() {
        val post = Post(
            slug = "sonic", title = "Sonic", summary = "s", lead = "l",
            date = "2026-12-27", categories = listOf("port-nativo"),
            tags = listOf("Sonic", "ARM64"), featured = true,
            videoId = "zvUGD0IX828", coverPath = null,
            download = DownloadInfo("Baixar", "https://e.org", "Fonte", "https://e.org", "v1", "n"),
            body = listOf(
                BodyBlock.Heading("Requisitos"),
                BodyBlock.Paragraph("texto"),
                BodyBlock.BulletList(listOf("a", "b")),
                BodyBlock.NumberedList(listOf("1", "2")),
                BodyBlock.LinkList(listOf(BodyLink("Site", "https://e.org", "d"))),
            ),
            faq = listOf(FaqItem("q", "a")),
            readingTimeMin = 2, sortOrder = 5,
        )
        assertEquals(post, post.toEntity().toPost())
    }

    @Test
    fun `jogo sobrevive ao cache`() {
        val game = CatalogGame(
            title = "Sonic Rush", videoTitle = "v", videoId = "zvUGD0IX828",
            views = 180, methodKey = "port-nativo", methodLabel = "Port nativo",
            chipRef = "Snapdragon 888+", platformOriginal = "Nintendo DS",
            description = "d", tags = listOf("Sonic"), sortOrder = 1,
        )
        assertEquals(game, game.toEntity().toGame())
    }
}
