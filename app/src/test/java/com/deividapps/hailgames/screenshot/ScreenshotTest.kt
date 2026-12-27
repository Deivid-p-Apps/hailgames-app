package com.deividapps.hailgames.screenshot

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import com.deividapps.hailgames.data.Season
import com.deividapps.hailgames.data.ThemeMode
import com.deividapps.hailgames.ui.components.PostCard
import com.deividapps.hailgames.ui.components.SectionHeader
import com.deividapps.hailgames.ui.seasonal.SeasonalBottomBar
import com.deividapps.hailgames.ui.seasonal.SeasonalParticles
import com.deividapps.hailgames.data.model.BodyBlock
import com.deividapps.hailgames.data.model.CatalogGame
import com.deividapps.hailgames.data.model.DownloadInfo
import com.deividapps.hailgames.data.model.FaqItem
import com.deividapps.hailgames.data.model.Post
import com.deividapps.hailgames.ui.screens.CatalogScreen
import com.deividapps.hailgames.ui.screens.HomeScreen
import com.deividapps.hailgames.ui.screens.PostDetailScreen
import com.deividapps.hailgames.ui.screens.SearchScreen
import com.deividapps.hailgames.ui.screens.SettingsScreen
import com.deividapps.hailgames.ui.theme.HailgamesTheme
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Screenshots reais das telas (Roborazzi/Robolectric, sem rede: capas
 * nulas viram placeholder da marca; thumbnails ficam no estado de
 * carregamento sobre o container). Goldens em src/test/snapshots,
 * gravados com recordRoborazziDebug e conferidos no CI com
 * verifyRoborazziDebug.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w412dp-h892dp", sdk = [35])
class ScreenshotTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun capture(mode: ThemeMode, content: @Composable () -> Unit) {
        composeRule.setContent {
            HailgamesTheme(mode = mode) {
                Surface(Modifier.fillMaxSize()) {
                    Box(Modifier.size(412.dp, 892.dp)) { content() }
                }
            }
        }
        composeRule.onRoot().captureRoboImage()
    }

    @Test
    fun homeClaro() = capture(ThemeMode.LIGHT) {
        HomeScreen(samplePosts, refreshing = false, onRefresh = {}, onOpenPost = {})
    }

    @Test
    fun homeEscuro() = capture(ThemeMode.DARK) {
        HomeScreen(samplePosts, refreshing = false, onRefresh = {}, onOpenPost = {})
    }

    @Test
    fun catalogoClaro() = capture(ThemeMode.LIGHT) {
        CatalogScreen(sampleGames, refreshing = false, onRefresh = {})
    }

    @Test
    fun buscaClaro() = capture(ThemeMode.LIGHT) {
        SearchScreen(samplePosts, sampleGames, onOpenPost = {})
    }

    @Test
    fun configuracoesClaro() = capture(ThemeMode.LIGHT) {
        SettingsScreen(ThemeMode.SYSTEM, onThemeMode = {})
    }

    @Test
    fun artigoClaro() = capture(ThemeMode.LIGHT) {
        PostDetailScreen(samplePosts.first { it.download != null })
    }

    @Test
    fun artigoEscuro() = capture(ThemeMode.DARK) {
        PostDetailScreen(samplePosts.first { it.download != null })
    }

    // ---- Estacoes: acumulo sobre a NavigationBar + particulas ----
    // Instante fixo (3.7s) para golden deterministico.

    @Composable
    private fun SeasonHarness(season: Season, dark: Boolean) {
        Box(Modifier.fillMaxSize()) {
            Column(Modifier.padding(16.dp)) {
                SectionHeader("Destaques")
                PostCard(
                    samplePosts.first(),
                    onClick = {},
                    featured = true,
                    modifier = Modifier.padding(top = 16.dp),
                )
                Text(
                    text = "Conteúdo do app atrás da decoração sazonal.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 16.dp),
                )
            }
            SeasonalParticles(
                season = season,
                darkTheme = dark,
                modifier = Modifier.fillMaxSize(),
                staticTimeSeconds = 3.7f,
            )
            SeasonalBottomBar(
                season = season,
                darkTheme = dark,
                modifier = Modifier.align(Alignment.BottomCenter),
            ) {
                NavigationBar {
                    NavigationBarItem(
                        selected = true, onClick = {},
                        icon = { Icon(Icons.Filled.Home, contentDescription = null) },
                        label = { Text("Início") },
                    )
                    NavigationBarItem(
                        selected = false, onClick = {},
                        icon = { Icon(Icons.Filled.SportsEsports, contentDescription = null) },
                        label = { Text("Catálogo") },
                    )
                    NavigationBarItem(
                        selected = false, onClick = {},
                        icon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        label = { Text("Busca") },
                    )
                    NavigationBarItem(
                        selected = false, onClick = {},
                        icon = { Icon(Icons.Filled.Settings, contentDescription = null) },
                        label = { Text("Configurações") },
                    )
                }
            }
        }
    }

    @Test
    fun invernoClaro() = capture(ThemeMode.LIGHT) { SeasonHarness(Season.WINTER, dark = false) }

    @Test
    fun invernoEscuro() = capture(ThemeMode.DARK) { SeasonHarness(Season.WINTER, dark = true) }

    @Test
    fun outonoClaro() = capture(ThemeMode.LIGHT) { SeasonHarness(Season.AUTUMN, dark = false) }

    @Test
    fun outonoEscuro() = capture(ThemeMode.DARK) { SeasonHarness(Season.AUTUMN, dark = true) }

    @Test
    fun primaveraClaro() = capture(ThemeMode.LIGHT) { SeasonHarness(Season.SPRING, dark = false) }

    @Test
    fun primaveraEscuro() = capture(ThemeMode.DARK) { SeasonHarness(Season.SPRING, dark = true) }

    @Test
    fun veraoClaro() = capture(ThemeMode.LIGHT) { SeasonHarness(Season.SUMMER, dark = false) }

    @Test
    fun veraoEscuro() = capture(ThemeMode.DARK) { SeasonHarness(Season.SUMMER, dark = true) }

    private companion object {
        val samplePosts = listOf(
            Post(
                slug = "sonic-rush", title = "Sonic Rush no Android sem emulador: port Rescreened",
                summary = "O clássico do Nintendo DS rodando nativo no Android, em tela cheia.",
                lead = "O clássico do Nintendo DS rodando nativo no Android, sem emulador e em tela cheia: é o Sonic Rush Rescreened.",
                date = "2026-12-27", categories = listOf("port-nativo"),
                tags = listOf("Sonic Rush", "Rescreened"), featured = true,
                videoId = null, coverPath = null,
                download = DownloadInfo(
                    label = "Baixar o port (v0.9.3-beta)",
                    url = "https://github.com/lachateauquay/Sonic-Rush-Rescreened/releases",
                    sourceLabel = "Código-fonte no GitHub",
                    sourceUrl = "https://github.com/lachateauquay/Sonic-Rush-Rescreened",
                    version = "v0.9.3-beta — APK arm64-v8a",
                    note = "Release oficial do projeto. O port não inclui arquivos do jogo.",
                ),
                body = listOf(
                    BodyBlock.Heading("Requisitos"),
                    BodyBlock.BulletList(listOf("Android 10 ou superior.", "Aparelho ARM64.")),
                    BodyBlock.Heading("Como instalar"),
                    BodyBlock.NumberedList(listOf("Baixe o APK oficial.", "Instale e selecione sua cópia.")),
                ),
                faq = listOf(FaqItem("É um emulador?", "Não: é port nativo, sem emulador.")),
                readingTimeMin = 2, sortOrder = 0,
            ),
            Post(
                slug = "guia", title = "Meu Snapdragon roda? Como comparar seu celular",
                summary = "Aprenda a comparar chipset, RAM e temperatura com a referência do canal.",
                lead = "", date = "2026-12-27", categories = listOf("guias"),
                tags = listOf("Snapdragon 888+"), featured = false,
                videoId = null, coverPath = null, download = null,
                body = listOf(BodyBlock.Paragraph("Texto do guia.")),
                faq = emptyList(), readingTimeMin = 2, sortOrder = 1,
            ),
        )

        val sampleGames = listOf(
            CatalogGame(
                title = "Ultimate Spider-Man", videoTitle = "Spider Man no Android",
                videoId = "LGqLyEXz7GA", views = 4877, methodKey = "nao-informado",
                methodLabel = "Método não informado no vídeo", chipRef = "Não informado",
                platformOriginal = "Consoles da geração PS2 (2005)",
                description = "Gameplay do clássico do Homem-Aranha no celular.",
                tags = listOf("Homem-Aranha"), sortOrder = 0,
            ),
            CatalogGame(
                title = "Sonic Rush", videoTitle = "Sonic Rush nativo",
                videoId = "zvUGD0IX828", views = 180, methodKey = "port-nativo",
                methodLabel = "Port nativo — Rescreened", chipRef = "Snapdragon 888+",
                platformOriginal = "Nintendo DS",
                description = "Port nativo em tela cheia, sem emulador.",
                tags = listOf("Sonic"), sortOrder = 1,
            ),
            CatalogGame(
                title = "Resident Evil Village", videoTitle = "Village no 888+",
                videoId = "HQPyiaoV83Y", views = 251, methodKey = "machlator",
                methodLabel = "Machlator LD", chipRef = "Snapdragon 888+",
                platformOriginal = "PC",
                description = "Terror em primeira pessoa no celular.",
                tags = listOf("Resident Evil"), sortOrder = 2,
            ),
        )
    }
}
