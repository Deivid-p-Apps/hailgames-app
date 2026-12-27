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
 * como acento: icone, avatar no topo e botao Baixar (amarelo/preto).
 *
 * Contraste calculado (WCAG): vermelho do site sobre papel = 4,28:1
 * (reprova AA p/ texto), por isso primary claro e #B3271A (6,08:1;
 * branco sobre ele 6,52:1). Tinta sobre papel 17,2:1, muted 6,7:1,
 * tinta sobre amarelo 11,3:1. No escuro: papel sobre tinta 17,2:1,
 * muted #B7B0A2 sobre tinta 8,6:1, amarelo sobre tinta 11,3:1.
 */
private val Paper = Color(0xFFF7F7F5)
private val Ink = Color(0xFF171310)
private val SiteRed = Color(0xFFD93A22)
private val SiteYellow = Color(0xFFF5C518)
private val SiteGreen = Color(0xFF17685A)

private val LightScheme = lightColorScheme(
    primary = Color(0xFFB3271A),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFF7DCD6),
    onPrimaryContainer = Color(0xFF5F130B),
    secondary = Ink,
    onSecondary = Paper,
    secondaryContainer = Color(0xFFE7E2D8),
    onSecondaryContainer = Ink,
    tertiary = SiteYellow,
    onTertiary = Ink,
    tertiaryContainer = Color(0xFFFBE9A8),
    onTertiaryContainer = Ink,
    background = Paper,
    onBackground = Ink,
    surface = Color.White,
    onSurface = Ink,
    surfaceVariant = Color(0xFFECECE6),
    onSurfaceVariant = Color(0xFF5C574E),
    surfaceTint = SiteRed,
    error = Color(0xFFBA1A1A),
    onError = Color.White,
    errorContainer = Color(0xFFFFDAD4),
    onErrorContainer = Color(0xFF410002),
    outline = Color(0xFF8A8378),
    outlineVariant = Color(0xFFD8D2C6),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFFCFCFA),
    surfaceContainer = Paper,
    surfaceContainerHigh = Color(0xFFEFEEE8),
    surfaceContainerHighest = Color(0xFFE7E5DC),
    inverseSurface = Ink,
    inverseOnSurface = Paper,
    inversePrimary = Color(0xFFFF8A70),
    scrim = Color.Black,
    surfaceDim = Color(0xFFE4E2D9),
    surfaceBright = Color.White,
)

private val DarkScheme = darkColorScheme(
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
    background = Ink,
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
    surfaceDim = Ink,
    surfaceBright = Color(0xFF3A332C),
)

/** Verde do site (WhatsApp/sucesso) exposto p/ uso pontual com texto. */
val HailGreen: Color = SiteGreen

// TextStyle nao tem construtor posicional (fontSize, lineHeight, peso):
// o primario recebe spanStyle/paragraphStyle/platformStyle e os campos
// de texto entram nomeados (fontSize/lineHeight/fontWeight).
private val HailTypography = Typography(
    headlineMedium = TextStyle(
        fontSize = 28.sp, lineHeight = 36.sp, fontWeight = FontWeight.SemiBold,
    ),
    headlineSmall = TextStyle(
        fontSize = 24.sp, lineHeight = 32.sp, fontWeight = FontWeight.SemiBold,
    ),
    titleLarge = TextStyle(
        fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.SemiBold,
    ),
    titleMedium = TextStyle(
        fontSize = 16.sp, lineHeight = 24.sp, fontWeight = FontWeight.SemiBold,
    ),
    titleSmall = TextStyle(
        fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold,
    ),
    bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 20.sp),
    bodySmall = TextStyle(fontSize = 12.sp, lineHeight = 16.sp),
    labelLarge = TextStyle(
        fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium,
    ),
    labelMedium = TextStyle(
        fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Medium,
    ),
    labelSmall = TextStyle(
        fontSize = 11.sp, lineHeight = 16.sp, fontWeight = FontWeight.Medium,
    ),
)

// Raios contidos: o site e "ficha de banca" (quase quadrado); o app
// usa M3 sem virar bolha -- 4/8/12/16/20.
private val HailShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(20.dp),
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
