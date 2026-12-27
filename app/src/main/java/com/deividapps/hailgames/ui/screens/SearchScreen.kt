package com.deividapps.hailgames.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.deividapps.hailgames.data.Search
import com.deividapps.hailgames.data.model.CatalogGame
import com.deividapps.hailgames.data.model.Post
import com.deividapps.hailgames.ui.components.EmptyState
import com.deividapps.hailgames.ui.components.GameCard
import com.deividapps.hailgames.ui.components.HailSearchField
import com.deividapps.hailgames.ui.components.PostCard
import com.deividapps.hailgames.ui.components.SectionHeader
import com.deividapps.hailgames.ui.openUrl

private val Suggestions = listOf(
    "sonic", "port nativo", "machlator", "clássicos", "snapdragon 888", "guias",
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SearchScreen(
    posts: List<Post>,
    games: List<CatalogGame>,
    onOpenPost: (Post) -> Unit,
    modifier: Modifier = Modifier,
    initialQuery: String = "",
) {
    val context = LocalContext.current
    var query by rememberSaveable { mutableStateOf(initialQuery) }
    val postResults = remember(posts, query) { Search.filterPosts(posts, query) }
    val gameResults = remember(games, query) { Search.filterGames(games, query) }

    Column(modifier.fillMaxSize()) {
        SectionHeader(
            "Busca",
            subtitle = "Artigos e jogos, sem precisar de acento",
            modifier = Modifier.padding(
                start = 20.dp, end = 20.dp, top = 8.dp, bottom = 14.dp,
            ),
        )
        HailSearchField(
            value = query,
            onValueChange = { query = it },
            label = "Buscar artigos e jogos",
            placeholder = "Ex.: Sonic, port nativo, 888+",
            modifier = Modifier.padding(horizontal = 20.dp),
        )

        when {
            query.isBlank() -> Column(Modifier.fillMaxSize()) {
                Text(
                    text = "BUSCAS FREQUENTES",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(
                        start = 20.dp, end = 20.dp, top = 22.dp, bottom = 10.dp,
                    ),
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(horizontal = 20.dp),
                ) {
                    Suggestions.forEach { suggestion ->
                        AssistChip(
                            onClick = { query = suggestion },
                            label = { Text(suggestion, maxLines = 1) },
                            shape = MaterialTheme.shapes.extraLarge,
                            colors = AssistChipDefaults.assistChipColors(
                                containerColor =
                                    MaterialTheme.colorScheme.surfaceContainerHigh,
                            ),
                            border = AssistChipDefaults.assistChipBorder(
                                enabled = true,
                                borderColor = Color.Transparent,
                            ),
                            modifier = Modifier.heightIn(min = 48.dp),
                        )
                    }
                }
                EmptyState(
                    title = "Busque no Hail Games",
                    text = "Digite um jogo, método ou chip — ou toque numa sugestão acima.",
                    icon = Icons.Filled.Search,
                    modifier = Modifier.weight(1f),
                )
            }
            postResults.isEmpty() && gameResults.isEmpty() -> EmptyState(
                title = "Nada para “$query”",
                text = "Nenhum artigo ou jogo casa com todos os termos. Tente menos palavras.",
                icon = Icons.Filled.SearchOff,
                actionLabel = "Limpar busca",
                onAction = { query = "" },
            )
            else -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 20.dp, end = 20.dp, top = 16.dp, bottom = 24.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                if (postResults.isNotEmpty()) {
                    item(key = "h-artigos") {
                        SectionHeader("Artigos", count = postResults.size)
                    }
                    items(postResults, key = { "post-${it.slug}" }) { post ->
                        PostCard(
                            post,
                            onClick = { onOpenPost(post) },
                            modifier = Modifier.animateItem(),
                        )
                    }
                }
                if (gameResults.isNotEmpty()) {
                    item(key = "h-jogos") {
                        SectionHeader(
                            "Jogos do catálogo",
                            count = gameResults.size,
                            modifier = Modifier.padding(top = 12.dp),
                        )
                    }
                    items(gameResults, key = { "game-${it.videoId}" }) { game ->
                        GameCard(
                            game,
                            onWatch = { openUrl(context, game.videoUrl) },
                            modifier = Modifier.animateItem(),
                        )
                    }
                }
            }
        }
    }
}
