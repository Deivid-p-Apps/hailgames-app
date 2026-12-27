package com.deividapps.hailgames.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.deividapps.hailgames.data.model.BodyBlock
import com.deividapps.hailgames.data.model.CatalogGame
import com.deividapps.hailgames.data.model.DownloadInfo
import com.deividapps.hailgames.data.model.HailJson
import com.deividapps.hailgames.data.model.Post
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray

/**
 * Cache offline (Room). Campos estruturados (body/faq/download/listas)
 * sao guardados como JSON na mesma forma que o parser tolerante le --
 * assim cache, seed e rede passam pelo mesmo caminho de leitura.
 */

@Entity(tableName = "posts")
data class PostEntity(
    @PrimaryKey val slug: String,
    val title: String,
    val summary: String,
    val lead: String,
    val date: String,
    val categoriesJson: String,
    val tagsJson: String,
    val featured: Boolean,
    val videoId: String?,
    val coverPath: String?,
    val downloadJson: String?,
    val bodyJson: String,
    val faqJson: String,
    val readingTimeMin: Int,
    val sortOrder: Int,
)

@Entity(tableName = "catalog_games")
data class GameEntity(
    @PrimaryKey val videoId: String,
    val title: String,
    val videoTitle: String,
    val views: Long,
    val methodKey: String,
    val methodLabel: String,
    val chipRef: String,
    val platformOriginal: String,
    val description: String,
    val tagsJson: String,
    val sortOrder: Int,
)

@Entity(tableName = "meta")
data class MetaEntity(
    @PrimaryKey val key: String,
    val value: String,
)

fun Post.toEntity(): PostEntity = PostEntity(
    slug = slug,
    title = title,
    summary = summary,
    lead = lead,
    date = date,
    categoriesJson = encodeStringList(categories),
    tagsJson = encodeStringList(tags),
    featured = featured,
    videoId = videoId,
    coverPath = coverPath,
    downloadJson = download?.let { encodeDownload(it) },
    bodyJson = encodeBody(body),
    faqJson = encodeFaq(this),
    readingTimeMin = readingTimeMin,
    sortOrder = sortOrder,
)

fun PostEntity.toPost(): Post = Post(
    slug = slug,
    title = title,
    summary = summary,
    lead = lead,
    date = date,
    categories = decodeStringList(categoriesJson),
    tags = decodeStringList(tagsJson),
    featured = featured,
    videoId = videoId,
    coverPath = coverPath,
    download = downloadJson?.let {
        HailJson.parsePost(
            buildJsonObject {
                put("slug", slug); put("title", title)
                put("download", HailJson.json.parseToJsonElement(it))
            }
        )?.download
    },
    body = HailJson.parseBody(HailJson.json.parseToJsonElement(bodyJson)),
    faq = HailJson.parseFaq(HailJson.json.parseToJsonElement(faqJson)),
    readingTimeMin = readingTimeMin,
    sortOrder = sortOrder,
)

fun CatalogGame.toEntity(): GameEntity = GameEntity(
    videoId = videoId,
    title = title,
    videoTitle = videoTitle,
    views = views,
    methodKey = methodKey,
    methodLabel = methodLabel,
    chipRef = chipRef,
    platformOriginal = platformOriginal,
    description = description,
    tagsJson = encodeStringList(tags),
    sortOrder = sortOrder,
)

fun GameEntity.toGame(): CatalogGame = CatalogGame(
    title = title,
    videoTitle = videoTitle,
    videoId = videoId,
    views = views,
    methodKey = methodKey,
    methodLabel = methodLabel,
    chipRef = chipRef,
    platformOriginal = platformOriginal,
    description = description,
    tags = decodeStringList(tagsJson),
    sortOrder = sortOrder,
)

private fun encodeStringList(list: List<String>): String =
    JsonArray(list.map { JsonPrimitive(it) }).toString()

private fun decodeStringList(text: String): List<String> =
    runCatching {
        (HailJson.json.parseToJsonElement(text) as? JsonArray)
            ?.mapNotNull { (it as? JsonPrimitive)?.content }
            ?: emptyList()
    }.getOrDefault(emptyList())

private fun encodeDownload(d: DownloadInfo): String = buildJsonObject {
    put("label", d.label)
    put("url", d.url)
    d.sourceLabel?.let { put("sourceLabel", it) }
    d.sourceUrl?.let { put("sourceUrl", it) }
    d.version?.let { put("version", it) }
    d.note?.let { put("note", it) }
}.toString()

private fun encodeBody(body: List<BodyBlock>): String = buildJsonArray {
    body.forEach { block ->
        add(buildJsonObject {
            when (block) {
                is BodyBlock.Heading -> { put("t", "h2"); put("text", block.text) }
                is BodyBlock.Paragraph -> { put("t", "p"); put("text", block.text) }
                is BodyBlock.BulletList -> {
                    put("t", "ul")
                    putJsonArray("items") { block.items.forEach { add(JsonPrimitive(it)) } }
                }
                is BodyBlock.NumberedList -> {
                    put("t", "ol")
                    putJsonArray("items") { block.items.forEach { add(JsonPrimitive(it)) } }
                }
                is BodyBlock.LinkList -> {
                    put("t", "links")
                    putJsonArray("items") {
                        block.items.forEach { link ->
                            add(buildJsonObject {
                                put("label", link.label)
                                put("url", link.url)
                                link.desc?.let { put("desc", it) }
                            })
                        }
                    }
                }
            }
        })
    }
}.toString()

private fun encodeFaq(post: Post): String = buildJsonArray {
    post.faq.forEach { item ->
        add(buildJsonObject {
            put("q", item.question)
            put("a", item.answer)
        })
    }
}.toString()

