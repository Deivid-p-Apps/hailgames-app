package com.deividapps.hailgames.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocalFlorist
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import com.deividapps.hailgames.BuildConfig
import com.deividapps.hailgames.R
import com.deividapps.hailgames.data.Season
import com.deividapps.hailgames.data.SeasonPreference
import com.deividapps.hailgames.data.ThemeMode
import com.deividapps.hailgames.ui.Tab
import com.deividapps.hailgames.ui.components.SectionHeader
import com.deividapps.hailgames.ui.openUrl
import com.deividapps.hailgames.ui.seasonal.SeasonalBottomBar
import com.deividapps.hailgames.ui.seasonal.SeasonalParticles
import com.deividapps.hailgames.ui.theme.DarkScheme
import com.deividapps.hailgames.ui.theme.LightScheme

private enum class SettingsPage { ROOT, APPEARANCE, SEASON, ABOUT }

/**
 * Configuracoes em subcategorias (playbook 02): raiz com cabecalho da
 * marca + grupo unico de linhas (icone em quadrado tonal, titulo,
 * resumo do valor atual, chevron); subpaginas com opcoes em cartoes
 * selecionaveis e previa viva (tema: miniaturas claro/escuro reais;
 * estacoes: barra de verdade com monte + particulas).
 */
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
    startOnAppearancePage: Boolean = false,
) {
    var page by rememberSaveable {
        mutableStateOf(
            when {
                startOnSeasonPage -> SettingsPage.SEASON
                startOnAppearancePage -> SettingsPage.APPEARANCE
                else -> SettingsPage.ROOT
            }
        )
    }
    // Estacao mostrada na previa: segue o toque na opcao na hora, antes
    // mesmo de voltar para a tela principal.
    var previewSeason by remember { mutableStateOf(effectiveSeason) }
    BackHandler(enabled = page != SettingsPage.ROOT) { page = SettingsPage.ROOT }

    AnimatedContent(
        targetState = page,
        transitionSpec = {
            val entering = targetState != SettingsPage.ROOT
            (slideInHorizontally(tween(240)) { width ->
                if (entering) width / 6 else -width / 6
            } + fadeIn(tween(240))) togetherWith
                (slideOutHorizontally(tween(240)) { width ->
                    if (entering) -width / 8 else width / 8
                } + fadeOut(tween(180)))
        },
        label = "configuracoes",
        modifier = modifier.fillMaxSize(),
    ) { current ->
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            when (current) {
                SettingsPage.ROOT -> {
                    SectionHeader(
                        "Configurações",
                        subtitle = "Aparência, estações e sobre o app",
                    )
                    BrandHeader()
                    SettingsGroup {
                        SettingsRow(
                            icon = Icons.Filled.DarkMode,
                            title = "Aparência",
                            summary = "Tema: ${themeLabel(themeMode)}",
                            onClick = { page = SettingsPage.APPEARANCE },
                        )
                        GroupDivider()
                        SettingsRow(
                            icon = Icons.Filled.AcUnit,
                            title = "Estações",
                            summary = seasonSummary(seasonPreference, effectiveSeason),
                            onClick = { page = SettingsPage.SEASON },
                        )
                        GroupDivider()
                        SettingsRow(
                            icon = Icons.Filled.Info,
                            title = "Sobre o app",
                            summary = "Versão ${BuildConfig.VERSION_NAME} · site e canal",
                            onClick = { page = SettingsPage.ABOUT },
                        )
                    }
                    Text(
                        text = "Sem anúncios e sem rastreamento. Os downloads " +
                            "saem direto da fonte oficial de cada projeto.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 4.dp),
                    )
                }
                SettingsPage.APPEARANCE -> {
                    SubHeader("Aparência") { page = SettingsPage.ROOT }
                    Text(
                        text = "O padrão segue o sistema. O tema claro é o " +
                            "papel/vermelho do site; o escuro mantém a mesma " +
                            "identidade em tinta. A troca vale na hora.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    ThemePreviewRow()
                    OptionCard(
                        icon = Icons.Filled.PhoneAndroid,
                        label = "Seguir o sistema",
                        summary = "Claro ou escuro conforme o aparelho",
                        selected = themeMode == ThemeMode.SYSTEM,
                    ) { onThemeMode(ThemeMode.SYSTEM) }
                    OptionCard(
                        icon = Icons.Filled.LightMode,
                        label = "Claro (papel)",
                        summary = "Papel, vermelho e amarelo do site",
                        selected = themeMode == ThemeMode.LIGHT,
                    ) { onThemeMode(ThemeMode.LIGHT) }
                    OptionCard(
                        icon = Icons.Filled.DarkMode,
                        label = "Escuro (tinta)",
                        summary = "Mesma identidade, fundo tinta",
                        selected = themeMode == ThemeMode.DARK,
                    ) { onThemeMode(ThemeMode.DARK) }
                }
                SettingsPage.SEASON -> {
                    SubHeader("Estações") { page = SettingsPage.ROOT }
                    Text(
                        text = "Neve, folhas, pétalas ou areia acumulados " +
                            "sobre a barra inferior, conforme a estação. No " +
                            "automático, segue o calendário do hemisfério " +
                            "sul (Brasil): verão de 21/dez, outono de " +
                            "20/mar, inverno de 21/jun e primavera de " +
                            "23/set. Dá para forçar qualquer uma fora de " +
                            "época — ou desligar.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    SeasonPreview(season = previewSeason, darkTheme = darkTheme)
                    SeasonPreference.entries.forEach { option ->
                        OptionCard(
                            icon = seasonIcon(option),
                            label = when (option) {
                                SeasonPreference.AUTO ->
                                    "Automático" + (effectiveSeason?.let {
                                        " (agora: ${it.label.lowercase()})"
                                    } ?: "")
                                else -> option.label
                            },
                            summary = seasonOptionSummary(option),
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
                    BrandHeader()
                    Text(
                        text = "O site Hail Games em app nativo, sem WebView: " +
                            "artigos e catálogo de jogos testados no canal, " +
                            "com cache para ler sem rede.",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    SettingsGroup {
                        SettingsRow(
                            icon = Icons.Filled.Language,
                            title = "Site Hail Games",
                            summary = "hailgames.pages.dev",
                            onClick = { openUrl(context, "https://hailgames.pages.dev") },
                        )
                        GroupDivider()
                        SettingsRow(
                            icon = Icons.Filled.PlayCircle,
                            title = "Canal no YouTube",
                            summary = "@hail-games1",
                            onClick = { openUrl(context, "https://youtube.com/@hail-games1") },
                        )
                        GroupDivider()
                        SettingsRow(
                            icon = Icons.AutoMirrored.Filled.Send,
                            title = "Telegram do canal",
                            summary = "@hailGamesCanal",
                            onClick = { openUrl(context, "https://t.me/hailGamesCanal") },
                        )
                    }
                    Text(
                        text = "O app não hospeda jogos, ROMs nem APKs de " +
                            "terceiros: cada download sai da fonte oficial " +
                            "do projeto.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

/** Cabecalho da marca: avatar HG real (PNG, nunca o icone adaptativo). */
@Composable
private fun BrandHeader() {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(
                painter = painterResource(R.drawable.hg_avatar),
                contentDescription = null,
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.outlineVariant,
                        CircleShape,
                    ),
            )
            Column(Modifier.padding(start = 14.dp)) {
                Text(
                    text = "Hailgames",
                    style = MaterialTheme.typography.titleLarge,
                )
                Text(
                    text = "Versão ${BuildConfig.VERSION_NAME} · " +
                        "jogos de PC e console no Android",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun SettingsGroup(content: @Composable () -> Unit) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column { content() }
    }
}

@Composable
private fun GroupDivider() {
    HorizontalDivider(
        color = MaterialTheme.colorScheme.outlineVariant,
        modifier = Modifier.padding(start = 72.dp),
    )
}

@Composable
private fun SettingsRow(
    icon: ImageVector,
    title: String,
    summary: String,
    onClick: () -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 68.dp)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(42.dp)
                .background(
                    MaterialTheme.colorScheme.primaryContainer,
                    MaterialTheme.shapes.small,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(22.dp),
            )
        }
        Column(
            Modifier
                .weight(1f)
                .padding(horizontal = 14.dp),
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

/** Opcao selecionavel em cartao: borda vermelha + check quando ativa. */
@Composable
private fun OptionCard(
    icon: ImageVector,
    label: String,
    summary: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = if (selected) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
            } else {
                MaterialTheme.colorScheme.surface
            },
        ),
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.outlineVariant
            },
        ),
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick),
    ) {
        Row(
            Modifier
                .heightIn(min = 64.dp)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier
                    .size(42.dp)
                    .background(
                        if (selected) {
                            MaterialTheme.colorScheme.tertiaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        },
                        MaterialTheme.shapes.small,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) {
                        MaterialTheme.colorScheme.onTertiaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    modifier = Modifier.size(22.dp),
                )
            }
            Column(
                Modifier
                    .weight(1f)
                    .padding(horizontal = 14.dp),
            ) {
                Text(label, style = MaterialTheme.typography.titleMedium)
                Text(
                    summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (selected) {
                Icon(
                    Icons.Filled.CheckCircle,
                    contentDescription = "Selecionado",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp),
                )
            } else {
                RadioButton(selected = false, onClick = null)
            }
        }
    }
}

/** Miniaturas vivas dos dois esquemas (cores reais do tema). */
@Composable
private fun ThemePreviewRow() {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        ThemeMiniature(
            scheme = LightScheme,
            label = "Claro",
            modifier = Modifier.weight(1f),
        )
        ThemeMiniature(
            scheme = DarkScheme,
            label = "Escuro",
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun ThemeMiniature(scheme: ColorScheme, label: String, modifier: Modifier) {
    Column(modifier) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(118.dp)
                .clip(MaterialTheme.shapes.large)
                .background(scheme.background)
                .border(
                    1.dp,
                    MaterialTheme.colorScheme.outlineVariant,
                    MaterialTheme.shapes.large,
                )
                .clearAndSetSemantics { },
        ) {
            Column(Modifier.padding(12.dp)) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .background(scheme.surfaceVariant, MaterialTheme.shapes.small)
                )
                Box(
                    Modifier
                        .padding(top = 10.dp)
                        .fillMaxWidth(0.8f)
                        .height(10.dp)
                        .background(scheme.onBackground, CircleShape)
                )
                Box(
                    Modifier
                        .padding(top = 6.dp)
                        .fillMaxWidth(0.55f)
                        .height(10.dp)
                        .background(scheme.onSurfaceVariant, CircleShape)
                )
                Row(
                    Modifier.padding(top = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Box(
                        Modifier
                            .size(width = 44.dp, height = 16.dp)
                            .background(scheme.tertiary, CircleShape)
                    )
                    Box(
                        Modifier
                            .size(width = 44.dp, height = 16.dp)
                            .background(scheme.primary, CircleShape)
                    )
                }
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 6.dp, start = 4.dp),
        )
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
                .clip(MaterialTheme.shapes.large)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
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
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    tonalElevation = 0.dp,
                ) {
                    Tab.entries.forEachIndexed { index, item ->
                        NavigationBarItem(
                            selected = index == 0,
                            onClick = {},
                            icon = { Icon(item.icon, contentDescription = null) },
                            label = { Text(item.label) },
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
    }
}

private fun seasonIcon(option: SeasonPreference): ImageVector = when (option) {
    SeasonPreference.AUTO -> Icons.Filled.AutoAwesome
    SeasonPreference.SUMMER -> Icons.Filled.WbSunny
    SeasonPreference.AUTUMN -> Icons.Filled.Park
    SeasonPreference.WINTER -> Icons.Filled.AcUnit
    SeasonPreference.SPRING -> Icons.Filled.LocalFlorist
    SeasonPreference.OFF -> Icons.Filled.Block
}

private fun seasonOptionSummary(option: SeasonPreference): String = when (option) {
    SeasonPreference.AUTO -> "Segue o calendário do Brasil"
    SeasonPreference.SUMMER -> "Areia acumulada e sol"
    SeasonPreference.AUTUMN -> "Folhas acumuladas e caindo"
    SeasonPreference.WINTER -> "Neve acumulada e flocos"
    SeasonPreference.SPRING -> "Pétalas acumuladas e caindo"
    SeasonPreference.OFF -> "Barra limpa, sem efeito"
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
