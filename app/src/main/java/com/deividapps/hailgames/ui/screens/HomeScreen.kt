package com.deividapps.hailgames.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.deividapps.hailgames.data.model.Post
import com.deividapps.hailgames.ui.components.EmptyState
import com.deividapps.hailgames.ui.components.PostCard
import com.deividapps.hailgames.ui.components.SectionHeader

/**
 * Home = tela inicial do canal: primeiro destaque vira hero (capa
 * grande, titulo sobre a imagem), demais destaques e artigos em
 * cartoes 16:9 com respiro generoso. Entrada das listas com
 * animateItem (fade/posicao do proprio LazyColumn, sem jank).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    posts: List<Post>,
    refreshing: Boolean,
    onRefresh: () -> Unit,
    onOpenPost: (Post) -> Unit,
    modifier: Modifier = Modifier,
) {
    val sorted = remember(posts) {
        posts.sortedWith(compareByDescending<Post> { it.date }.thenBy { it.sortOrder })
    }
    val featured = remember(sorted) { sorted.filter { it.featured } }
    val rest = remember(sorted) { sorted.filter { !it.featured } }

    PullToRefreshBox(
        isRefreshing = refreshing,
        onRefresh = onRefresh,
        modifier = modifier.fillMaxSize(),
    ) {
        if (sorted.isEmpty()) {
            EmptyState(
                title = "Nenhum artigo ainda",
                text = "Quando o canal publicar, os artigos aparecem aqui. Puxe para atualizar.",
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 20.dp, end = 20.dp, top = 8.dp, bottom = 24.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                if (featured.isNotEmpty()) {
                    item(key = "header-destaques") {
                        SectionHeader(
                            "Destaques",
                            subtitle = "Ports e emulação testados no canal",
                        )
                    }
                    itemsIndexed(
                        featured,
                        key = { _, post -> "destaque-${post.slug}" },
                    ) { index, post ->
                        PostCard(
                            post,
                            onClick = { onOpenPost(post) },
                            featured = true,
                            hero = index == 0,
                            modifier = Modifier.animateItem(),
                        )
                    }
                }
                item(key = "header-ultimos") {
                    SectionHeader(
                        if (featured.isEmpty()) "Últimos artigos" else "Mais artigos",
                        subtitle = "Guias, downloads oficiais e testes",
                        count = rest.size.takeIf { it > 0 },
                        modifier = Modifier.padding(top = 12.dp),
                    )
                }
                itemsIndexed(rest, key = { _, post -> post.slug }) { _, post ->
                    PostCard(
                        post,
                        onClick = { onOpenPost(post) },
                        modifier = Modifier.animateItem(),
                    )
                }
            }
        }
    }
}
