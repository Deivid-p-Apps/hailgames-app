package com.deividapps.hailgames.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.deividapps.hailgames.data.Formatting
import com.deividapps.hailgames.data.Search
import com.deividapps.hailgames.data.model.CatalogGame
import com.deividapps.hailgames.ui.components.EmptyState
import com.deividapps.hailgames.ui.components.GameCard
import com.deividapps.hailgames.ui.components.HailSearchField
import com.deividapps.hailgames.ui.components.SectionHeader
import com.deividapps.hailgames.ui.openUrl

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogScreen(
    games: List<CatalogGame>,
    refreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    initialExpandedId: String? = null,
) {
    val context = LocalContext.current
    var query by rememberSaveable { mutableStateOf("") }
    var method by rememberSaveable { mutableStateOf<String?>(null) }

    val methods = remember(games) { Search.availableMethods(games) }
    val filtered = remember(games, query, method) {
        Search.filterGames(games, query, method)
    }

    PullToRefreshBox(
        isRefreshing = refreshing,
        onRefresh = onRefresh,
        modifier = modifier.fillMaxSize(),
    ) {
        Column(Modifier.fillMaxSize()) {
            SectionHeader(
                "Catálogo",
                subtitle = "${games.size} jogos testados no canal",
                modifier = Modifier.padding(
                    start = 20.dp, end = 20.dp, top = 8.dp, bottom = 14.dp,
                ),
            )
            HailSearchField(
                value = query,
                onValueChange = { query = it },
                label = "Buscar no catálogo",
                placeholder = "Jogo, método, chip…",
                modifier = Modifier.padding(horizontal = 20.dp),
            )
            // Fileira de filtros com fade na borda: chip cortado sem
            // fade parece defeito; com fade le como "rola p/ o lado".
            val chipState = rememberLazyListState()
            Box {
            LazyRow(
                state = chipState,
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item(key = "todos") {
                    MethodChip(
                        label = "Todos (${games.size})",
                        selected = method == null,
                        onClick = { method = null },
                    )
                }
                items(methods, key = { it }) { key ->
                    val count = games.count { it.methodKey == key }
                    MethodChip(
                        label = "${Formatting.methodLabel(key)} ($count)",
                        selected = method == key,
                        onClick = { method = if (method == key) null else key },
                    )
                }
            }
            if (chipState.canScrollForward) {
                Box(
                    Modifier
                        .align(Alignment.CenterEnd)
                        .size(width = 44.dp, height = 72.dp)
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    MaterialTheme.colorScheme.background,
                                ),
                            )
                        )
                        .clearAndSetSemantics { }
                )
            }
            }
            if (filtered.size != games.size) {
                Text(
                    text = "${filtered.size} ${if (filtered.size == 1) "jogo" else "jogos"} neste filtro",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 2.dp),
                )
            }
            if (filtered.isEmpty()) {
                EmptyState(
                    title = "Nada encontrado",
                    text = "Nenhum jogo do catálogo casa com essa busca/filtro. Tente outro termo.",
                    actionLabel = "Limpar busca e filtro",
                    onAction = { query = ""; method = null },
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 20.dp, end = 20.dp, top = 6.dp, bottom = 24.dp,
                    ),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    items(filtered, key = { it.videoId }) { game ->
                        GameCard(
                            game,
                            onWatch = { openUrl(context, game.videoUrl) },
                            initiallyExpanded = game.videoId == initialExpandedId,
                            modifier = Modifier.animateItem(),
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MethodChip(label: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label, maxLines = 1) },
        leadingIcon = if (selected) {
            {
                Icon(
                    Icons.Filled.Check,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
            }
        } else {
            null
        },
        shape = MaterialTheme.shapes.extraLarge,
        colors = FilterChipDefaults.filterChipColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
            selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = androidx.compose.ui.graphics.Color.Transparent,
            selectedBorderColor = androidx.compose.ui.graphics.Color.Transparent,
        ),
        modifier = Modifier.heightIn(min = 48.dp),
    )
}
