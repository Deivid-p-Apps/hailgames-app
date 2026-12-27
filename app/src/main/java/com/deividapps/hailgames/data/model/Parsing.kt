package com.deividapps.hailgames.data.model

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.longOrNull

/**
 * Parser tolerante dos dados do Hail Games.
 *
 * Duas fontes com formatos irmaos, nao identicos:
 *  - seed embutido (assets/seed.json): posts no formato do posts.json do
 *    site (camelCase: videoId, readingTime, cover) e jogos no formato do
 *    catalog-data.js (methodKey, chipRef, desc);
 *  - PostgREST/Supabase: colunas snake_case (video_id, reading_time,
 *    cover_path, method_key, description), arrays text[] e jsonb.
 *
 * Em vez de dois DTOs rigidos, um mapeamento manual aceita as duas
 * grafias e tipos vizinhos (array ou string separada por virgula, jsonb
 * como objeto ou como string JSON). Campo desconhecido e ignorado;
 * post sem slug/titulo e descartado (nunca vira item quebrado na UI).
 */
object HailJson {
    val json = Json { ignoreUnknownKeys = true; isLenient = true }

    fun parseSeed(text: String): SeedData {
        val root = json.parseToJsonElement(text).jsonObject
        val posts = (root["posts"] as? JsonArray).orEmpty()
            .mapIndexedNotNull { i, el -> parsePost(el, i) }
        val games = (root["games"] as? JsonArray).orEmpty()
            .mapIndexedNotNull { i, el -> parseGame(el, i) }
        return SeedData(posts, games)
    }

    fun parsePosts(text: String): List<Post> =
        json.parseToJsonElement(text).jsonArray
            .mapIndexedNotNull { i, el -> parsePost(el, i) }

    fun parseGames(text: String): List<CatalogGame> =
        json.parseToJsonElement(text).jsonArray
            .mapIndexedNotNull { i, el -> parseGame(el, i) }

    fun parsePost(element: JsonElement, index: Int = 0): Post? {
        val o = element as? JsonObject ?: return null
        val slug = o.str("slug")?.takeIf { it.isNotBlank() } ?: return null
        val title = o.str("title")?.takeIf { it.isNotBlank() } ?: return null
        return Post(
            slug = slug,
            title = title,
            summary = o.str("summary").orEmpty(),
            lead = o.str("lead").orEmpty(),
            date = o.str("post_date", "date")
                ?: o.str("published_at", "publishedAt")?.take(10)
                ?: "",
            categories = o.strList("categories"),
            tags = o.strList("tags"),
            featured = o.bool("featured") ?: false,
            videoId = o.str("video_id", "videoId"),
            coverPath = o.str("cover_path", "cover"),
            download = parseDownload(o["download"]),
            body = parseBody(o["body"]),
            faq = parseFaq(o["faq"]),
            readingTimeMin = o.int("reading_time", "readingTime") ?: 0,
            sortOrder = o.int("sort_order", "sortOrder") ?: index,
        )
    }

    fun parseGame(element: JsonElement, index: Int = 0): CatalogGame? {
        val o = element as? JsonObject ?: return null
        val title = o.str("title")?.takeIf { it.isNotBlank() } ?: return null
        val videoId = o.str("video_id", "videoId")?.takeIf { it.isNotBlank() } ?: return null
        return CatalogGame(
            title = title,
            videoTitle = o.str("video_title", "videoTitle").orEmpty(),
            videoId = videoId,
            views = o.long("views") ?: 0L,
            methodKey = o.str("method_key", "methodKey") ?: "nao-informado",
            methodLabel = o.str("method_label", "methodLabel").orEmpty(),
            chipRef = o.str("chip_ref", "chipRef").orEmpty(),
            platformOriginal = o.str("platform_original", "platformOriginal").orEmpty(),
            description = o.str("description", "desc").orEmpty(),
            tags = o.strList("tags"),
            sortOrder = o.int("sort_order", "sortOrder") ?: index,
        )
    }

    private fun parseDownload(element: JsonElement?): DownloadInfo? {
        val o = element.asObject() ?: return null
        val url = o.str("url")?.takeIf { it.isNotBlank() } ?: return null
        return DownloadInfo(
            label = o.str("label") ?: "Baixar",
            url = url,
            sourceLabel = o.str("sourceLabel", "source_label"),
            sourceUrl = o.str("sourceUrl", "source_url"),
            version = o.str("version"),
            note = o.str("note"),
        )
    }

    fun parseBody(element: JsonElement?): List<BodyBlock> {
        val arr = element.asArray() ?: return emptyList()
        return arr.mapNotNull { item ->
            val o = item as? JsonObject ?: return@mapNotNull null
            when (o.str("t", "type")) {
                "h2", "h3", "heading" -> o.str("text")?.let { BodyBlock.Heading(it) }
                "p", "paragraph" -> o.str("text")?.let { BodyBlock.Paragraph(it) }
                "ul" -> BodyBlock.BulletList(o.strList("items"))
                "ol" -> BodyBlock.NumberedList(o.strList("items"))
                "links" -> BodyBlock.LinkList(
                    (o["items"] as? JsonArray).orEmpty().mapNotNull { link ->
                        val lo = link as? JsonObject ?: return@mapNotNull null
                        val label = lo.str("label") ?: return@mapNotNull null
                        val url = lo.str("url") ?: return@mapNotNull null
                        BodyLink(label, url, lo.str("desc", "description"))
                    }
                )
                else -> o.str("text")?.let { BodyBlock.Paragraph(it) }
            }
        }
    }

    fun parseFaq(element: JsonElement?): List<FaqItem> {
        val arr = element.asArray() ?: return emptyList()
        return arr.mapNotNull { item ->
            val o = item as? JsonObject ?: return@mapNotNull null
            val q = o.str("q", "question") ?: return@mapNotNull null
            val a = o.str("a", "answer") ?: return@mapNotNull null
            FaqItem(q, a)
        }
    }

    // ---- helpers de leitura tolerante ----

    private fun JsonElement?.asObject(): JsonObject? = when (this) {
        is JsonObject -> this
        is JsonPrimitive -> contentOrNull?.let {
            runCatching { json.parseToJsonElement(it).jsonObject }.getOrNull()
        }
        else -> null
    }

    private fun JsonElement?.asArray(): JsonArray? = when (this) {
        is JsonArray -> this
        is JsonPrimitive -> contentOrNull?.let {
            runCatching { json.parseToJsonElement(it).jsonArray }.getOrNull()
        }
        else -> null
    }

    private fun JsonObject.str(vararg keys: String): String? {
        for (k in keys) {
            val v = this[k] ?: continue
            if (v is JsonNull) continue
            (v as? JsonPrimitive)?.contentOrNull?.let { return it }
        }
        return null
    }

    private fun JsonObject.int(vararg keys: String): Int? {
        for (k in keys) {
            val v = this[k] as? JsonPrimitive ?: continue
            v.intOrNull?.let { return it }
            v.contentOrNull?.toIntOrNull()?.let { return it }
        }
        return null
    }

    private fun JsonObject.long(vararg keys: String): Long? {
        for (k in keys) {
            val v = this[k] as? JsonPrimitive ?: continue
            v.longOrNull?.let { return it }
            v.contentOrNull?.toLongOrNull()?.let { return it }
        }
        return null
    }

    private fun JsonObject.bool(key: String): Boolean? {
        val v = this[key] as? JsonPrimitive ?: return null
        return v.booleanOrNull ?: v.contentOrNull?.toBooleanStrictOrNull()
    }

    private fun JsonObject.strList(key: String): List<String> = when (val v = this[key]) {
        is JsonArray -> v.mapNotNull { (it as? JsonPrimitive)?.contentOrNull }
            .filter { it.isNotBlank() }
        is JsonPrimitive -> v.contentOrNull
            ?.split(",")?.map { it.trim() }?.filter { it.isNotEmpty() }
            ?: emptyList()
        else -> emptyList()
    }

    private fun JsonArray?.orEmpty(): JsonArray = this ?: JsonArray(emptyList())
}

data class SeedData(val posts: List<Post>, val games: List<CatalogGame>)
