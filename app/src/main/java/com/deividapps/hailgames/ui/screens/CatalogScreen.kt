package com.deividapps.hailgames.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.deividapps.hailgames.data.Formatting
import com.deividapps.hailgames.data.Search
import com.deividapps.hailgames.data.model.CatalogGame
import com.deividapps.hailgames.ui.components.EmptyState
import com.deividapps.hailgames.ui.components.GameCard
import com.deividapps.hailgames.ui.openUrl

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogScreen(
    games: List<CatalogGame>,
    refreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var query by rememberSaveable { mutableStateOf("") }
    var method by rememberSaveable { mutableStateOf<String?>(null) }
    var expandedId by rememberSaveable { mutableStateOf<String?>(null) }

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
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("Buscar no catálogo") },
                placeholder = { Text("Jogo, método, chip…") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = if (query.isNotEmpty()) {
                    {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Filled.Close, contentDescription = "Limpar busca")
                        }
                    }
                } else null,
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item(key = "todos") {
                    FilterChip(
                        selected = method == null,
                        onClick = { method = null },
                        label = { Text("Todos (${games.size})") },
                        modifier = Modifier.heightIn(min = 48.dp),
                    )
                }
                items(methods, key = { it }) { key ->
                    val count = games.count { it.methodKey == key }
                    FilterChip(
                        selected = method == key,
                        onClick = { method = if (method == key) null else key },
                        label = { Text("${Formatting.methodLabel(key)} ($count)") },
                        modifier = Modifier.heightIn(min = 48.dp),
                    )
                }
            }
            Text(
                text = "${filtered.size} ${if (filtered.size == 1) "jogo" else "jogos"} testados no canal",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )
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
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(filtered, key = { it.videoId }) { game ->
                        Column {
                            GameCard(game, onWatch = { openUrl(context, game.videoUrl) })
                            TextButton(
                                onClick = {
                                    expandedId = if (expandedId == game.videoId) null else game.videoId
                                },
                                modifier = Modifier.heightIn(min = 48.dp),
                            ) {
                                Text(
                                    if (expandedId == game.videoId) "Ocultar detalhes"
                                    else "Detalhes do teste"
                                )
                            }
                            if (expandedId == game.videoId) {
                                Card(
                                    shape = MaterialTheme.shapes.medium,
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                                    ),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Column(Modifier.padding(16.dp)) {
                                        if (game.description.isNotBlank()) {
                                            Text(game.description, style = MaterialTheme.typography.bodyMedium)
                                        }
                                        Text(
                                            text = "Método: ${game.methodLabel}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            modifier = Modifier.padding(top = 8.dp),
                                        )
                                        Text(
                                            text = "Referência: ${game.chipRef} · Plataforma original: ${game.platformOriginal}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            modifier = Modifier.padding(top = 4.dp),
                                        )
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
                    }
                }
            }
        }
    }
}
