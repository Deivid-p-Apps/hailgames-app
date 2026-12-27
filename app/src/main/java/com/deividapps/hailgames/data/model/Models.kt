package com.deividapps.hailgames.data.model

/** Modelos de dominio do app. Nascem do seed embutido ou do PostgREST
 *  (Supabase) e sao guardados no cache Room; a UI so conhece estes tipos. */

data class Post(
    val slug: String,
    val title: String,
    val summary: String,
    val lead: String,
    val date: String, // ISO yyyy-MM-dd (post_date)
    val categories: List<String>,
    val tags: List<String>,
    val featured: Boolean,
    val videoId: String?,
    val coverPath: String?,
    val download: DownloadInfo?,
    val body: List<BodyBlock>,
    val faq: List<FaqItem>,
    val readingTimeMin: Int,
    val sortOrder: Int,
) {
    /** Capa: cover_path do site (Biomutant) vira URL absoluta do site;
     *  sem capa propria, thumbnail do YouTube em 16:9 (hq720, 1280x720)
     *  em vez do hqdefault 4:3 com barras; sem nenhum, null (placeholder
     *  da marca). Nem todo video tem hq720 (ex.: Colin McRae, 404
     *  verificado em 27/12/2026): [coverFallbackUrl] e o hqdefault que a
     *  UI tenta se a primaria falhar. */
    val coverUrl: String?
        get() = when {
            !coverPath.isNullOrBlank() ->
                if (coverPath.startsWith("http")) coverPath
                else "https://hailgames.pages.dev/$coverPath"
            !videoId.isNullOrBlank() -> "https://i.ytimg.com/vi/$videoId/hq720.jpg"
            else -> null
        }

    val coverFallbackUrl: String?
        get() = videoId?.takeIf { it.isNotBlank() && coverPath.isNullOrBlank() }
            ?.let { "https://i.ytimg.com/vi/$it/hqdefault.jpg" }

    val videoUrl: String?
        get() = videoId?.takeIf { it.isNotBlank() }
            ?.let { "https://www.youtube.com/watch?v=$it" }

    val siteUrl: String get() = "https://hailgames.pages.dev/posts/$slug.html"
}

data class DownloadInfo(
    val label: String,
    val url: String,
    val sourceLabel: String?,
    val sourceUrl: String?,
    val version: String?,
    val note: String?,
)

sealed interface BodyBlock {
    data class Heading(val text: String) : BodyBlock
    data class Paragraph(val text: String) : BodyBlock
    data class BulletList(val items: List<String>) : BodyBlock
    data class NumberedList(val items: List<String>) : BodyBlock
    data class LinkList(val items: List<BodyLink>) : BodyBlock
}

data class BodyLink(val label: String, val url: String, val desc: String?)

data class FaqItem(val question: String, val answer: String)

data class CatalogGame(
    val title: String,
    val videoTitle: String,
    val videoId: String,
    val views: Long,
    val methodKey: String,
    val methodLabel: String,
    val chipRef: String,
    val platformOriginal: String,
    val description: String,
    val tags: List<String>,
    val sortOrder: Int,
) {
    val thumbnailUrl: String get() = "https://i.ytimg.com/vi/$videoId/hq720.jpg"
    val thumbnailFallbackUrl: String get() = "https://i.ytimg.com/vi/$videoId/hqdefault.jpg"
    val videoUrl: String get() = "https://www.youtube.com/watch?v=$videoId"
}
