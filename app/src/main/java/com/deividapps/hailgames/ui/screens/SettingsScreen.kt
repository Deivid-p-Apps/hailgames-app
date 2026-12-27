package com.deividapps.hailgames.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material3.Card
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.deividapps.hailgames.BuildConfig
import com.deividapps.hailgames.data.Season
import com.deividapps.hailgames.data.SeasonPreference
import com.deividapps.hailgames.data.ThemeMode
import com.deividapps.hailgames.ui.Tab
import com.deividapps.hailgames.ui.components.SectionHeader
import com.deividapps.hailgames.ui.seasonal.SeasonalBottomBar
import com.deividapps.hailgames.ui.seasonal.SeasonalParticles
import com.deividapps.hailgames.ui.openUrl

private enum class SettingsPage { ROOT, APPEARANCE, SEASON, ABOUT }

@Composable
fun SettingsScreen(
    themeMode: ThemeMode,
    onThemeMode: (ThemeMode) -> Unit,
    seasonPreference: SeasonPreference = SeasonPreference.AUTO,
    effectiveSeason: Season? = null,
    onSeasonPreference: (SeasonPreference) -> Unit = {},
    modifier: Modifier = Modifier,
    darkTheme: Boolean = false,
    startOnSeasonPage: Boolean = false,
) {
    var page by rememberSaveable {
        mutableStateOf(if (startOnSeasonPage) SettingsPage.SEASON else SettingsPage.ROOT)
    }
    // Estacao mostrada na previa: segue o toque na opcao na hora, antes
    // mesmo de voltar para a tela principal.
    var previewSeason by remember { mutableStateOf(effectiveSeason) }
    BackHandler(enabled = page != SettingsPage.ROOT) { page = SettingsPage.ROOT }

    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        when (page) {
            SettingsPage.ROOT -> {
                SettingsRow(
                    icon = Icons.Filled.DarkMode,
                    title = "Aparência",
                    summary = "Tema: ${themeLabel(themeMode)}",
                    onClick = { page = SettingsPage.APPEARANCE },
                )
                SettingsRow(
                    icon = Icons.Filled.AcUnit,
                    title = "Estações",
                    summary = seasonSummary(seasonPreference, effectiveSeason),
                    onClick = { page = SettingsPage.SEASON },
                )
                SettingsRow(
                    icon = Icons.Filled.Info,
                    title = "Sobre o app",
                    summary = "Versão ${BuildConfig.VERSION_NAME} · site e canal",
                    onClick = { page = SettingsPage.ABOUT },
                )
            }
            SettingsPage.APPEARANCE -> {
                SubHeader("Aparência") { page = SettingsPage.ROOT }
                Text(
                    text = "O padrão segue o sistema. O tema claro é o papel/vermelho " +
                        "do site; o escuro mantém a mesma identidade em tinta.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                ThemeOption(
                    label = "Seguir o sistema",
                    selected = themeMode == ThemeMode.SYSTEM,
                ) { onThemeMode(ThemeMode.SYSTEM) }
                ThemeOption(
                    label = "Claro (papel)",
                    selected = themeMode == ThemeMode.LIGHT,
                ) { onThemeMode(ThemeMode.LIGHT) }
                ThemeOption(
                    label = "Escuro (tinta)",
                    selected = themeMode == ThemeMode.DARK,
                ) { onThemeMode(ThemeMode.DARK) }
            }
            SettingsPage.SEASON -> {
                SubHeader("Estações") { page = SettingsPage.ROOT }
                Text(
                    text = "Neve, folhas, pétalas ou areia acumulados sobre a " +
                        "barra inferior, conforme a estação. No automático, " +
                        "segue o calendário do hemisfério sul (Brasil): verão " +
                        "de 21/dez, outono de 20/mar, inverno de 21/jun e " +
                        "primavera de 23/set. Dá para forçar qualquer uma " +
                        "fora de época — ou desligar.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                SeasonPreview(season = previewSeason, darkTheme = darkTheme)
                SeasonPreference.entries.forEach { option ->
                    ThemeOption(
                        label = when (option) {
                            SeasonPreference.AUTO ->
                                "Automático" + (effectiveSeason?.let {
                                    " (agora: ${it.label.lowercase()})"
                                } ?: "")
                            else -> option.label
                        },
                        selected = seasonPreference == option,
                    ) {
                        onSeasonPreference(option)
                        previewSeason = when (option) {
                            SeasonPreference.AUTO -> effectiveSeason
                            SeasonPreference.OFF -> null
                            else -> Season.valueOf(option.name)
                        }
                    }
                }
            }
            SettingsPage.ABOUT -> {
                val context = LocalContext.current
                SubHeader("Sobre o app") { page = SettingsPage.ROOT }
                Text(
                    text = "Hailgames ${BuildConfig.VERSION_NAME} — o site Hail Games " +
                        "em app nativo, sem WebView: artigos e catálogo de jogos " +
                        "testados no canal, com cache para ler sem rede.",
                    style = MaterialTheme.typography.bodyMedium,
                )
                SettingsRow(
                    icon = Icons.Filled.Language,
                    title = "Site Hail Games",
                    summary = "hailgames.pages.dev",
                    onClick = { openUrl(context, "https://hailgames.pages.dev") },
                )
                SettingsRow(
                    icon = Icons.Filled.PlayCircle,
                    title = "Canal no YouTube",
                    summary = "@hail-games1",
                    onClick = { openUrl(context, "https://youtube.com/@hail-games1") },
                )
                SettingsRow(
                    icon = Icons.AutoMirrored.Filled.Send,
                    title = "Telegram do canal",
                    summary = "@hailGamesCanal",
                    onClick = { openUrl(context, "https://t.me/hailGamesCanal") },
                )
                Text(
                    text = "Sem anúncios e sem rastreamento. Os downloads saem " +
                        "direto da fonte oficial de cada projeto; o app não " +
                        "hospeda jogos, ROMs nem APKs de terceiros.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}


/**
 * Miniatura viva da barra: tocar numa estacao mostra na hora o monte +
 * particulas sobre uma NavigationBar de verdade (instante fixo das
 * particulas; decorativa, fora da semantica -- as opcoes falam por ela).
 */
@Composable
private fun SeasonPreview(season: Season?, darkTheme: Boolean) {
    Column {
        Text(
            text = "Prévia da barra" +
                (season?.let { " — ${it.label.lowercase()}" } ?: " — sem efeito"),
            style = MaterialTheme.typography.titleSmall,
            modifier = Modifier.padding(bottom = 8.dp),
        )
        Box(
            Modifier
                .fillMaxWidth()
                .heightIn(min = 168.dp)
                .clip(MaterialTheme.shapes.medium)
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .clearAndSetSemantics { },
        ) {
            // Conteudo falso atras: linhas de texto p/ julgar contraste.
            Column(
                Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                repeat(3) { index ->
                    Box(
                        Modifier
                            .fillMaxWidth(if (index == 2) 0.55f else 0.85f)
                            .heightIn(min = 12.dp)
                            .background(
                                MaterialTheme.colorScheme.onSurfaceVariant
                                    .copy(alpha = 0.35f),
                                MaterialTheme.shapes.extraSmall,
                            )
                    )
                }
            }
            if (season != null) {
                SeasonalParticles(
                    season = season,
                    darkTheme = darkTheme,
                    modifier = Modifier.matchParentSize(),
                    staticTimeSeconds = 3.7f,
                    bottomExclusion = 104.dp,
                )
            }
            SeasonalBottomBar(
                season = season,
                darkTheme = darkTheme,
                modifier = Modifier.align(Alignment.BottomCenter),
            ) {
                NavigationBar {
                    Tab.entries.forEachIndexed { index, item ->
                        NavigationBarItem(
                            selected = index == 0,
                            onClick = {},
                            icon = { Icon(item.icon, contentDescription = null) },
                            label = { Text(item.label) },
                        )
                    }
                }
            }
        }
    }
}

private fun seasonSummary(
    preference: SeasonPreference,
    effective: Season?,
): String = when (preference) {
    SeasonPreference.AUTO -> "Automático" +
        (effective?.let { " · agora ${it.label.lowercase()}" } ?: "")
    SeasonPreference.OFF -> "Desativado"
    else -> preference.label
}

private fun themeLabel(mode: ThemeMode): String = when (mode) {
    ThemeMode.SYSTEM -> "seguir o sistema"
    ThemeMode.LIGHT -> "claro"
    ThemeMode.DARK -> "escuro"
}

@Composable
private fun SubHeader(title: String, onBack: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
        }
        SectionHeader(title, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun SettingsRow(
    icon: ImageVector,
    title: String,
    summary: String,
    onClick: () -> Unit,
) {
    Card(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            Modifier
                .heightIn(min = 64.dp)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp),
            )
            Column(
                Modifier
                    .weight(1f)
                    .padding(horizontal = 16.dp),
            ) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(
                    summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Icon(
                imageVector = Icons.Filled.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ThemeOption(label: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = null)
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(start = 12.dp),
        )
    }
}
