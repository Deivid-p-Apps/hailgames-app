package com.deividapps.hailgames.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.deividapps.hailgames.data.Search
import com.deividapps.hailgames.data.model.CatalogGame
import com.deividapps.hailgames.data.model.Post
import com.deividapps.hailgames.ui.components.EmptyState
import com.deividapps.hailgames.ui.components.GameCard
import com.deividapps.hailgames.ui.components.PostCard
import com.deividapps.hailgames.ui.components.SectionHeader
import com.deividapps.hailgames.ui.openUrl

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
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("Buscar artigos e jogos") },
            placeholder = { Text("Ex.: Sonic, port nativo, 888+") },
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

        when {
            query.isBlank() -> EmptyState(
                title = "Busque no Hail Games",
                text = "Artigos e jogos testados, sem precisar de acento: " +
                    "tente “sonic”, “machlator” ou “classicos”.",
                icon = Icons.Filled.Search,
            )
            postResults.isEmpty() && gameResults.isEmpty() -> EmptyState(
                title = "Nada para “$query”",
                text = "Nenhum artigo ou jogo casa com todos os termos. Tente menos palavras.",
                icon = Icons.Filled.SearchOff,
                actionLabel = "Limpar busca",
                onAction = { query = "" },
            )
            else -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (postResults.isNotEmpty()) {
                    item(key = "h-artigos") {
                        SectionHeader("Artigos (${postResults.size})")
                    }
                    items(postResults, key = { "post-${it.slug}" }) { post ->
                        PostCard(post, onClick = { onOpenPost(post) })
                    }
                }
                if (gameResults.isNotEmpty()) {
                    item(key = "h-jogos") {
                        SectionHeader(
                            "Jogos do catálogo (${gameResults.size})",
                            modifier = Modifier.padding(top = 8.dp),
                        )
                    }
                    items(gameResults, key = { "game-${it.videoId}" }) { game ->
                        GameCard(game, onWatch = { openUrl(context, game.videoUrl) })
                    }
                }
            }
        }
    }
}
