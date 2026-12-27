package com.deividapps.hailgames.ui.components

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
 * Capa remota (Coil). Estados honestos, nunca retangulo vazio:
 * carregando e erro mostram o placeholder da marca (gradiente + icone
 * + rotulo); se a URL primaria falhar (ex.: hq720 inexistente), tenta
 * [fallbackUrl] (hqdefault) antes de desistir. Quem chama decide o
 * recorte (cartao recorta no raio dele; capa solta usa [clipShape]).
 */
@Composable
fun CoverImage(
    url: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    fallbackLabel: String = "Hail Games",
    fallbackUrl: String? = null,
    clipShape: androidx.compose.ui.graphics.Shape? = null,
) {
    val fixtures = LocalCoverFixtures.current
    val fixture = url?.let { fixtures[it] } ?: fallbackUrl?.let { fixtures[it] }
    Box(
        modifier = modifier
            .then(if (clipShape != null) Modifier.clip(clipShape) else Modifier)
            .background(MaterialTheme.colorScheme.surfaceVariant),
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

/** Placeholder da marca: preto/amarelo do canal, sem fingir capa. */
@Composable
private fun BrandCoverPlaceholder(label: String, loading: Boolean) {
    Box(
        Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF211B16),
                        Color(0xFF3A2E12),
                    ),
                    start = Offset.Zero,
                    end = Offset.Infinite,
                )
            ),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                Modifier
                    .size(52.dp)
                    .background(MaterialTheme.colorScheme.tertiary, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.SportsEsports,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onTertiary,
                    modifier = Modifier.size(28.dp),
                )
            }
            Text(
                text = if (loading) "CARREGANDO CAPA…" else label.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFF7F7F5),
                modifier = Modifier.padding(top = 10.dp),
            )
            Text(
                text = "HAIL GAMES",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.padding(top = 2.dp),
            )
        }
    }
}

/**
 * Cabecalho de secao: barra vermelha arredondada + titulo com presenca
 * e, quando ha numero real, contador discreto a direita.
 */
@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    count: Int? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(width = 5.dp, height = 26.dp)
                .background(
                    MaterialTheme.colorScheme.primary,
                    MaterialTheme.shapes.extraSmall,
                )
        )
        Column(
            Modifier
                .weight(1f)
                .padding(start = 10.dp),
        ) {
            Text(text = title, style = MaterialTheme.typography.titleLarge)
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        if (count != null) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier
                    .background(
                        MaterialTheme.colorScheme.primaryContainer,
                        CircleShape,
                    )
                    .padding(horizontal = 10.dp, vertical = 4.dp),
            )
        }
    }
}

/** Eyebrow de categoria (vermelho, caixa alta) + data · leitura. */
@Composable
fun MetaLine(post: Post, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        post.categories.firstOrNull()?.let { category ->
            Text(
                text = Formatting.categoryLabel(category).uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        val rest = buildList {
            Formatting.formatDate(post.date).takeIf { it.isNotEmpty() }?.let { add(it) }
            Formatting.readingTime(post.readingTimeMin)
                .takeIf { it.isNotEmpty() }?.let { add(it) }
        }
        if (rest.isNotEmpty()) {
            Text(
                text = (if (post.categories.isNotEmpty()) "  ·  " else "") +
                    rest.joinToString(" · "),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** Selo amarelo/preto da marca sobre a capa. */
@Composable
private fun CoverBadge(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onTertiary,
        modifier = modifier
            .background(MaterialTheme.colorScheme.tertiary, CircleShape)
            .padding(horizontal = 10.dp, vertical = 5.dp),
    )
}

/**
 * Cartao de artigo. [hero] = primeiro destaque da Home: capa grande
 * com veu inferior e titulo sobre a imagem (tela inicial do canal).
 * Normal: capa 16:9 sangrando no topo do cartao, metadado elegante,
 * titulo com presenca e resumo de 2 linhas.
 */
@Composable
fun PostCard(
    post: Post,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    featured: Boolean = false,
    hero: Boolean = false,
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        if (hero) {
            Box {
                CoverImage(
                    url = post.coverUrl,
                    fallbackUrl = post.coverFallbackUrl,
                    contentDescription = "Capa de ${post.title}",
                    fallbackLabel = post.categories.firstOrNull()
                        ?.let { Formatting.categoryLabel(it) } ?: "Hail Games",
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 10f),
                )
                // Veu p/ o titulo respirar sobre qualquer capa.
                Box(
                    Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 10f)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.25f),
                                    Color.Black.copy(alpha = 0.82f),
                                ),
                            )
                        )
                )
                CoverBadge(
                    "★ DESTAQUE",
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(14.dp),
                )
                Column(
                    Modifier
                        .align(Alignment.BottomStart)
                        .padding(18.dp),
                ) {
                    Text(
                        text = post.title,
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                    )
                    val meta = buildList {
                        post.categories.firstOrNull()
                            ?.let { add(Formatting.categoryLabel(it)) }
                        Formatting.formatDate(post.date)
                            .takeIf { it.isNotEmpty() }?.let { add(it) }
                        Formatting.readingTime(post.readingTimeMin)
                            .takeIf { it.isNotEmpty() }?.let { add(it) }
                    }
                    if (meta.isNotEmpty()) {
                        Text(
                            text = meta.joinToString(" · "),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.85f),
                            modifier = Modifier.padding(top = 6.dp),
                        )
                    }
                }
            }
        } else {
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
                        CoverBadge(
                            "★ DESTAQUE",
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(12.dp),
                        )
                    }
                }
                Column(Modifier.padding(horizontal = 18.dp, vertical = 16.dp)) {
                    MetaLine(post)
                    Text(
                        text = post.title,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                    if (post.summary.isNotBlank()) {
                        Text(
                            text = post.summary,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(top = 6.dp),
                        )
                    }
                }
            }
        }
    }
}

/**
 * Card do catalogo com detalhes INTEGRADOS: tocar no card expande os
 * detalhes do teste dentro dele (animateContentSize + chevron que
 * gira); "Assistir" e affordance separada. Campos "nao informado"
 * sao escondidos, nao impressos.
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
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(220),
        label = "chevron",
    )
    Card(
        onClick = { expanded = !expanded },
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(animationSpec = tween(260)),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(Modifier.padding(14.dp)) {
            Row {
                Box {
                    CoverImage(
                        url = game.thumbnailUrl,
                        fallbackUrl = game.thumbnailFallbackUrl,
                        contentDescription = "Thumbnail do vídeo de ${game.title}",
                        modifier = Modifier.size(width = 148.dp, height = 84.dp),
                        clipShape = MaterialTheme.shapes.medium,
                    )
                    Box(
                        Modifier
                            .align(Alignment.Center)
                            .size(36.dp)
                            .background(
                                MaterialTheme.colorScheme.tertiary.copy(alpha = 0.95f),
                                CircleShape,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onTertiary,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
                Column(
                    Modifier
                        .padding(start = 14.dp)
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
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(top = 8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Visibility,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "${Formatting.compactViews(game.views)} views",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(start = 5.dp),
                        )
                    }
                }
            }
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(
                    onClick = { expanded = !expanded },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(if (expanded) "Ocultar detalhes" else "Detalhes do teste")
                    Icon(
                        imageVector = Icons.Filled.ExpandMore,
                        contentDescription = null,
                        modifier = Modifier
                            .padding(start = 4.dp)
                            .rotate(chevronRotation),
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
                    modifier = Modifier.padding(vertical = 10.dp),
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
                        modifier = Modifier.padding(top = 10.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun DetailLine(label: String, value: String) {
    Row(Modifier.padding(top = 8.dp)) {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.width(118.dp),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f),
        )
    }
}

/**
 * Carregando honesto: esqueleto da lista que vai nascer (capa + linhas)
 * com indicador discreto -- sem porcentagem inventada (playbook 02).
 */
@Composable
fun LoadingState(modifier: Modifier = Modifier) {
    Column(
        modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 3.dp)
            Text(
                text = "Carregando conteúdo…",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 12.dp),
            )
        }
        repeat(2) {
            Column {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .background(
                            MaterialTheme.colorScheme.surfaceVariant,
                            MaterialTheme.shapes.large,
                        )
                )
                SkeletonLine(0.45f, top = 16.dp)
                SkeletonLine(0.92f, top = 10.dp)
                SkeletonLine(0.7f, top = 8.dp)
            }
        }
    }
}

@Composable
private fun SkeletonLine(fraction: Float, top: androidx.compose.ui.unit.Dp) {
    Box(
        Modifier
            .fillMaxWidth(fraction)
            .padding(top = top)
            .height(14.dp)
            .background(
                MaterialTheme.colorScheme.surfaceVariant,
                CircleShape,
            )
    )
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
            .padding(horizontal = 32.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier
                .size(84.dp)
                .background(
                    MaterialTheme.colorScheme.primaryContainer,
                    CircleShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(40.dp),
            )
        }
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 20.dp),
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

/**
 * Campo de busca pill da casa (Catalogo e Busca): preenchido, raio
 * extraLarge, foco vermelho -- mesmo componente nas duas telas.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HailSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        placeholder = { Text(placeholder) },
        leadingIcon = {
            Icon(
                Icons.Filled.Search,
                contentDescription = null,
            )
        },
        trailingIcon = if (value.isNotEmpty()) {
            {
                IconButton(
                    onClick = { onValueChange("") },
                ) {
                    Icon(
                        Icons.Filled.Close,
                        contentDescription = "Limpar busca",
                    )
                }
            }
        } else {
            null
        },
        singleLine = true,
        shape = MaterialTheme.shapes.extraLarge,
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = Color.Transparent,
        ),
        modifier = modifier.fillMaxWidth(),
    )
}
