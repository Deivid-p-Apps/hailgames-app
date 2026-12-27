package com.deividapps.hailgames.ui.seasonal

import android.provider.Settings
import androidx.compose.animation.core.withInfiniteAnimationFrameMillis
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.deividapps.hailgames.data.Season
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Camada sazonal decorativa (pedido do dono, inspirado no app do Claude):
 * material ACUMULADO com relevo organico sobre o topo da NavigationBar +
 * particulas caindo/flutuando pela tela.
 *
 * - Inverno: neve branca acumulada + flocos caindo.
 * - Outono: folhas laranja/marrom acumuladas + folhas caindo com balanco.
 * - Primavera: petalas rosa/branco acumuladas + petalas flutuando.
 * - Verao: areia dourada acumulada + brilhos de sol subindo (metafora:
 *   praia; areia e o que acumula no verao brasileiro).
 *
 * Performance: Canvas unico por camada; o relogio e lido so na fase de
 * desenho (invalida draw, nao recompoe a tela), 26 particulas, pausa
 * fora do RESUMED e congela com reducao de movimento do sistema.
 * Toque atravessa: nenhum pointerInput/semantica -- decoracao pura.
 */

private data class Palette(
    val moundTop: Color,
    val moundBottom: Color,
    val elements: List<Color>,
    val particle: List<Color>,
    val shadowDot: Color,
)

private fun palette(season: Season, dark: Boolean): Palette = when (season) {
    Season.WINTER -> Palette(
        moundTop = if (dark) Color(0xFFF4F8FC) else Color.White,
        moundBottom = if (dark) Color(0xFFC7D6E8) else Color(0xFFDCE9F5),
        elements = listOf(Color.White, Color(0xFFEAF2FA), Color(0xFFD6E6F5)),
        particle = listOf(Color.White, Color(0xFFEAF2FA)),
        shadowDot = Color(0xFFB9CFE8),
    )
    Season.AUTUMN -> Palette(
        moundTop = Color(0xFF9A5A24),
        moundBottom = Color(0xFF5E3013),
        elements = listOf(
            Color(0xFFD97B29), Color(0xFFB5501B), Color(0xFFE09A3E),
            Color(0xFF8A3B12), Color(0xFFC96A2B), Color(0xFFA63D14),
        ),
        particle = listOf(
            Color(0xFFD97B29), Color(0xFFB5501B),
            Color(0xFFE09A3E), Color(0xFFC96A2B),
        ),
        shadowDot = Color(0xFF4A260E),
    )
    Season.SPRING -> Palette(
        moundTop = if (dark) Color(0xFFF3C3D4) else Color(0xFFFBDCE8),
        moundBottom = if (dark) Color(0xFFD98CA9) else Color(0xFFF2B3CB),
        elements = listOf(
            Color(0xFFF7A8C4), Color(0xFFFBD3E0), Color.White,
            Color(0xFFF28BB4), Color(0xFFF9C6D8),
        ),
        particle = listOf(Color(0xFFF7A8C4), Color(0xFFFBD3E0), Color.White),
        shadowDot = Color(0xFFE58FB2),
    )
    Season.SUMMER -> Palette(
        moundTop = Color(0xFFF6CE6B),
        moundBottom = Color(0xFFDE9A2E),
        elements = listOf(
            Color(0xFFF2C14E), Color(0xFFE8A93D), Color.White, Color(0xFFF9DE9A),
        ),
        particle = listOf(Color(0xFFF5C518), Color(0xFFFFE08A), Color.White),
        shadowDot = Color(0xFFC07F1F),
    )
}

/** Perfil do relevo: soma de morros gaussianos (deterministico por estacao). */
private class MoundProfile(season: Season) {
    private val hills: List<Triple<Float, Float, Float>> // centro, largura, altura (fracoes)
    init {
        val random = Random(season.ordinal * 7919 + 13)
        hills = List(7) {
            Triple(
                random.nextFloat(),
                0.10f + random.nextFloat() * 0.16f,
                0.35f + random.nextFloat() * 0.65f,
            )
        }
    }

    /** Altura do acumulo (0..1) na posicao xFrac; bordas sempre baixas. */
    fun heightAt(xFrac: Float): Float {
        var h = 0.16f
        for ((center, width, height) in hills) {
            val d = (xFrac - center) / width
            h += height * 0.55f * exp(-d * d).toFloat()
        }
        val edge = sin(PI * xFrac.coerceIn(0f, 1f)).toFloat()
        return (h * (0.35f + 0.65f * edge)).coerceAtMost(1f)
    }
}

/**
 * Barra inferior com o acumulo sobre o topo. [content] e a NavigationBar.
 * Sem estacao (desativado), desenha so a barra, sem custo extra.
 */
@Composable
fun SeasonalBottomBar(
    season: Season?,
    darkTheme: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    if (season == null) {
        Box(modifier) { content() }
        return
    }
    Box(modifier) {
        Box(Modifier.padding(top = 15.dp)) { content() }
        AccumulatedLayer(
            season = season,
            darkTheme = darkTheme,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .height(30.dp),
        )
    }
}

@Composable
fun AccumulatedLayer(
    season: Season,
    darkTheme: Boolean,
    modifier: Modifier = Modifier,
) {
    val profile = remember(season) { MoundProfile(season) }
    val colors = remember(season, darkTheme) { palette(season, darkTheme) }
    Canvas(modifier.clearAndSetSemantics { }) {
        drawAccumulation(season, profile, colors)
    }
}

private fun DrawScope.drawAccumulation(
    season: Season,
    profile: MoundProfile,
    colors: Palette,
) {
    val w = size.width
    val h = size.height
    val horizon = h * 0.92f // base do relevo (sobrepoe o topo da barra)
    val maxRise = h * 0.88f

    fun yAt(xFrac: Float): Float = horizon - profile.heightAt(xFrac) * maxRise

    // Corpo do acumulo: caminho suave amostrado do perfil.
    val path = Path().apply {
        moveTo(0f, h)
        val steps = 72
        for (i in 0..steps) {
            val xFrac = i / steps.toFloat()
            lineTo(xFrac * w, yAt(xFrac))
        }
        lineTo(w, h)
        close()
    }
    drawPath(
        path = path,
        brush = Brush.verticalGradient(
            colors = listOf(colors.moundTop, colors.moundBottom),
            startY = 0f,
            endY = h,
        ),
    )

    // Textura sobre o relevo: elementos pousados seguindo o perfil.
    val random = Random(season.ordinal * 104729 + 7)
    val count = when (season) {
        Season.WINTER -> 46
        Season.AUTUMN -> 84
        Season.SPRING -> 76
        Season.SUMMER -> 90
    }
    repeat(count) {
        val xFrac = random.nextFloat()
        val x = xFrac * w
        val depth = random.nextFloat()
        val y = yAt(xFrac) + depth * (h - yAt(xFrac)) * 0.75f
        val scale = 0.55f + depth * 0.8f
        val color = colors.elements[random.nextInt(colors.elements.size)]
        val rotation = random.nextFloat() * 360f
        when (season) {
            Season.WINTER -> {
                // bolinha de neve + brilho; sombra azulada ocasional
                val r = (2.2f + random.nextFloat() * 3.4f) * scale * density
                drawCircle(
                    color = if (random.nextFloat() < 0.22f) colors.shadowDot else color,
                    radius = r,
                    center = Offset(x, y),
                    alpha = 0.55f + depth * 0.45f,
                )
            }
            Season.AUTUMN -> drawLeaf(
                center = Offset(x, y),
                sizePx = (7f + random.nextFloat() * 7f) * scale * density,
                rotationDeg = rotation,
                color = color,
                alpha = 0.75f + depth * 0.25f,
            )
            Season.SPRING -> drawPetal(
                center = Offset(x, y),
                sizePx = (6f + random.nextFloat() * 6f) * scale * density,
                rotationDeg = rotation,
                color = color,
                alpha = 0.8f + depth * 0.2f,
            )
            Season.SUMMER -> {
                if (random.nextFloat() < 0.16f) {
                    drawSparkle(
                        center = Offset(x, y),
                        sizePx = (4f + random.nextFloat() * 4f) * scale * density,
                        color = Color.White,
                        alpha = 0.9f,
                    )
                } else {
                    drawCircle(
                        color = if (random.nextFloat() < 0.3f) colors.shadowDot else color,
                        radius = (1.1f + random.nextFloat() * 1.8f) * scale * density,
                        center = Offset(x, y),
                        alpha = 0.6f + depth * 0.4f,
                    )
                }
            }
        }
    }

    // Fio de luz no topo do relevo (separa do fundo sem virar faixa reta).
    val rim = Path().apply {
        val steps = 72
        for (i in 0..steps) {
            val xFrac = i / steps.toFloat()
            val x = xFrac * w
            val y = yAt(xFrac)
            if (i == 0) moveTo(x, y) else lineTo(x, y)
        }
    }
    drawPath(
        path = rim,
        color = colors.elements.first(),
        style = Stroke(width = 1.6f * density),
        alpha = 0.85f,
    )
}

private data class Particle(
    val xFrac: Float,
    val phase: Float,
    val speed: Float, // fracao da altura por segundo
    val sizeDp: Float,
    val swayAmp: Float,
    val swayFreq: Float,
    val rotSpeed: Float,
    val colorIndex: Int,
    val alpha: Float,
)

private fun particlesFor(season: Season): List<Particle> {
    val random = Random(season.ordinal * 31337 + 3)
    val baseSpeed = when (season) {
        Season.WINTER -> 0.045f
        Season.AUTUMN -> 0.055f
        Season.SPRING -> 0.040f
        Season.SUMMER -> 0.035f
    }
    return List(26) {
        Particle(
            xFrac = random.nextFloat(),
            phase = random.nextFloat(),
            speed = baseSpeed * (0.6f + random.nextFloat() * 0.9f),
            sizeDp = when (season) {
                Season.WINTER -> 2.5f + random.nextFloat() * 4.5f
                Season.AUTUMN -> 8f + random.nextFloat() * 8f
                Season.SPRING -> 7f + random.nextFloat() * 7f
                Season.SUMMER -> 4f + random.nextFloat() * 6f
            },
            swayAmp = 0.008f + random.nextFloat() * 0.02f,
            swayFreq = 0.5f + random.nextFloat() * 1.1f,
            rotSpeed = (random.nextFloat() - 0.5f) * 140f,
            colorIndex = random.nextInt(4),
            alpha = 0.45f + random.nextFloat() * 0.5f,
        )
    }
}

/**
 * Particulas pela tela inteira. [staticTimeSeconds] fixa um instante
 * (screenshot tests deterministicos); null = animado de verdade.
 */
@Composable
fun SeasonalParticles(
    season: Season,
    darkTheme: Boolean,
    modifier: Modifier = Modifier,
    staticTimeSeconds: Float? = null,
) {
    val particles = remember(season) { particlesFor(season) }
    val colors = remember(season, darkTheme) { palette(season, darkTheme) }
    val context = LocalContext.current
    val reducedMotion = remember(context) {
        runCatching {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f,
            ) == 0f
        }.getOrDefault(false)
    }

    val timeState = remember { mutableFloatStateOf(staticTimeSeconds ?: 0f) }
    val lifecycleState by LocalLifecycleOwner.current.lifecycle.currentStateFlow
        .collectAsStateWithLifecycle()

    if (staticTimeSeconds == null && !reducedMotion) {
        LaunchedEffect(season, lifecycleState) {
            if (lifecycleState.isAtLeast(Lifecycle.State.RESUMED)) {
                var startFrame = -1L
                var startTime = timeState.floatValue
                while (true) {
                    withInfiniteAnimationFrameMillis { frame ->
                        if (startFrame < 0) {
                            startFrame = frame
                            startTime = timeState.floatValue
                        }
                        timeState.floatValue =
                            startTime + (frame - startFrame) / 1000f
                    }
                }
            }
        }
    }

    Canvas(modifier.fillMaxSize().clearAndSetSemantics { }) {
        // Leitura do relogio so aqui: invalida desenho, nao composicao.
        val t = timeState.floatValue
        drawParticles(season, particles, colors, t, darkTheme)
    }
}

private fun DrawScope.drawParticles(
    season: Season,
    particles: List<Particle>,
    colors: Palette,
    t: Float,
    darkTheme: Boolean,
) {
    val w = size.width
    val h = size.height
    val travel = 1.16f
    for (p in particles) {
        val progress = (p.phase + t * p.speed) % travel
        val yFrac = if (season == Season.SUMMER) {
            1.08f - progress // brilhos de sol sobem
        } else {
            progress - 0.08f // neve/folha/petala caem
        }
        val sway = sin((t * p.swayFreq + p.phase * 6.283f).toDouble()).toFloat()
        val x = (p.xFrac + sway * p.swayAmp) * w
        val y = yFrac * h
        val sizePx = p.sizeDp * density
        val color = colors.particle[p.colorIndex % colors.particle.size]
        val rotation = p.phase * 360f + t * p.rotSpeed
        val alpha = p.alpha * if (darkTheme) 0.9f else 1f
        when (season) {
            Season.WINTER -> {
                drawCircle(color, radius = sizePx / 2f, center = Offset(x, y), alpha = alpha)
                if (sizePx > 5.5f * density) {
                    // floco maior ganha bracos
                    for (arm in 0 until 3) {
                        val angle = (rotation + arm * 60f) * PI / 180.0
                        val dx = cos(angle).toFloat() * sizePx * 0.85f
                        val dy = sin(angle).toFloat() * sizePx * 0.85f
                        drawLine(
                            color = color,
                            start = Offset(x - dx, y - dy),
                            end = Offset(x + dx, y + dy),
                            strokeWidth = 1.1f * density,
                            alpha = alpha,
                        )
                    }
                }
            }
            Season.AUTUMN -> drawLeaf(Offset(x, y), sizePx, rotation, color, alpha)
            Season.SPRING -> drawPetal(Offset(x, y), sizePx, rotation, color, alpha)
            Season.SUMMER -> {
                val pulse = 0.65f + 0.35f *
                    sin((t * 2.2f + p.phase * 6.283f).toDouble()).toFloat()
                drawSparkle(Offset(x, y), sizePx, color, alpha * pulse)
                drawCircle(
                    color = color,
                    radius = sizePx * 0.14f,
                    center = Offset(x, y),
                    alpha = alpha,
                )
            }
        }
    }
}

/** Folha: elipse apontada com nervura, rotacionada. */
private fun DrawScope.drawLeaf(
    center: Offset,
    sizePx: Float,
    rotationDeg: Float,
    color: Color,
    alpha: Float,
) {
    translate(center.x, center.y) {
        rotate(rotationDeg) {
            val leaf = Path().apply {
                moveTo(0f, -sizePx / 2f)
                quadraticBezierTo(sizePx * 0.42f, -sizePx * 0.1f, 0f, sizePx / 2f)
                quadraticBezierTo(-sizePx * 0.42f, -sizePx * 0.1f, 0f, -sizePx / 2f)
                close()
            }
            drawPath(leaf, color, alpha = alpha)
            drawLine(
                color = color.copy(alpha = 1f),
                start = Offset(0f, -sizePx / 2f),
                end = Offset(0f, sizePx * 0.62f),
                strokeWidth = sizePx * 0.07f,
                alpha = alpha * 0.55f,
            )
        }
    }
}

/** Petala: gota suave rotacionada. */
private fun DrawScope.drawPetal(
    center: Offset,
    sizePx: Float,
    rotationDeg: Float,
    color: Color,
    alpha: Float,
) {
    translate(center.x, center.y) {
        rotate(rotationDeg) {
            val petal = Path().apply {
                moveTo(0f, -sizePx / 2f)
                cubicTo(
                    sizePx * 0.5f, -sizePx * 0.25f,
                    sizePx * 0.38f, sizePx * 0.35f,
                    0f, sizePx / 2f,
                )
                cubicTo(
                    -sizePx * 0.38f, sizePx * 0.35f,
                    -sizePx * 0.5f, -sizePx * 0.25f,
                    0f, -sizePx / 2f,
                )
                close()
            }
            drawPath(petal, color, alpha = alpha)
            drawOval(
                color = Color.White,
                topLeft = Offset(-sizePx * 0.16f, -sizePx * 0.34f),
                size = Size(sizePx * 0.3f, sizePx * 0.42f),
                alpha = alpha * 0.35f,
            )
        }
    }
}

/** Brilho de sol: estrela de 4 pontas. */
private fun DrawScope.drawSparkle(
    center: Offset,
    sizePx: Float,
    color: Color,
    alpha: Float,
) {
    val s = sizePx / 2f
    val waist = s * 0.22f
    val star = Path().apply {
        moveTo(center.x, center.y - s)
        quadraticBezierTo(center.x + waist, center.y - waist, center.x + s, center.y)
        quadraticBezierTo(center.x + waist, center.y + waist, center.x, center.y + s)
        quadraticBezierTo(center.x - waist, center.y + waist, center.x - s, center.y)
        quadraticBezierTo(center.x - waist, center.y - waist, center.x, center.y - s)
        close()
    }
    drawPath(star, color, alpha = alpha)
}
