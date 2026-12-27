package com.deividapps.hailgames.ui.components

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.TextButton
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.SubcomposeAsyncImage
import com.deividapps.hailgames.data.Formatting
import com.deividapps.hailgames.data.model.CatalogGame
import com.deividapps.hailgames.data.model.Post

/**
 * Costura de teste (screenshot tests): bitmaps locais das capas REAIS
 * baixadas uma vez para src/test/resources/covers (origem declarada no
 * ScreenshotTest). Em producao ninguem prove este Local: mapa vazio e
 * o Coil busca a URL de verdade. Nunca usado para fingir capa.
 */
val LocalCoverFixtures = compositionLocalOf<Map<String, ImageBitmap>> { emptyMap() }

/**
 * Capa remota (Coil). Estados honestos, nunca retangulo bege vazio:
 * carregando e erro mostram o placeholder da marca (gradiente + icone
 * + rotulo); se a URL primaria falhar (ex.: hq720 inexistente), tenta
 * [fallbackUrl] (hqdefault) antes de desistir.
 */
@Composable
fun CoverImage(
    url: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    fallbackLabel: String = "Hail Games",
    fallbackUrl: String? = null,
) {
    val fixtures = LocalCoverFixtures.current
    val fixture = url?.let { fixtures[it] } ?: fallbackUrl?.let { fixtures[it] }
    Box(
        modifier = modifier
            .clip(MaterialTheme.shapes.small)
            .background(MaterialTheme.colorScheme.secondaryContainer),
        contentAlignment = Alignment.Center,
    ) {
        when {
            fixture != null -> Image(
                bitmap = fixture,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            url == null -> BrandCoverPlaceholder(fallbackLabel, loading = false)
            else -> SubcomposeAsyncImage(
                model = url,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                loading = { BrandCoverPlaceholder(fallbackLabel, loading = true) },
                error = {
                    if (fallbackUrl != null && fallbackUrl != url) {
                        SubcomposeAsyncImage(
                            model = fallbackUrl,
                            contentDescription = contentDescription,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                            loading = {
                                BrandCoverPlaceholder(fallbackLabel, loading = true)
                            },
                            error = {
                                BrandCoverPlaceholder(fallbackLabel, loading = false)
                            },
                        )
                    } else {
                        BrandCoverPlaceholder(fallbackLabel, loading = false)
                    }
                },
            )
        }
    }
}

/** Placeholder da marca: amarelo/preto do canal sobre o container. */
@Composable
private fun BrandCoverPlaceholder(label: String, loading: Boolean) {
    Box(
        Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.tertiaryContainer,
                        MaterialTheme.colorScheme.secondaryContainer,
                    ),
                    start = Offset.Zero,
                    end = Offset.Infinite,
                )
            ),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Filled.SportsEsports,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.size(36.dp),
            )
            Text(
                text = if (loading) "Carregando capa…" else label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.padding(top = 4.dp),
            )
            Text(
                text = "HAIL GAMES",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.65f),
            )
        }
    }
}

@Composable
fun SectionHeader(title: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(width = 4.dp, height = 20.dp)
                .background(MaterialTheme.colorScheme.primary)
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(start = 8.dp),
        )
    }
}

@Composable
fun MetaLine(post: Post, modifier: Modifier = Modifier) {
    val parts = buildList {
        post.categories.firstOrNull()?.let { add(Formatting.categoryLabel(it)) }
        Formatting.formatDate(post.date).takeIf { it.isNotEmpty() }?.let { add(it) }
        Formatting.readingTime(post.readingTimeMin).takeIf { it.isNotEmpty() }?.let { add(it) }
    }
    Text(
        text = parts.joinToString(" · "),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier,
    )
}

@Composable
fun PostCard(
    post: Post,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    featured: Boolean = false,
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column {
            Box {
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
                if (featured) {
                    Text(
                        text = "DESTAQUE",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onTertiary,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(8.dp)
                            .background(
                                MaterialTheme.colorScheme.tertiary,
                                MaterialTheme.shapes.extraSmall,
                            )
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }
            Column(Modifier.padding(16.dp)) {
                MetaLine(post)
                Text(
                    text = post.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 4.dp),
                )
                if (post.summary.isNotBlank()) {
                    Text(
                        text = post.summary,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
            }
        }
    }
}

/**
 * Card do catalogo com detalhes INTEGRADOS: tocar no card expande os
 * detalhes do teste dentro dele; o botao "Assistir" (affordance
 * separada, com play) abre o video. Campos "nao informado" sao
 * escondidos, nao impressos.
 */
@Composable
fun GameCard(
    game: CatalogGame,
    onWatch: () -> Unit,
    modifier: Modifier = Modifier,
    initiallyExpanded: Boolean = false,
) {
    var expanded by rememberSaveable(game.videoId) {
        mutableStateOf(initiallyExpanded)
    }
    Card(
        onClick = { expanded = !expanded },
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(Modifier.padding(12.dp)) {
            Row {
                Box {
                    CoverImage(
                        url = game.thumbnailUrl,
                        fallbackUrl = game.thumbnailFallbackUrl,
                        contentDescription = "Thumbnail do vídeo de ${game.title}",
                        modifier = Modifier.size(width = 128.dp, height = 72.dp),
                    )
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onTertiary,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(28.dp)
                            .background(
                                MaterialTheme.colorScheme.tertiary,
                                MaterialTheme.shapes.extraSmall,
                            )
                            .padding(2.dp),
                    )
                }
                Column(
                    Modifier
                        .padding(start = 12.dp)
                        .weight(1f),
                ) {
                    Text(
                        text = game.title,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    val meta = listOf(
                        if (game.methodKey == "nao-informado") ""
                        else Formatting.methodLabel(game.methodKey),
                        if (Formatting.isInformed(game.chipRef)) game.chipRef else "",
                        game.platformOriginal,
                    ).filter { it.isNotBlank() }.joinToString(" · ")
                    if (meta.isNotBlank()) {
                        Text(
                            text = meta,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(top = 2.dp),
                        )
                    }
                    Text(
                        text = "${Formatting.compactViews(game.views)} views no vídeo",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
            }
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(
                    onClick = { expanded = !expanded },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(
                        if (expanded) "Ocultar detalhes" else "Detalhes do teste"
                    )
                    Icon(
                        imageVector = if (expanded) {
                            Icons.Filled.ExpandLess
                        } else {
                            Icons.Filled.ExpandMore
                        },
                        contentDescription = null,
                        modifier = Modifier.padding(start = 4.dp),
                    )
                }
                FilledTonalButton(
                    onClick = onWatch,
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Icon(
                        Icons.Filled.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                    Text("Assistir", modifier = Modifier.padding(start = 6.dp))
                }
            }
            if (expanded) {
                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant,
                    modifier = Modifier.padding(vertical = 8.dp),
                )
                if (game.description.isNotBlank()) {
                    Text(
                        game.description,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                if (Formatting.isInformed(game.methodLabel)) {
                    DetailLine("Método", game.methodLabel)
                }
                if (Formatting.isInformed(game.chipRef)) {
                    DetailLine("Referência", game.chipRef)
                }
                if (game.platformOriginal.isNotBlank()) {
                    DetailLine("Plataforma original", game.platformOriginal)
                }
                if (game.tags.isNotEmpty()) {
                    Text(
                        text = game.tags.joinToString(" · "),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun DetailLine(label: String, value: String) {
    Text(
        text = "$label: $value",
        style = MaterialTheme.typography.bodyMedium,
        modifier = Modifier.padding(top = 6.dp),
    )
}

@Composable
fun LoadingState(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator()
            Text(
                text = "Carregando conteúdo…",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 16.dp),
            )
        }
    }
}

@Composable
fun EmptyState(
    title: String,
    text: String,
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Filled.Inbox,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(56.dp),
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 16.dp),
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp),
        )
        if (actionLabel != null && onAction != null) {
            Button(
                onClick = onAction,
                modifier = Modifier
                    .padding(top = 24.dp)
                    .heightIn(min = 48.dp),
            ) { Text(actionLabel) }
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
fun ErrorState(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    EmptyState(
        title = "Não foi possível carregar",
        text = message,
        modifier = modifier.semantics { contentDescription = "Erro: $message" },
        icon = Icons.Filled.ErrorOutline,
        actionLabel = "Tentar de novo",
        onAction = onRetry,
    )
}
