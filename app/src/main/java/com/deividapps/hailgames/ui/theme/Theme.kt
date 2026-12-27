package com.deividapps.hailgames.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.deividapps.hailgames.data.ThemeMode

/**
 * Identidade: base clara "papel" do site aprovado (paper.css:
 * papel #F7F7F5, tinta #171310, vermelho #D93A22, amarelo #F5C518) --
 * o dono rejeitou redesign escuro/neon forcado no site, entao o app
 * nao forca isso: escuro e opcao (sistema/claro/escuro), nao padrao
 * imposto. A marca do canal (amarelo neon + preto do avatar HG) entra
 * como acento com intencao: avatar, selo DESTAQUE, botao Baixar e o
 * indicador da barra inferior -- nunca como fundo forcado.
 *
 * Contraste calculado (WCAG): vermelho do site sobre papel = 4,28:1
 * (reprova AA p/ texto), por isso primary claro e #B3271A (6,08:1;
 * branco sobre ele 6,52:1). Tinta sobre papel 17,2:1, muted 6,7:1,
 * tinta sobre amarelo 11,3:1. No escuro: papel sobre tinta 17,2:1,
 * muted #B7B0A2 sobre tinta 8,6:1, amarelo sobre tinta 11,3:1.
 * Todos os papeis M3 definidos nos dois esquemas (playbook 02): nada
 * de roxo baseline vazando em chip/sheet/badge.
 */
private val Paper = Color(0xFFF7F7F5)
private val Ink = Color(0xFF171310)
private val SiteRed = Color(0xFFD93A22)
private val SiteYellow = Color(0xFFF5C518)
private val SiteGreen = Color(0xFF17685A)

// internal (nao private) p/ a previa de Aparencia desenhar os dois
// esquemas lado a lado sem duplicar valores de cor na tela.
internal val LightScheme = lightColorScheme(
    primary = Color(0xFFB3271A),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFF7DCD6),
    onPrimaryContainer = Color(0xFF5F130B),
    secondary = Ink,
    onSecondary = Paper,
    secondaryContainer = Color(0xFFE9E3D6),
    onSecondaryContainer = Ink,
    tertiary = SiteYellow,
    onTertiary = Ink,
    tertiaryContainer = Color(0xFFFBE9A8),
    onTertiaryContainer = Ink,
    background = Color(0xFFF6F4EF),
    onBackground = Ink,
    surface = Color.White,
    onSurface = Ink,
    surfaceVariant = Color(0xFFECE8DD),
    onSurfaceVariant = Color(0xFF5C574E),
    surfaceTint = SiteRed,
    error = Color(0xFFBA1A1A),
    onError = Color.White,
    errorContainer = Color(0xFFFFDAD4),
    onErrorContainer = Color(0xFF410002),
    outline = Color(0xFF8A8378),
    outlineVariant = Color(0xFFDDD7CA),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFFCFBF7),
    surfaceContainer = Color(0xFFF3F0E8),
    surfaceContainerHigh = Color(0xFFECE8DD),
    surfaceContainerHighest = Color(0xFFE4DFD2),
    inverseSurface = Ink,
    inverseOnSurface = Paper,
    inversePrimary = Color(0xFFFF8A70),
    scrim = Color.Black,
    surfaceDim = Color(0xFFE4E0D4),
    surfaceBright = Color.White,
)

internal val DarkScheme = darkColorScheme(
    primary = Color(0xFFFF8A70),
    onPrimary = Color(0xFF3D0E05),
    primaryContainer = Color(0xFF6E1D12),
    onPrimaryContainer = Color(0xFFF7DCD6),
    secondary = Color(0xFFD8D2C6),
    onSecondary = Ink,
    secondaryContainer = Color(0xFF3A332C),
    onSecondaryContainer = Paper,
    tertiary = SiteYellow,
    onTertiary = Ink,
    tertiaryContainer = Color(0xFF574A08),
    onTertiaryContainer = Color(0xFFFBE9A8),
    background = Color(0xFF161210),
    onBackground = Paper,
    surface = Color(0xFF211B16),
    onSurface = Paper,
    surfaceVariant = Color(0xFF2E2721),
    onSurfaceVariant = Color(0xFFB7B0A2),
    surfaceTint = SiteRed,
    error = Color(0xFFFF8A80),
    onError = Color(0xFF3A0A06),
    errorContainer = Color(0xFF5F1F1F),
    onErrorContainer = Color(0xFFFFDAD4),
    outline = Color(0xFF6E665C),
    outlineVariant = Color(0xFF3A332C),
    surfaceContainerLowest = Color(0xFF100D0B),
    surfaceContainerLow = Color(0xFF1C1713),
    surfaceContainer = Color(0xFF211B16),
    surfaceContainerHigh = Color(0xFF2A231D),
    surfaceContainerHighest = Color(0xFF332B24),
    inverseSurface = Paper,
    inverseOnSurface = Ink,
    inversePrimary = Color(0xFFB3271A),
    scrim = Color.Black,
    surfaceDim = Color(0xFF161210),
    surfaceBright = Color(0xFF3A332C),
)

/** Verde do site (WhatsApp/sucesso) exposto p/ uso pontual com texto. */
val HailGreen: Color = SiteGreen

// Escala unica do playbook 02, com presenca: titulos SemiBold/Bold com
// tracking levemente fechado, eyebrow (labelSmall) com tracking aberto
// p/ metadado em caixa alta, corpo do artigo com respiro (26dp).
// TextStyle nao tem construtor posicional: campos entram nomeados.
private val HailTypography = Typography(
    headlineLarge = TextStyle(
        fontSize = 32.sp, lineHeight = 38.sp,
        fontWeight = FontWeight.Bold, letterSpacing = (-0.5).sp,
    ),
    headlineMedium = TextStyle(
        fontSize = 28.sp, lineHeight = 34.sp,
        fontWeight = FontWeight.Bold, letterSpacing = (-0.4).sp,
    ),
    headlineSmall = TextStyle(
        fontSize = 24.sp, lineHeight = 30.sp,
        fontWeight = FontWeight.SemiBold, letterSpacing = (-0.3).sp,
    ),
    titleLarge = TextStyle(
        fontSize = 22.sp, lineHeight = 28.sp,
        fontWeight = FontWeight.SemiBold, letterSpacing = (-0.2).sp,
    ),
    titleMedium = TextStyle(
        fontSize = 17.sp, lineHeight = 23.sp, fontWeight = FontWeight.SemiBold,
    ),
    titleSmall = TextStyle(
        fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold,
    ),
    bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 26.sp),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 21.sp),
    bodySmall = TextStyle(fontSize = 12.sp, lineHeight = 16.sp),
    labelLarge = TextStyle(
        fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold,
    ),
    labelMedium = TextStyle(
        fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Medium,
    ),
    labelSmall = TextStyle(
        fontSize = 11.sp, lineHeight = 16.sp,
        fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp,
    ),
)

// Raios do playbook 02 (8/12/16/20/28): cartao 16, capa/sheet 20,
// pill de busca 28. A rodada "ficha de banca" quase quadrada (4/8/12)
// foi reprovada pelo dono no aparelho ("ainda esta feio").
private val HailShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun HailgamesTheme(
    mode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit,
) {
    val dark = when (mode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    MaterialTheme(
        colorScheme = if (dark) DarkScheme else LightScheme,
        typography = HailTypography,
        shapes = HailShapes,
        content = content,
    )
}
