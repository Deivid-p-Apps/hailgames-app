package com.deividapps.hailgames.screenshot

import android.graphics.BitmapFactory
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import com.deividapps.hailgames.data.Season
import com.deividapps.hailgames.data.SeasonPreference
import com.deividapps.hailgames.data.ThemeMode
import com.deividapps.hailgames.data.model.HailJson
import com.deividapps.hailgames.data.model.SeedData
import com.deividapps.hailgames.ui.AppRootContent
import com.deividapps.hailgames.ui.ContentState
import com.deividapps.hailgames.ui.Tab
import com.deividapps.hailgames.ui.components.CoverImage
import com.deividapps.hailgames.ui.components.LocalCoverFixtures
import com.deividapps.hailgames.ui.theme.HailgamesTheme
import com.github.takahirom.roborazzi.captureRoboImage
import java.io.File
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Prova visual do app COMO O USUARIO VE: AppRootContent completo (top
 * bar, NavigationBar real, monte sazonal, particulas em instante fixo
 * de 3.7s), conteudo do seed REAL (assets/seed.json: 11 posts, 28
 * jogos) e capas REAIS.
 *
 * Capas sem rede: fixtures em src/test/resources/covers/<videoId>.jpg,
 * baixadas uma vez em 27/12/2026 de i.ytimg.com (hq720; Colin McRae
 * raL-fleVZRc nao tem hq720 -- 404 -- veio do hqdefault), recortadas
 * p/ 16:9 e reduzidas a 640x360 JPEG q72 (12 arquivos, 596 KB no
 * total). Sao as thumbnails reais dos videos do canal, nao placeholder
 * disfarcado: posts sem video (guias) mostram o placeholder da marca,
 * igual no aparelho. A injecao e via LocalCoverFixtures (costura so de
 * teste; em producao o Coil busca a URL).
 *
 * Goldens em src/test/snapshots: nesta rodada o CI grava (record) e
 * verifica determinismo (verify); o coordenador commita os goldens do
 * artefato e a rodada seguinte vira verify-only.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w412dp-h892dp", sdk = [35])
class ScreenshotTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun capture(mode: ThemeMode, content: @Composable () -> Unit) {
        composeRule.setContent {
            CompositionLocalProvider(LocalCoverFixtures provides coverFixtures) {
                HailgamesTheme(mode = mode) {
                    Surface(Modifier.fillMaxSize()) {
                        Box(Modifier.size(412.dp, 892.dp)) { content() }
                    }
                }
            }
        }
        composeRule.onRoot().captureRoboImage()
    }

    /** App inteiro numa aba/estacao/tema, com o seed real. */
    @Composable
    private fun AppShot(
        dark: Boolean,
        season: Season?,
        tab: Tab = Tab.HOME,
        openSlug: String? = null,
        searchQuery: String = "",
        settingsSeasonPage: Boolean = false,
        settingsAppearancePage: Boolean = false,
        catalogExpandedId: String? = null,
        content: ContentState = ContentState.Ready(seed.posts, seed.games),
    ) {
        AppRootContent(
            content = content,
            refreshing = false,
            themeMode = if (dark) ThemeMode.DARK else ThemeMode.LIGHT,
            darkTheme = dark,
            seasonPreference = season?.let { SeasonPreference.valueOf(it.name) }
                ?: SeasonPreference.OFF,
            effectiveSeason = season,
            snackbar = remember { SnackbarHostState() },
            onRefresh = {},
            onRetry = {},
            onThemeMode = {},
            onSeasonPreference = {},
            initialTab = tab,
            initialOpenSlug = openSlug,
            initialSearchQuery = searchQuery,
            settingsStartOnSeasonPage = settingsSeasonPage,
            settingsStartOnAppearancePage = settingsAppearancePage,
            catalogInitialExpandedId = catalogExpandedId,
            staticParticlesTime = 3.7f,
        )
    }

    // ---- Telas principais (claro/escuro) ----

    @Test
    fun homeClaro() = capture(ThemeMode.LIGHT) {
        AppShot(dark = false, season = null)
    }

    @Test
    fun homeEscuro() = capture(ThemeMode.DARK) {
        AppShot(dark = true, season = null)
    }

    @Test
    fun catalogoClaro() = capture(ThemeMode.LIGHT) {
        // Primeiro jogo expandido: detalhes integrados ao card e campo
        // "nao informado" escondido (Ultimate Spider-Man).
        AppShot(
            dark = false, season = Season.AUTUMN, tab = Tab.CATALOG,
            catalogExpandedId = seed.games.first().videoId,
        )
    }

    @Test
    fun catalogoEscuro() = capture(ThemeMode.DARK) {
        AppShot(dark = true, season = Season.WINTER, tab = Tab.CATALOG)
    }

    @Test
    fun buscaClaro() = capture(ThemeMode.LIGHT) {
        AppShot(
            dark = false, season = Season.SPRING, tab = Tab.SEARCH,
            searchQuery = "sonic",
        )
    }

    @Test
    fun configuracoesEstacoesClaro() = capture(ThemeMode.LIGHT) {
        AppShot(
            dark = false, season = Season.WINTER, tab = Tab.SETTINGS,
            settingsSeasonPage = true,
        )
    }

    @Test
    fun configuracoesEstacoesEscuro() = capture(ThemeMode.DARK) {
        AppShot(
            dark = true, season = Season.SPRING, tab = Tab.SETTINGS,
            settingsSeasonPage = true,
        )
    }

    @Test
    fun artigoClaro() = capture(ThemeMode.LIGHT) {
        AppShot(
            dark = false, season = Season.SUMMER,
            openSlug = "sonic-rush-rescreened-android",
        )
    }

    @Test
    fun artigoEscuro() = capture(ThemeMode.DARK) {
        AppShot(
            dark = true, season = Season.SUMMER,
            openSlug = "biomutant-android-3decker-nx",
        )
    }

    /** Placeholder/erro de capa: nunca retangulo vazio. */
    @Test
    fun capaPlaceholderClaro() = capture(ThemeMode.LIGHT) {
        Column(Modifier.padding(16.dp)) {
            Text(
                "Sem capa (guia sem vídeo)",
                style = MaterialTheme.typography.titleMedium,
            )
            CoverImage(
                url = null,
                contentDescription = null,
                fallbackLabel = "Guias",
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .padding(top = 8.dp),
            )
            Text(
                "Capa que falhou / offline",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 24.dp),
            )
            CoverImage(
                url = "https://i.ytimg.com/vi/inexistente00/hq720.jpg",
                fallbackUrl = "https://i.ytimg.com/vi/inexistente00/hqdefault.jpg",
                contentDescription = null,
                fallbackLabel = "Port nativo",
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .padding(top = 8.dp),
            )
        }
    }


    // ---- Configuracoes raiz/aparencia + estados (redesign 1.1.0) ----

    @Test
    fun configuracoesClaro() = capture(ThemeMode.LIGHT) {
        AppShot(dark = false, season = Season.SUMMER, tab = Tab.SETTINGS)
    }

    @Test
    fun configuracoesEscuro() = capture(ThemeMode.DARK) {
        AppShot(dark = true, season = null, tab = Tab.SETTINGS)
    }

    @Test
    fun aparenciaClaro() = capture(ThemeMode.LIGHT) {
        AppShot(
            dark = false, season = null, tab = Tab.SETTINGS,
            settingsAppearancePage = true,
        )
    }

    @Test
    fun buscaVaziaClaro() = capture(ThemeMode.LIGHT) {
        AppShot(dark = false, season = null, tab = Tab.SEARCH)
    }

    @Test
    fun carregandoClaro() = capture(ThemeMode.LIGHT) {
        AppShot(
            dark = false, season = null,
            content = ContentState.Loading,
        )
    }

    @Test
    fun erroClaro() = capture(ThemeMode.LIGHT) {
        AppShot(
            dark = false, season = null,
            content = ContentState.Error(
                "Sem conexão e sem cache ainda. Verifique a rede e tente de novo."
            ),
        )
    }

    // ---- 4 estacoes sobre a barra real (claro/escuro) ----

    @Test
    fun invernoClaro() = capture(ThemeMode.LIGHT) {
        AppShot(dark = false, season = Season.WINTER)
    }

    @Test
    fun invernoEscuro() = capture(ThemeMode.DARK) {
        AppShot(dark = true, season = Season.WINTER)
    }

    @Test
    fun outonoClaro() = capture(ThemeMode.LIGHT) {
        AppShot(dark = false, season = Season.AUTUMN)
    }

    @Test
    fun outonoEscuro() = capture(ThemeMode.DARK) {
        AppShot(dark = true, season = Season.AUTUMN)
    }

    @Test
    fun primaveraClaro() = capture(ThemeMode.LIGHT) {
        AppShot(dark = false, season = Season.SPRING)
    }

    @Test
    fun primaveraEscuro() = capture(ThemeMode.DARK) {
        AppShot(dark = true, season = Season.SPRING)
    }

    @Test
    fun veraoClaro() = capture(ThemeMode.LIGHT) {
        AppShot(dark = false, season = Season.SUMMER)
    }

    @Test
    fun veraoEscuro() = capture(ThemeMode.DARK) {
        AppShot(dark = true, season = Season.SUMMER)
    }

    private companion object {
        val seed: SeedData by lazy {
            val candidates = listOf(
                File("src/main/assets/seed.json"),
                File("app/src/main/assets/seed.json"),
            )
            val file = candidates.firstOrNull { it.exists() }
                ?: error("seed.json nao encontrado a partir de ${File(".").absolutePath}")
            HailJson.parseSeed(file.readText())
        }

        /** URL real da capa -> bitmap da fixture local correspondente. */
        val coverFixtures: Map<String, ImageBitmap> by lazy {
            val byVideoId = mutableMapOf<String, ImageBitmap>()
            fun bitmapFor(videoId: String): ImageBitmap? =
                byVideoId.getOrPut(videoId) {
                    val stream = ScreenshotTest::class.java
                        .getResourceAsStream("/covers/$videoId.jpg")
                        ?: return null
                    stream.use { BitmapFactory.decodeStream(it) }
                        ?.asImageBitmap() ?: return null
                }
            buildMap {
                for (post in seed.posts) {
                    val videoId = post.videoId ?: continue
                    val bitmap = bitmapFor(videoId) ?: continue
                    post.coverUrl?.let { put(it, bitmap) }
                    post.coverFallbackUrl?.let { put(it, bitmap) }
                }
                for (game in seed.games) {
                    val bitmap = bitmapFor(game.videoId) ?: continue
                    put(game.thumbnailUrl, bitmap)
                    put(game.thumbnailFallbackUrl, bitmap)
                }
            }
        }
    }
}
