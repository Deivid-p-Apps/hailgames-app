package com.deividapps.hailgames.ui.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.draw.rotate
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
 * Hierarquia de revista: capa grande, eyebrow de categoria, titulo
 * headline, lead, acoes (Baixar amarelo/preto da marca e a primaria;
 * Assistir tonal; Compartilhar icone) e corpo com respiro.
 * Baixar abre o link OFICIAL direto: sem intermediario monetizado no
 * app, o usuario ve exatamente para onde vai.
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
        contentPadding = PaddingValues(
            start = 20.dp, end = 20.dp, top = 8.dp, bottom = 32.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp),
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
                clipShape = MaterialTheme.shapes.large,
            )
        }
        item(key = "cabecalho") {
            Column(Modifier.padding(top = 4.dp)) {
                MetaLine(post)
                Text(
                    text = post.title,
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.padding(top = 8.dp),
                )
                if (post.lead.isNotBlank()) {
                    Text(
                        text = post.lead,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 10.dp),
                    )
                }
            }
        }
        item(key = "acoes") {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 2.dp),
            ) {
                post.download?.let { download ->
                    // Rotulo FIXO curto: o label do seed e longo
                    // ("Baixar o 3decker-NX (releases oficiais)") e
                    // truncava p/ "Baixar o" ao lado de Assistir. O
                    // texto completo mora no card de download abaixo
                    // e na descricao de acessibilidade do botao.
                    Button(
                        onClick = { openUrl(context, download.url) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.tertiary,
                            contentColor = MaterialTheme.colorScheme.onTertiary,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 52.dp)
                            .semantics { contentDescription = download.label },
                    ) {
                        Icon(Icons.Filled.Download, contentDescription = null)
                        Text(
                            "Baixar",
                            modifier = Modifier.padding(start = 8.dp),
                            maxLines = 1,
                        )
                    }
                }
                post.videoUrl?.let { videoUrl ->
                    FilledTonalButton(
                        onClick = { openUrl(context, videoUrl) },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 52.dp),
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null)
                        Text(
                            "Assistir",
                            modifier = Modifier.padding(start = 6.dp),
                            maxLines = 1,
                        )
                    }
                }
                OutlinedIconButton(
                    onClick = {
                        shareText(
                            context,
                            post.title,
                            "${post.title}\n${post.siteUrl}",
                        )
                    },
                    modifier = Modifier.size(52.dp),
                ) {
                    Icon(
                        Icons.Filled.Share,
                        contentDescription = "Compartilhar artigo",
                    )
                }
            }
        }
        post.download?.let { download ->
            item(key = "download-info") {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(Modifier.padding(16.dp)) {
                        Box(
                            Modifier
                                .size(40.dp)
                                .background(
                                    MaterialTheme.colorScheme.tertiary,
                                    CircleShape,
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                Icons.Filled.Download,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onTertiary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Column(
                            Modifier
                                .weight(1f)
                                .padding(start = 12.dp),
                        ) {
                            Text(
                                download.label,
                                style = MaterialTheme.typography.titleSmall,
                            )
                            download.version?.let {
                                Text(it, style = MaterialTheme.typography.titleSmall)
                            }
                            download.note?.let {
                                Text(
                                    it,
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(top = 3.dp),
                                )
                            }
                            if (download.sourceUrl != null) {
                                Text(
                                    text = download.sourceLabel ?: "Fonte oficial",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .clickable(role = Role.Button) {
                                            openUrl(context, download.sourceUrl)
                                        }
                                        .padding(top = 10.dp),
                                )
                            }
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
                SectionHeader(
                    "Perguntas frequentes",
                    modifier = Modifier.padding(top = 14.dp),
                )
            }
            itemsIndexed(post.faq, key = { index, _ -> "faq-$index" }) { _, faq ->
                FaqRow(question = faq.question, answer = faq.answer)
            }
        }
        if (post.tags.isNotEmpty()) {
            item(key = "tags") {
                Column {
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant,
                        modifier = Modifier.padding(vertical = 10.dp),
                    )
                    Text(
                        text = "TAGS",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(bottom = 10.dp),
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        post.tags.forEach { tag ->
                            AssistChip(
                                onClick = { },
                                label = {
                                    Text(
                                        tag,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                },
                                shape = MaterialTheme.shapes.extraLarge,
                                colors = AssistChipDefaults.assistChipColors(
                                    containerColor =
                                        MaterialTheme.colorScheme.surfaceContainerHigh,
                                ),
                                border = AssistChipDefaults.assistChipBorder(
                                    enabled = true,
                                    borderColor = Color.Transparent,
                                ),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .widthIn(max = 300.dp),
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
            modifier = Modifier.padding(top = 16.dp),
        )
        is BodyBlock.Paragraph -> Text(
            text = block.text,
            style = MaterialTheme.typography.bodyLarge,
        )
        is BodyBlock.BulletList -> Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            block.items.forEach { item ->
                Row {
                    Box(
                        Modifier
                            .padding(top = 10.dp)
                            .size(7.dp)
                            .background(
                                MaterialTheme.colorScheme.primary,
                                CircleShape,
                            )
                    )
                    Text(
                        item,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(start = 12.dp),
                    )
                }
            }
        }
        is BodyBlock.NumberedList -> Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            block.items.forEachIndexed { index, item ->
                Row(verticalAlignment = Alignment.Top) {
                    Box(
                        Modifier
                            .size(26.dp)
                            .background(
                                MaterialTheme.colorScheme.primaryContainer,
                                CircleShape,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            "${index + 1}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                    Text(
                        item,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(start = 12.dp, top = 1.dp),
                    )
                }
            }
        }
        is BodyBlock.LinkList -> Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            block.items.forEach { link ->
                Card(
                    onClick = { onOpenUrl(link.url) },
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    border = BorderStroke(
                        1.dp,
                        MaterialTheme.colorScheme.outlineVariant,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        Modifier
                            .heightIn(min = 60.dp)
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            Modifier
                                .size(38.dp)
                                .background(
                                    MaterialTheme.colorScheme.primaryContainer,
                                    MaterialTheme.shapes.small,
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                Icons.Filled.OpenInNew,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(19.dp),
                            )
                        }
                        Column(
                            Modifier
                                .weight(1f)
                                .padding(start = 12.dp),
                        ) {
                            Text(link.label, style = MaterialTheme.typography.titleSmall)
                            link.desc?.let {
                                Text(
                                    it,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(top = 2.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FaqRow(question: String, answer: String) {
    var expanded by rememberSaveable(question) { mutableStateOf(false) }
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(220),
        label = "faq-chevron",
    )
    Card(
        onClick = { expanded = !expanded },
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(animationSpec = tween(260)),
    ) {
        Column {
            Row(
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 58.dp)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    question,
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.weight(1f),
                )
                Icon(
                    imageVector = Icons.Filled.ExpandMore,
                    contentDescription = if (expanded) "Recolher resposta"
                    else "Expandir resposta",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .padding(start = 8.dp)
                        .rotate(chevronRotation),
                )
            }
            if (expanded) {
                Text(
                    answer,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(
                        start = 16.dp, end = 16.dp, bottom = 16.dp,
                    ),
                )
            }
        }
    }
}

/**
 * Links do corpo do artigo: relativos do site viram absolutos e
 * http:// e normalizado p/ https:// (o app so abre https; sem isso
 * o link do markdown caia no bloqueio de openUrl).
 */
internal fun resolveUrl(url: String): String {
    val trimmed = url.trim()
    return when {
        trimmed.startsWith("https://", ignoreCase = true) -> trimmed
        trimmed.startsWith("http://", ignoreCase = true) ->
            "https://" + trimmed.substring("http://".length)
        trimmed.startsWith("../") ->
            "https://hailgames.pages.dev/" + trimmed.removePrefix("../")
        trimmed.startsWith("/") -> "https://hailgames.pages.dev$trimmed"
        else -> "https://hailgames.pages.dev/$trimmed"
    }
}
