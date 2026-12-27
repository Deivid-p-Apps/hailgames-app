package com.deividapps.hailgames.data

import com.deividapps.hailgames.data.model.BodyBlock
import com.deividapps.hailgames.data.model.HailJson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ParsingTest {

    @Test
    fun `post do PostgREST snake_case com jsonb`() {
        val json = """
        [{
          "id": 7, "slug": "sonic-rush", "title": "Sonic Rush",
          "summary": "resumo", "lead": "lead", "post_date": "2026-12-27",
          "categories": ["port-nativo"], "tags": ["Sonic", "ARM64"],
          "featured": true, "status": "published",
          "video_id": "zvUGD0IX828", "cover_path": null,
          "download": {"label":"Baixar","url":"https://example.org/dl",
                       "sourceLabel":"Fonte","sourceUrl":"https://example.org",
                       "version":"v1","note":"nota"},
          "body": [{"t":"h2","text":"Requisitos"},
                   {"t":"ul","items":["Android 10+","ARM64"]},
                   {"t":"links","items":[{"label":"Site","url":"https://example.org","desc":"d"}]}],
          "faq": [{"q":"É emulador?","a":"Não."}],
          "reading_time": 2, "sort_order": 3
        }]
        """.trimIndent()
        val post = HailJson.parsePosts(json).single()
        assertEquals("sonic-rush", post.slug)
        assertEquals("2026-12-27", post.date)
        assertEquals(listOf("port-nativo"), post.categories)
        assertTrue(post.featured)
        assertEquals("https://i.ytimg.com/vi/zvUGD0IX828/hq720.jpg", post.coverUrl)
        assertEquals("https://i.ytimg.com/vi/zvUGD0IX828/hqdefault.jpg", post.coverFallbackUrl)
        assertEquals("https://example.org/dl", post.download?.url)
        assertEquals(3, post.body.size)
        assertTrue(post.body[0] is BodyBlock.Heading)
        assertEquals(listOf("Android 10+", "ARM64"), (post.body[1] as BodyBlock.BulletList).items)
        assertEquals("É emulador?", post.faq.single().question)
        assertEquals(2, post.readingTimeMin)
        assertEquals(3, post.sortOrder)
    }

    @Test
    fun `post do seed camelCase com cover do site`() {
        val json = """
        {"posts": [{
          "slug": "biomutant", "title": "Biomutant", "summary": "", "lead": "",
          "date": "2026-12-27", "categories": ["3decker-nx"], "tags": [],
          "featured": false, "videoId": "-14eYQxl-So",
          "cover": "assets/covers/biomutant.jpg",
          "body": [{"t":"p","text":"texto"}], "faq": [], "readingTime": 2
        }], "games": []}
        """.trimIndent()
        val post = HailJson.parseSeed(json).posts.single()
        assertEquals(
            "https://hailgames.pages.dev/assets/covers/biomutant.jpg",
            post.coverUrl,
        )
        assertEquals("https://www.youtube.com/watch?v=-14eYQxl-So", post.videoUrl)
    }

    @Test
    fun `post sem slug ou titulo e descartado, nao quebra`() {
        val json = """[{"title":"sem slug"},{"slug":"sem-titulo"},
                       {"slug":"ok","title":"OK"}]"""
        val posts = HailJson.parsePosts(json)
        assertEquals(listOf("ok"), posts.map { it.slug })
    }

    @Test
    fun `campos vizinhos - lista como string e jsonb como string`() {
        val json = """
        [{"slug":"x","title":"X","tags":"a, b ,c",
          "body":"[{\"t\":\"p\",\"text\":\"oi\"}]",
          "faq":"[{\"q\":\"q\",\"a\":\"a\"}]"}]
        """.trimIndent()
        val post = HailJson.parsePosts(json).single()
        assertEquals(listOf("a", "b", "c"), post.tags)
        assertEquals("oi", (post.body.single() as BodyBlock.Paragraph).text)
        assertEquals("a", post.faq.single().answer)
        assertNull(post.coverUrl)
        assertNull(post.videoUrl)
    }

    @Test
    fun `jogo do catalogo nas duas grafias`() {
        val seedGame = """
        {"posts":[],"games":[{"title":"Sonic Rush","videoTitle":"v",
          "videoId":"zvUGD0IX828","views":180,"methodKey":"port-nativo",
          "methodLabel":"Port nativo","chipRef":"Snapdragon 888+",
          "platformOriginal":"Nintendo DS","desc":"d","tags":["Sonic"]}]}
        """.trimIndent()
        val fromSeed = HailJson.parseSeed(seedGame).games.single()
        assertEquals("port-nativo", fromSeed.methodKey)
        assertEquals("d", fromSeed.description)
        assertEquals(180L, fromSeed.views)

        val restGame = """
        [{"title":"Sonic Rush","video_title":"v","video_id":"zvUGD0IX828",
          "views":180,"method_key":"port-nativo","method_label":"Port nativo",
          "chip_ref":"Snapdragon 888+","platform_original":"Nintendo DS",
          "description":"d","tags":["Sonic"],"sort_order":1}]
        """.trimIndent()
        val fromRest = HailJson.parseGames(restGame).single()
        assertEquals(fromSeed.title, fromRest.title)
        assertEquals(fromSeed.methodKey, fromRest.methodKey)
        assertEquals(1, fromRest.sortOrder)
    }
}
