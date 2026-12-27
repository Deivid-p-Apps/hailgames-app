package com.deividapps.hailgames.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.deividapps.hailgames.R
import com.deividapps.hailgames.data.Formatting
import com.deividapps.hailgames.data.Season
import com.deividapps.hailgames.data.SeasonPreference
import com.deividapps.hailgames.data.ThemeMode
import com.deividapps.hailgames.data.model.Post
import com.deividapps.hailgames.ui.components.ErrorState
import com.deividapps.hailgames.ui.components.LoadingState
import com.deividapps.hailgames.ui.screens.CatalogScreen
import com.deividapps.hailgames.ui.screens.HomeScreen
import com.deividapps.hailgames.ui.screens.PostDetailScreen
import com.deividapps.hailgames.ui.screens.SearchScreen
import com.deividapps.hailgames.ui.screens.SettingsScreen
import com.deividapps.hailgames.ui.seasonal.SeasonalBottomBar
import com.deividapps.hailgames.ui.seasonal.SeasonalParticles

enum class Tab(val label: String, val icon: ImageVector) {
    HOME("Início", Icons.Filled.Home),
    CATALOG("Catálogo", Icons.Filled.SportsEsports),
    SEARCH("Busca", Icons.Filled.Search),
    SETTINGS("Configurações", Icons.Filled.Settings),
}

/**
 * Navegacao inferior (decisao do dono: SEM drawer neste app).
 * Artigo aberto e uma camada sobre a aba atual; voltar fecha o artigo,
 * depois volta para Inicio, so entao sai do app.
 */
@Composable
fun AppRoot(viewModel: HailViewModel) {
    val content by viewModel.content.collectAsStateWithLifecycle()
    val refreshing by viewModel.refreshing.collectAsStateWithLifecycle()
    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
    val seasonPreference by viewModel.seasonPreference.collectAsStateWithLifecycle()
    val effectiveSeason by viewModel.effectiveSeason.collectAsStateWithLifecycle()
    val darkTheme = when (themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val message by viewModel.message.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(message) {
        message?.let {
            snackbar.showSnackbar(it)
            viewModel.consumeMessage()
        }
    }

    AppRootContent(
        content = content,
        refreshing = refreshing,
        themeMode = themeMode,
        darkTheme = darkTheme,
        seasonPreference = seasonPreference,
        effectiveSeason = effectiveSeason,
        snackbar = snackbar,
        onRefresh = { viewModel.refresh() },
        onRetry = { viewModel.retry() },
        onThemeMode = { viewModel.setThemeMode(it) },
        onSeasonPreference = { viewModel.setSeasonPreference(it) },
    )
}

/**
 * App inteiro sem ViewModel (a prova visual dos screenshot tests usa
 * esta funcao com o seed real: top bar, NavigationBar real, monte
 * sazonal e particulas em instante fixo). Os parametros initial* so
 * posicionam a primeira tela; o comportamento e o mesmo do app.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppRootContent(
    content: ContentState,
    refreshing: Boolean,
    themeMode: ThemeMode,
    darkTheme: Boolean,
    seasonPreference: SeasonPreference,
    effectiveSeason: Season?,
    snackbar: SnackbarHostState,
    onRefresh: () -> Unit,
    onRetry: () -> Unit,
    onThemeMode: (ThemeMode) -> Unit,
    onSeasonPreference: (SeasonPreference) -> Unit,
    initialTab: Tab = Tab.HOME,
    initialOpenSlug: String? = null,
    initialSearchQuery: String = "",
    settingsStartOnSeasonPage: Boolean = false,
    settingsStartOnAppearancePage: Boolean = false,
    catalogInitialExpandedId: String? = null,
    staticParticlesTime: Float? = null,
) {
    var tab by rememberSaveable { mutableStateOf(initialTab) }
    var openSlug by rememberSaveable { mutableStateOf(initialOpenSlug) }
    val context = LocalContext.current

    val ready = content as? ContentState.Ready
    val openPost: Post? = ready?.posts?.firstOrNull { it.slug == openSlug }

    BackHandler(enabled = openPost != null) { openSlug = null }
    BackHandler(enabled = openPost == null && tab != Tab.HOME) { tab = Tab.HOME }

    Scaffold(
        topBar = {
            if (openPost != null) {
                TopAppBar(
                    title = {
                        // Categoria do artigo, nao o generico "Artigo".
                        Text(
                            openPost.categories.firstOrNull()
                                ?.let { Formatting.categoryLabel(it) }
                                ?: "Artigo",
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = { openSlug = null }) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Voltar",
                            )
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = {
                                shareText(
                                    context,
                                    openPost.title,
                                    "${openPost.title}\n${openPost.siteUrl}",
                                )
                            },
                        ) {
                            Icon(
                                Icons.Filled.Share,
                                contentDescription = "Compartilhar artigo",
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                    ),
                )
            } else {
                TopAppBar(
                    title = { BrandLockup() },
                    actions = {
                        RefreshAction(
                            refreshing = refreshing,
                            onRefresh = onRefresh,
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                    ),
                )
            }
        },
        bottomBar = {
            if (openPost == null) {
                SeasonalBottomBar(season = effectiveSeason, darkTheme = darkTheme) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                        tonalElevation = 0.dp,
                    ) {
                        Tab.entries.forEach { item ->
                            NavigationBarItem(
                                selected = tab == item,
                                onClick = { tab = item },
                                icon = { Icon(item.icon, contentDescription = null) },
                                label = { Text(item.label) },
                                alwaysShowLabel = true,
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor =
                                        MaterialTheme.colorScheme.onTertiaryContainer,
                                    selectedTextColor =
                                        MaterialTheme.colorScheme.onSurface,
                                    indicatorColor =
                                        MaterialTheme.colorScheme.tertiaryContainer,
                                    unselectedIconColor =
                                        MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor =
                                        MaterialTheme.colorScheme.onSurfaceVariant,
                                ),
                            )
                        }
                    }
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        Box(Modifier.padding(padding)) {
            // Transicao curta entre abas/artigo: desliza na direcao da
            // leitura e funde -- fluidez sem compor a tela duas vezes
            // por tempo longo (playbook 02).
            val screenKey = openPost?.slug?.let { "artigo-$it" } ?: "aba-${tab.name}"
            AnimatedContent(
                targetState = screenKey,
                transitionSpec = {
                    val entering = targetState.startsWith("artigo-")
                    (slideInHorizontally(tween(240)) { width ->
                        if (entering) width / 6 else -width / 6
                    } + fadeIn(tween(240))) togetherWith
                        (slideOutHorizontally(tween(240)) { width ->
                            if (entering) -width / 8 else width / 8
                        } + fadeOut(tween(180)))
                },
                label = "telas",
            ) { key ->
                // A tela que SAI tambem e desenhada pela chave dela (nao
                // pelo estado novo), senao a transicao mostra a tela
                // nova deslizando dos dois lados.
                val keyPost = if (key.startsWith("artigo-")) {
                    ready?.posts?.firstOrNull {
                        it.slug == key.removePrefix("artigo-")
                    }
                } else {
                    null
                }
                val keyTab = if (key.startsWith("aba-")) {
                    runCatching { Tab.valueOf(key.removePrefix("aba-")) }
                        .getOrDefault(tab)
                } else {
                    tab
                }
                when {
                    keyPost != null -> PostDetailScreen(keyPost)
                    content is ContentState.Loading -> LoadingState()
                    content is ContentState.Error -> ErrorState(
                        message = (content as ContentState.Error).message,
                        onRetry = onRetry,
                    )
                    ready != null -> when (keyTab) {
                        Tab.HOME -> HomeScreen(
                            posts = ready.posts,
                            refreshing = refreshing,
                            onRefresh = onRefresh,
                            onOpenPost = { openSlug = it.slug },
                        )
                        Tab.CATALOG -> CatalogScreen(
                            games = ready.games,
                            refreshing = refreshing,
                            onRefresh = onRefresh,
                            initialExpandedId = catalogInitialExpandedId,
                        )
                        Tab.SEARCH -> SearchScreen(
                            posts = ready.posts,
                            games = ready.games,
                            onOpenPost = { openSlug = it.slug },
                            initialQuery = initialSearchQuery,
                        )
                        Tab.SETTINGS -> SettingsScreen(
                            themeMode = themeMode,
                            onThemeMode = onThemeMode,
                            seasonPreference = seasonPreference,
                            effectiveSeason = effectiveSeason,
                            onSeasonPreference = onSeasonPreference,
                            darkTheme = darkTheme,
                            startOnSeasonPage = settingsStartOnSeasonPage,
                            startOnAppearancePage = settingsStartOnAppearancePage,
                        )
                    }
                    else -> LoadingState()
                }
            }
            // Decoracao sazonal sobre o conteudo; toque atravessa
            // (sem pointerInput) e nunca bloqueia botoes/leitura.
            effectiveSeason?.let { season ->
                SeasonalParticles(
                    season = season,
                    darkTheme = darkTheme,
                    modifier = Modifier.fillMaxSize(),
                    staticTimeSeconds = staticParticlesTime,
                )
            }
        }
    }
}

/**
 * Marca no topo: avatar HG real + nome do canal.
 *
 * O avatar e um PNG em drawable-nodpi (hg_avatar), NUNCA o
 * R.mipmap.ic_launcher: no aparelho o ic_launcher resolve para o XML
 * adaptativo (mipmap-anydpi-v26) e painterResource lanca
 * IllegalArgumentException ("Only VectorDrawables and rasterized
 * asset types are supported") -- foi o crash ao abrir no Edge do
 * dono. PNG rasterizado e o tipo que painterResource aceita.
 */
@Composable
private fun BrandLockup() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Image(
            painter = painterResource(R.drawable.hg_avatar),
            contentDescription = null,
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant,
                    shape = CircleShape,
                ),
        )
        Column(Modifier.padding(start = 11.dp)) {
            Text(
                text = "HAIL GAMES",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = 19.sp,
                    lineHeight = 22.sp,
                    letterSpacing = 1.2.sp,
                ),
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
            )
            Text(
                text = "Jogos de PC e console no Android",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}

/** Atualizar com giro enquanto o refresh roda (feedback, nao enfeite). */
@Composable
private fun RefreshAction(refreshing: Boolean, onRefresh: () -> Unit) {
    val rotation = if (refreshing) {
        val transition = rememberInfiniteTransition(label = "refresh")
        val animated by transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(900, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "refresh-rotation",
        )
        animated
    } else {
        0f
    }
    IconButton(onClick = onRefresh, enabled = !refreshing) {
        Icon(
            Icons.Filled.Refresh,
            contentDescription = "Atualizar conteúdo",
            modifier = Modifier.rotate(rotation),
        )
    }
}
