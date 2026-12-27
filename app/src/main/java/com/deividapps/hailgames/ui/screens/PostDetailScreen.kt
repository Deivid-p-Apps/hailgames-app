package com.deividapps.hailgames.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.deividapps.hailgames.data.Formatting
import com.deividapps.hailgames.data.model.BodyBlock
import com.deividapps.hailgames.data.model.Post
import com.deividapps.hailgames.ui.components.CoverImage
import com.deividapps.hailgames.ui.components.MetaLine
import com.deividapps.hailgames.ui.components.SectionHeader
import com.deividapps.hailgames.ui.openUrl
import com.deividapps.hailgames.ui.shareText

/**
 * Artigo renderizado nativamente (blocos h2/p/ul/ol/links do site).
 * Baixar abre o link OFICIAL direto (decisao registrada no relatorio):
 * sem intermediario monetizado no app, o usuario ve exatamente para
 * onde vai; a monetizacao continua no site.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PostDetailScreen(
    post: Post,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "capa") {
            CoverImage(
                url = post.coverUrl,
                fallbackUrl = post.coverFallbackUrl,
                contentDescription = "Capa de ${post.title}",
                fallbackLabel = post.categories.firstOrNull()
                    ?.let { Formatting.categoryLabel(it) } ?: "Hail Games",
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f),
            )
        }
        item(key = "cabecalho") {
            Column {
                MetaLine(post)
                Text(
                    text = post.title,
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.padding(top = 6.dp),
                )
                if (post.lead.isNotBlank()) {
                    Text(
                        text = post.lead,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
            }
        }
        item(key = "acoes") {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                post.download?.let { download ->
                    Button(
                        onClick = { openUrl(context, download.url) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.tertiary,
                            contentColor = MaterialTheme.colorScheme.onTertiary,
                        ),
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Icon(Icons.Filled.Download, contentDescription = null)
                        Text(download.label, modifier = Modifier.padding(start = 8.dp))
                    }
                }
                post.videoUrl?.let { videoUrl ->
                    Button(
                        onClick = { openUrl(context, videoUrl) },
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null)
                        Text("Assistir no YouTube", modifier = Modifier.padding(start = 8.dp))
                    }
                }
                OutlinedButton(
                    onClick = {
                        shareText(
                            context,
                            post.title,
                            "${post.title}\n${post.siteUrl}",
                        )
                    },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Icon(Icons.Filled.Share, contentDescription = null)
                    Text("Compartilhar", modifier = Modifier.padding(start = 8.dp))
                }
            }
        }
        post.download?.let { download ->
            item(key = "download-info") {
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    ),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(Modifier.padding(16.dp)) {
                        download.version?.let {
                            Text(it, style = MaterialTheme.typography.titleSmall)
                        }
                        download.note?.let {
                            Text(
                                it,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(top = 4.dp),
                            )
                        }
                        if (download.sourceUrl != null) {
                            Text(
                                text = download.sourceLabel ?: "Fonte oficial",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .clickable(role = Role.Button) {
                                        openUrl(context, download.sourceUrl)
                                    }
                                    .padding(top = 8.dp),
                            )
                        }
                    }
                }
            }
        }
        itemsIndexed(post.body, key = { index, _ -> "bloco-$index" }) { _, block ->
            BodyBlockView(block) { url -> openUrl(context, resolveUrl(url)) }
        }
        if (post.faq.isNotEmpty()) {
            item(key = "faq-header") {
                SectionHeader("Perguntas frequentes", modifier = Modifier.padding(top = 8.dp))
            }
            itemsIndexed(post.faq, key = { index, _ -> "faq-$index" }) { _, faq ->
                FaqRow(question = faq.question, answer = faq.answer)
            }
        }
        if (post.tags.isNotEmpty()) {
            item(key = "tags") {
                Column {
                    HorizontalDivider(Modifier.padding(vertical = 8.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        post.tags.forEach { tag ->
                            AssistChip(
                                onClick = { },
                                label = { Text(tag) },
                                modifier = Modifier.heightIn(min = 48.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BodyBlockView(block: BodyBlock, onOpenUrl: (String) -> Unit) {
    when (block) {
        is BodyBlock.Heading -> SectionHeader(
            block.text,
            modifier = Modifier.padding(top = 12.dp),
        )
        is BodyBlock.Paragraph -> Text(
            text = block.text,
            style = MaterialTheme.typography.bodyLarge,
        )
        is BodyBlock.BulletList -> Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            block.items.forEach { item ->
                Row {
                    Text("•  ", style = MaterialTheme.typography.bodyLarge)
                    Text(item, style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
        is BodyBlock.NumberedList -> Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            block.items.forEachIndexed { index, item ->
                Row {
                    Text("${index + 1}.  ", style = MaterialTheme.typography.bodyLarge)
                    Text(item, style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
        is BodyBlock.LinkList -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            block.items.forEach { link ->
                Card(
                    onClick = { onOpenUrl(link.url) },
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        Modifier
                            .heightIn(min = 56.dp)
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(link.label, style = MaterialTheme.typography.titleSmall)
                            link.desc?.let {
                                Text(
                                    it,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        Icon(
                            Icons.Filled.OpenInNew,
                            contentDescription = "Abrir link externo",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FaqRow(question: String, answer: String) {
    var expanded by rememberSaveable(question) { mutableStateOf(false) }
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column {
            Row(
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .clickable(role = Role.Button) { expanded = !expanded }
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    question,
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.weight(1f),
                )
                Icon(
                    imageVector = if (expanded) Icons.Filled.ExpandLess
                    else Icons.Filled.ExpandMore,
                    contentDescription = if (expanded) "Recolher resposta"
                    else "Expandir resposta",
                )
            }
            if (expanded) {
                Text(
                    answer,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                )
            }
        }
    }
}

/** Links relativos do site (ex.: ../index.html#catalogo) viram absolutos. */
private fun resolveUrl(url: String): String = when {
    url.startsWith("http://") || url.startsWith("https://") -> url
    url.startsWith("../") -> "https://hailgames.pages.dev/" + url.removePrefix("../")
    url.startsWith("/") -> "https://hailgames.pages.dev$url"
    else -> "https://hailgames.pages.dev/$url"
}
