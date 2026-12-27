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
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.deividapps.hailgames.data.Season
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin
import kotlin.random.Random

/**
 * Camada sazonal decorativa (pedido do dono, inspirado no app do Claude):
 * material POUSADO sobre a NavigationBar -- monte BAIXO e discreto
 * (referencia: acúmulo pousado no topo da barra, sem invadir conteudo,
 * sem cobrir icone nem a pilula do item selecionado) cuja base escorre
 * em lobos rasos pela superficie da barra + particulas que so tem
 * presenca perto da barra e desvanecem sobre o texto.
 *
 * Silhueta propria por estacao, nao so paleta:
 * - Inverno: dunas de neve lisas, aglomerados fofos com sombra azulada
 *   e brilhos; flocos com nucleo branco e halo azul (contraste no papel).
 * - Outono: pilha de folhas com crista dentada, folhas grandes com
 *   nervura empilhadas na face frontal; folhas caindo com giro e flip.
 * - Primavera: montes de petalas translucidas agrupadas em leque;
 *   petalas rosa-forte no tema claro (nada de rosa-palido invisivel).
 * - Verao: dunas de areia com cristas onduladas, grao, conchas e
 *   brilhos de sol subindo (areia e o que acumula no verao brasileiro).
 *
 * Performance: Canvas unico por camada, relogio lido so na fase de
 * desenho, teto de ~30fps, paths unitarios compartilhados (nenhuma
 * alocacao de Path por particula/frame), pausa fora do RESUMED e
 * congela com reducao de movimento. Toque atravessa: sem pointerInput
 * nem semantica -- decoracao pura, nunca esconde icone/rotulo (os lobos
 * profundos caem nos vao entre os itens da barra).
 */

private data class Palette(
    val moundTop: Color,
    val moundMid: Color,
    val moundBottom: Color,
    val elements: List<Color>,
    val particle: List<Color>,
    val shadow: Color,      // sombra de contato sobre a barra
    val shade: Color,       // sombra interna (face frontal / crescentes)
    val rim: Color,         // fio de luz na crista
)

private fun palette(season: Season, dark: Boolean): Palette = when (season) {
    Season.WINTER -> Palette(
        moundTop = if (dark) Color(0xFFF7FAFD) else Color.White,
        moundMid = if (dark) Color(0xFFD9E7F5) else Color(0xFFE8F1FA),
        moundBottom = if (dark) Color(0xFFA9C4E2) else Color(0xFFC4D9EF),
        elements = listOf(Color.White, Color(0xFFEAF2FA), Color(0xFFD6E6F5)),
        // No papel claro, floco branco some: azul-gelo com nucleo branco.
        particle = if (dark) {
            listOf(Color.White, Color(0xFFDCEBFA), Color(0xFFB9D4F2))
        } else {
            listOf(Color(0xFF6FA8DC), Color(0xFF9CC3E8), Color(0xFF4E86C4))
        },
        shadow = Color(0xFF5E7FA6),
        shade = Color(0xFF9DBBDD),
        rim = Color.White,
    )
    Season.AUTUMN -> Palette(
        moundTop = Color(0xFFA86428),
        moundMid = Color(0xFF7E4218),
        moundBottom = Color(0xFF4E280E),
        elements = listOf(
            Color(0xFFE08A35), Color(0xFFC45E1E), Color(0xFFF0AC4C),
            Color(0xFF9A4714), Color(0xFFD97B29), Color(0xFFB5501B),
        ),
        particle = listOf(
            Color(0xFFD97B29), Color(0xFFB5501B),
            Color(0xFFE09A3E), Color(0xFFC96A2B),
        ),
        shadow = Color(0xFF2E1808),
        shade = Color(0xFF4A260E),
        rim = Color(0xFFF0AC4C),
    )
    Season.SPRING -> Palette(
        moundTop = if (dark) Color(0xFFF6CBD9) else Color(0xFFFBDCE8),
        moundMid = if (dark) Color(0xFFEEA9C2) else Color(0xFFF6BCD2),
        moundBottom = if (dark) Color(0xFFD67FA3) else Color(0xFFEE9BBB),
        elements = listOf(
            Color(0xFFF7A8C4), Color(0xFFFBD3E0), Color.White,
            Color(0xFFF28BB4), Color(0xFFF9C6D8),
        ),
        // No papel claro, petala palida some: rosa-forte.
        particle = if (dark) {
            listOf(Color(0xFFF7A8C4), Color(0xFFFBD3E0), Color.White)
        } else {
            listOf(Color(0xFFE7548C), Color(0xFFF28BB4), Color(0xFFD93A6B))
        },
        shadow = Color(0xFF9E4A6E),
        shade = Color(0xFFE58FB2),
        rim = Color.White,
    )
    Season.SUMMER -> Palette(
        moundTop = Color(0xFFF9DC8A),
        moundMid = Color(0xFFF2C14E),
        moundBottom = Color(0xFFD98E26),
        elements = listOf(
            Color(0xFFF2C14E), Color(0xFFE8A93D), Color(0xFFFFF3D6), Color(0xFFF9DE9A),
        ),
        particle = if (dark) {
            listOf(Color(0xFFF5C518), Color(0xFFFFE08A), Color.White)
        } else {
            listOf(Color(0xFFE8A00C), Color(0xFFF5C518), Color(0xFFD98E26))
        },
        shadow = Color(0xFF8A5A12),
        shade = Color(0xFFC07F1F),
        rim = Color(0xFFFFF3D6),
    )
}

/**
 * Perfil do monte: crista (topo) e escorrimento (base) como fracoes da
 * altura da camada. Deterministico por estacao; cada estacao tem uma
 * silhueta propria (lisa/dentada/ondulada/duna assimetrica).
 */
private class MoundProfile(private val season: Season) {
    private val hills: List<Triple<Float, Float, Float>>
    private val seedPhase: Float

    init {
        val random = Random(season.ordinal * 7919 + 13)
        hills = List(6) {
            Triple(
                0.06f + random.nextFloat() * 0.88f,
                0.09f + random.nextFloat() * 0.15f,
                0.45f + random.nextFloat() * 0.55f,
            )
        }
        seedPhase = random.nextFloat() * 6.283f
    }

    /** Altura da crista 0..1 (1 = pico mais alto). */
    fun crestHeight(xFrac: Float): Float {
        var h = 0.22f
        for ((center, width, height) in hills) {
            val d = (xFrac - center) / width
            h += height * 0.62f * exp(-d * d).toFloat()
        }
        // Textura da silhueta por estacao.
        h += when (season) {
            Season.WINTER -> 0.03f * sin(xFrac * 22f + seedPhase)
            // Pilha de folhas: crista dentada.
            Season.AUTUMN -> 0.10f * abs(sin(xFrac * 46f + seedPhase)) -
                0.05f * abs(sin(xFrac * 13f))
            // Petalas: festao de arcos redondos.
            Season.SPRING -> 0.07f * abs(sin(xFrac * 30f + seedPhase))
            // Duna: crista assimetrica (sobe devagar, cai rapido).
            Season.SUMMER -> 0.08f * sin(xFrac * 17f + seedPhase).pow(3)
        }
        val edge = sin(PI * xFrac.coerceIn(0f, 1f)).toFloat()
        return (h * (0.45f + 0.55f * edge)).coerceIn(0.08f, 1f)
    }

    /**
     * Profundidade do escorrimento sobre a barra 0..1. Lobos profundos
     * nos vaos entre os 4 itens (x=0, .25, .5, .75, 1) e rasos sobre os
     * icones (x=.125, .375, .625, .875): funde com a barra sem esconder
     * icone nem rotulo, e a base nunca e uma linha reta.
     */
    fun spillDepth(xFrac: Float): Float {
        var d = 0.18f + 0.07f * sin(xFrac * 27f + seedPhase * 2f)
        for (gap in floatArrayOf(0f, 0.25f, 0.5f, 0.75f, 1f)) {
            val dist = (xFrac - gap) / 0.07f
            d += 0.55f * exp(-dist * dist).toFloat()
        }
        // Linguas menores irregulares por estacao.
        d += when (season) {
            Season.WINTER -> 0.06f * sin(xFrac * 41f + seedPhase)
            Season.AUTUMN -> 0.07f * abs(sin(xFrac * 53f + seedPhase))
            Season.SPRING -> 0.08f * abs(sin(xFrac * 37f + seedPhase))
            Season.SUMMER -> 0.05f * sin(xFrac * 33f + seedPhase)
        }
        return d.coerceIn(0.08f, 1f)
    }
}

/** Elemento grande pousado no monte (posicao/tamanho deterministicos). */
private data class Placed(
    val xFrac: Float,
    val depth: Float, // 0 = crista, 1 = frente/baixa (maior, perspectiva)
    val sizeDp: Float,
    val rotation: Float,
    val colorIndex: Int,
    val variant: Float,
)

private fun placedElements(season: Season): List<Placed> {
    val random = Random(season.ordinal * 104729 + 7)
    val count = when (season) {
        Season.WINTER -> 20
        Season.AUTUMN -> 32
        Season.SPRING -> 30
        Season.SUMMER -> 26
    }
    return List(count) {
        val depth = random.nextFloat().pow(0.8f)
        Placed(
            xFrac = random.nextFloat(),
            depth = depth,
            sizeDp = when (season) {
                Season.WINTER -> 10f + random.nextFloat() * 8f
                Season.AUTUMN -> 11f + random.nextFloat() * 10f
                Season.SPRING -> 7f + random.nextFloat() * 7f
                Season.SUMMER -> 8f + random.nextFloat() * 9f
            } * (0.7f + depth * 0.5f),
            rotation = random.nextFloat() * 360f,
            colorIndex = random.nextInt(6),
            variant = random.nextFloat(),
        )
    }.sortedBy { it.depth } // fundo primeiro, frente por cima
}

/**
 * Altura total da camada e quanto ela sobe acima da barra. Contido de
 * proposito (rodada 3): pico ~13dp acima da barra, escorrimento maximo
 * ~12dp sobre ela SO nos vaos entre itens; sobre os icones fica a
 * ~6dp da borda, acima da pilula do selecionado (que comeca ~12dp
 * abaixo do topo da barra). Decoracao pousada, nao invasao.
 */
private val LayerHeight = 30.dp
private val RiseAboveBar = 14.dp

/**
 * Barra inferior com o material pousado sobre o topo. [content] e a
 * NavigationBar. Sem estacao, so a barra.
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
        Box(Modifier.padding(top = RiseAboveBar)) { content() }
        AccumulatedLayer(
            season = season,
            darkTheme = darkTheme,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .height(LayerHeight),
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
    val placed = remember(season) { placedElements(season) }
    Canvas(modifier.clearAndSetSemantics { }) {
        drawAccumulation(season, profile, colors, placed)
    }
}

private fun DrawScope.drawAccumulation(
    season: Season,
    profile: MoundProfile,
    colors: Palette,
    placed: List<Placed>,
) {
    val w = size.width
    val h = size.height
    // Crista: pico ~1dp do topo da camada (~13dp acima da barra),
    // vales ~10dp (ainda acima da borda da barra).
    fun crestY(xFrac: Float): Float =
        h * (0.34f - 0.30f * profile.crestHeight(xFrac))
    // Base: escorre de ~16dp a ~26dp da camada = 2..12dp sobre a
    // barra, fundo so nos vaos entre itens (ver spillDepth).
    fun baseY(xFrac: Float): Float =
        h * (0.52f + 0.34f * profile.spillDepth(xFrac))

    val steps = 96
    val body = Path().apply {
        for (i in 0..steps) {
            val xFrac = i / steps.toFloat()
            val x = xFrac * w
            if (i == 0) moveTo(x, crestY(xFrac)) else lineTo(x, crestY(xFrac))
        }
        for (i in steps downTo 0) {
            val xFrac = i / steps.toFloat()
            lineTo(xFrac * w, baseY(xFrac))
        }
        close()
    }

    // Sombra de contato: silhueta deslocada sobre a barra (2 passadas
    // translucidas = borda macia sem blur de plataforma).
    translate(top = 3.5f * density) {
        drawPath(body, colors.shadow, alpha = 0.12f)
    }
    translate(top = 1.8f * density) {
        drawPath(body, colors.shadow, alpha = 0.16f)
    }

    // Corpo com gradiente vertical (luz na crista, peso na base).
    drawPath(
        path = body,
        brush = Brush.verticalGradient(
            colors = listOf(colors.moundTop, colors.moundMid, colors.moundBottom),
            startY = 0f,
            endY = h,
        ),
    )

    clipPath(body) {
        // Sombra interna sob a crista e na face frontal inferior.
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(colors.shade.copy(alpha = 0f), colors.shade.copy(alpha = 0.45f)),
                startY = h * 0.55f,
                endY = h,
            ),
            size = size,
        )
        drawTexture(season, colors, ::crestY, ::baseY)
    }
    // Elementos grandes reconheciveis sobre a crista e a frente, fora
    // do clip p/ sobressair da silhueta; o centro e limitado p/ a base
    // do elemento nao avancar sobre os icones da barra.
    for (el in placed) {
        val x = el.xFrac * w
        val top = crestY(el.xFrac)
        val bottom = baseY(el.xFrac)
        val sizePx = el.sizeDp * density
        val y = (top + el.depth * (bottom - top) * 0.85f -
            (1f - el.depth) * sizePx * 0.15f)
            .coerceAtMost(bottom - sizePx * 0.45f)
        drawPlaced(season, el, Offset(x, y), colors)
    }

    // Fio de luz acompanhando a crista irregular.
    val rim = Path().apply {
        for (i in 0..steps) {
            val xFrac = i / steps.toFloat()
            val x = xFrac * w
            if (i == 0) moveTo(x, crestY(xFrac)) else lineTo(x, crestY(xFrac))
        }
    }
    drawPath(rim, colors.rim, style = Stroke(width = 1.8f * density), alpha = 0.9f)
}

/** Textura fina dentro do corpo (grao, pontinhos, sombras curtas). */
private fun DrawScope.drawTexture(
    season: Season,
    colors: Palette,
    crestY: (Float) -> Float,
    baseY: (Float) -> Float,
) {
    val w = size.width
    val random = Random(season.ordinal * 31 + 101)
    val count = when (season) {
        Season.WINTER -> 46
        Season.AUTUMN -> 52
        Season.SPRING -> 44
        Season.SUMMER -> 200 // areia: grao denso
    }
    repeat(count) {
        val xFrac = random.nextFloat()
        val depth = random.nextFloat()
        val y = crestY(xFrac) + depth * (baseY(xFrac) - crestY(xFrac))
        val color = colors.elements[random.nextInt(colors.elements.size)]
        when (season) {
            Season.SUMMER -> drawCircle(
                color = if (random.nextFloat() < 0.35f) colors.shade else color,
                radius = (0.7f + random.nextFloat() * 1.1f) * density,
                center = Offset(xFrac * w, y),
                alpha = 0.5f + depth * 0.5f,
            )
            Season.WINTER -> drawCircle(
                // Brilho fino de neve, nao bolinha: raio pequeno e
                // alpha baixo, maioria branca sobre a duna.
                color = if (random.nextFloat() < 0.25f) colors.shade else Color.White,
                radius = (0.6f + random.nextFloat() * 1.1f) * density,
                center = Offset(xFrac * w, y),
                alpha = 0.30f + depth * 0.40f,
            )
            else -> drawCircle(
                color = if (random.nextFloat() < 0.3f) colors.shade else color,
                radius = (1f + random.nextFloat() * 1.8f) * density,
                center = Offset(xFrac * w, y),
                alpha = 0.3f + depth * 0.4f,
            )
        }
    }
    if (season == Season.SUMMER) {
        // Cristas de duna: linhas onduladas acompanhando o relevo.
        for (band in 0..2) {
            val ridge = Path()
            val steps = 72
            for (i in 0..steps) {
                val xFrac = i / steps.toFloat()
                val y = crestY(xFrac) +
                    (0.25f + band * 0.24f) * (baseY(xFrac) - crestY(xFrac)) +
                    sin(xFrac * 24f + band * 2.1f) * 1.6f * density
                if (i == 0) ridge.moveTo(xFrac * w, y) else ridge.lineTo(xFrac * w, y)
            }
            drawPath(
                ridge, colors.shade,
                style = Stroke(width = 1.3f * density), alpha = 0.35f,
            )
            translate(top = -1.6f * density) {
                drawPath(
                    ridge, colors.rim,
                    style = Stroke(width = 1.1f * density), alpha = 0.5f,
                )
            }
        }
    }
}

private fun DrawScope.drawPlaced(
    season: Season,
    el: Placed,
    center: Offset,
    colors: Palette,
) {
    val sizePx = el.sizeDp * density
    val color = colors.elements[el.colorIndex % colors.elements.size]
    val alpha = 0.82f + el.depth * 0.18f
    when (season) {
        Season.WINTER -> {
            // Duna de neve LISA: elipse larga e baixa, sombra azulada
            // so na base, fio de luz na crista e brilho pontual. Nada
            // de bolas sobrepostas (lia como espuma/bolha, rodada 2).
            val wEl = sizePx * 1.5f
            val hEl = sizePx * 0.62f
            drawOval(
                color = colors.shade,
                topLeft = center + Offset(-wEl / 2f, -hEl / 2f + hEl * 0.34f),
                size = Size(wEl, hEl),
                alpha = alpha * 0.5f,
            )
            drawOval(
                color = color,
                topLeft = center + Offset(-wEl / 2f, -hEl / 2f),
                size = Size(wEl, hEl),
                alpha = alpha,
            )
            drawArc(
                color = Color.White,
                startAngle = 195f, sweepAngle = 150f, useCenter = false,
                topLeft = center + Offset(-wEl / 2f, -hEl / 2f),
                size = Size(wEl, hEl),
                style = Stroke(width = 1.4f * density),
                alpha = alpha * 0.95f,
            )
            if (el.variant < 0.35f) {
                drawSparkle(
                    center + Offset(-wEl * 0.18f, -hEl * 0.42f),
                    sizePx * 0.34f, Color.White, 0.95f,
                )
            }
        }
        Season.AUTUMN -> {
            // Folha grande com sombra propria atras (pilha, nao confete).
            drawLeaf(
                center + Offset(sizePx * 0.08f, sizePx * 0.12f),
                sizePx, el.rotation, colors.shade, alpha * 0.5f,
            )
            drawLeaf(center, sizePx, el.rotation, color, alpha, vein = colors.shade)
        }
        Season.SPRING -> {
            // Leque de 5 petalas PEQUENAS e translucidas agrupadas
            // (grandes e opacas liam como bolhas rosas, rodada 2).
            for (k in -2..2) {
                drawPetal(
                    center + Offset(k * sizePx * 0.20f, abs(k) * sizePx * 0.07f),
                    sizePx * 0.72f,
                    el.rotation + k * 30f,
                    colors.elements[(el.colorIndex + k + 10) % colors.elements.size],
                    alpha * 0.55f,
                )
            }
            drawCircle(Color.White, sizePx * 0.07f, center, alpha * 0.85f)
        }
        Season.SUMMER -> {
            if (el.variant < 0.22f) {
                drawShell(center, sizePx * 0.8f, el.rotation, colors)
            } else if (el.variant < 0.45f) {
                drawSparkle(center, sizePx * 0.7f, Color.White, 0.95f)
            } else {
                // Montinho de areia com crista iluminada.
                val r = sizePx / 2f
                drawCircle(colors.shade, r * 0.9f, center + Offset(r * 0.15f, r * 0.35f), alpha * 0.5f)
                drawCircle(color, r * 0.85f, center, alpha)
                drawArc(
                    color = colors.rim,
                    startAngle = 180f, sweepAngle = 140f, useCenter = false,
                    topLeft = center + Offset(-r * 0.85f, -r * 0.85f),
                    size = Size(r * 1.7f, r * 1.7f),
                    style = Stroke(width = 1.6f * density),
                    alpha = 0.8f,
                )
            }
        }
    }
}

/** Concha: leque com sulcos radiais (verao/praia reconhecivel). */
private fun DrawScope.drawShell(
    center: Offset,
    sizePx: Float,
    rotationDeg: Float,
    colors: Palette,
) {
    withTransform({
        translate(center.x, center.y)
        rotate(rotationDeg, Offset.Zero)
    }) {
        val r = sizePx / 2f
        drawArc(
            color = Color(0xFFFFE9D2),
            startAngle = 180f, sweepAngle = 180f, useCenter = true,
            topLeft = Offset(-r, -r), size = Size(sizePx, sizePx),
        )
        for (k in 0..4) {
            val angle = (180f + k * 45f) * PI / 180.0
            drawLine(
                color = colors.shade,
                start = Offset(0f, 0f),
                end = Offset(cos(angle).toFloat() * r, sin(angle).toFloat() * r),
                strokeWidth = 1.2f * density,
                alpha = 0.65f,
            )
        }
        drawArc(
            color = colors.shade,
            startAngle = 180f, sweepAngle = 180f, useCenter = false,
            topLeft = Offset(-r, -r), size = Size(sizePx, sizePx),
            style = Stroke(width = 1.4f * density), alpha = 0.7f,
        )
    }
}

// ---------------------------------------------------------------------
// Particulas
// ---------------------------------------------------------------------

private data class Particle(
    val xFrac: Float,
    val phase: Float,
    val speed: Float,     // fracao da altura por segundo
    val sizeDp: Float,
    val depth: Float,     // 0 fundo (pequena/lenta/fraca), 1 frente
    val swayAmp: Float,
    val swayFreq: Float,
    val rotSpeed: Float,
    val colorIndex: Int,
    val alpha: Float,
)

private fun particlesFor(season: Season): List<Particle> {
    val random = Random(season.ordinal * 31337 + 3)
    val count = when (season) {
        Season.WINTER -> 44
        Season.AUTUMN -> 30
        Season.SPRING -> 38
        Season.SUMMER -> 36
    }
    val baseSpeed = when (season) {
        Season.WINTER -> 0.045f
        Season.AUTUMN -> 0.055f
        Season.SPRING -> 0.040f
        Season.SUMMER -> 0.035f
    }
    return List(count) {
        val depth = random.nextFloat()
        // Densidade maior nas bordas: menos particula sobre o texto
        // central do artigo, mais nos cantos (leitura preservada).
        val u = random.nextFloat() - 0.5f
        val edgeBiased = 0.5f + (if (u < 0) -1f else 1f) *
            (abs(u) * 2f).pow(0.72f) / 2f
        Particle(
            xFrac = edgeBiased,
            phase = random.nextFloat(),
            speed = baseSpeed * (0.55f + depth * 0.9f) *
                (0.8f + random.nextFloat() * 0.4f),
            sizeDp = when (season) {
                Season.WINTER -> 2f + depth * 5f
                Season.AUTUMN -> 9f + depth * 11f
                Season.SPRING -> 6f + depth * 7f
                Season.SUMMER -> 3.5f + depth * 6f
            },
            depth = depth,
            swayAmp = 0.006f + random.nextFloat() * 0.02f,
            swayFreq = 0.5f + random.nextFloat() * 1.1f,
            rotSpeed = (random.nextFloat() - 0.5f) * 160f,
            colorIndex = random.nextInt(4),
            // Fundo discreto, frente presente mas nunca opaca sobre texto.
            alpha = 0.24f + depth * 0.44f,
        )
    }.sortedBy { it.depth }
}

/**
 * Particulas pela tela. [staticTimeSeconds] fixa um instante (screenshot
 * tests deterministicos e previa nas Configuracoes); null = animado.
 * [bottomExclusion] e a faixa inferior onde nada cai (barra/rotulos na
 * previa); no app a camada ocupa so a area de conteudo, entao o pouso
 * acontece na borda do monte.
 */
@Composable
fun SeasonalParticles(
    season: Season,
    darkTheme: Boolean,
    modifier: Modifier = Modifier,
    staticTimeSeconds: Float? = null,
    bottomExclusion: Dp = 0.dp,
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
                var lastUpdate = -1L
                while (true) {
                    withInfiniteAnimationFrameMillis { frame ->
                        if (startFrame < 0) {
                            startFrame = frame
                            startTime = timeState.floatValue
                        }
                        // Teto de ~30fps: decoracao nao precisa de 120Hz
                        // no Edge; entre atualizacoes nada e invalidado.
                        if (lastUpdate < 0 || frame - lastUpdate >= 33L) {
                            lastUpdate = frame
                            timeState.floatValue =
                                startTime + (frame - startFrame) / 1000f
                        }
                    }
                }
            }
        }
    }

    Canvas(modifier.fillMaxSize().clearAndSetSemantics { }) {
        // Leitura do relogio so aqui: invalida desenho, nao composicao.
        val t = timeState.floatValue
        drawParticles(season, particles, colors, t, darkTheme, bottomExclusion.toPx())
    }
}

private fun DrawScope.drawParticles(
    season: Season,
    particles: List<Particle>,
    colors: Palette,
    t: Float,
    darkTheme: Boolean,
    bottomExclusionPx: Float,
) {
    val w = size.width
    val h = size.height
    val landingY = h - bottomExclusionPx // onde o monte recebe a particula
    val travelPx = landingY + 24f * density
    for (p in particles) {
        val progress = (p.phase + t * p.speed) % 1f
        // Envelope: nasce suave, pousa desvanecendo e encolhendo no monte
        // (verao: nasce do monte e some no alto).
        val fadeIn = (progress / 0.08f).coerceAtMost(1f)
        val fadeOut = ((1f - progress) / 0.14f).coerceAtMost(1f)
        val envelope = minOf(fadeIn, fadeOut)
        if (envelope <= 0.01f) continue
        val y = if (season == Season.SUMMER) {
            landingY - progress * travelPx
        } else {
            -12f * density + progress * travelPx
        }
        val sway = sin((t * p.swayFreq + p.phase * 6.283f).toDouble()).toFloat()
        val x = (p.xFrac + sway * p.swayAmp) * w
        val shrink = 0.55f + 0.45f * fadeOut // encolhe ao pousar
        val sizePx = p.sizeDp * density * shrink
        val color = colors.particle[p.colorIndex % colors.particle.size]
        val rotation = p.phase * 360f + t * p.rotSpeed
        // Zona da barra: presenca cheia so nos ~150dp acima do monte;
        // sobre o texto (catalogo/artigo/estacoes) a particula vira
        // fantasma (16%) -- decoracao nao pousa em rotulo (rodada 3).
        // Vale p/ queda e p/ subida do verao (distancia do pouso).
        val distFromLandingDp = abs(landingY - y) / density
        val zoneFactor = when {
            distFromLandingDp <= 150f -> 1f
            distFromLandingDp >= 430f -> 0.16f
            else -> 1f - 0.84f * (distFromLandingDp - 150f) / 280f
        }
        val alpha = p.alpha * envelope * zoneFactor *
            if (darkTheme) 0.95f else 1f
        // Flip 3D barato p/ folha/petala: escala X oscila com o giro.
        val flip = cos((t * p.swayFreq * 2.2f + p.phase * 6.283f).toDouble())
            .toFloat().coerceIn(-1f, 1f)
        val scaleX = if (season == Season.AUTUMN || season == Season.SPRING) {
            0.35f + 0.65f * abs(flip)
        } else 1f

        // Halo/sombra curta no tema claro: contraste sobre papel e capas.
        if (!darkTheme) {
            drawParticleShape(
                season, Offset(x + 1.1f * density, y + 1.4f * density),
                sizePx, rotation, scaleX, colors.shadow, alpha * 0.30f,
            )
        }
        drawParticleShape(season, Offset(x, y), sizePx, rotation, scaleX, color, alpha)
        if (season == Season.WINTER) {
            // Nucleo branco: floco reconhecivel mesmo azul no papel.
            drawCircle(Color.White, sizePx * 0.20f, Offset(x, y), alpha)
        }
    }
}

private fun DrawScope.drawParticleShape(
    season: Season,
    center: Offset,
    sizePx: Float,
    rotation: Float,
    scaleX: Float,
    color: Color,
    alpha: Float,
) {
    when (season) {
        Season.WINTER -> {
            drawCircle(color, sizePx / 2f, center, alpha)
            if (sizePx > 5.5f * density) {
                for (arm in 0 until 3) {
                    val angle = (rotation + arm * 60f) * PI / 180.0
                    val dx = cos(angle).toFloat() * sizePx * 0.85f
                    val dy = sin(angle).toFloat() * sizePx * 0.85f
                    drawLine(
                        color = color,
                        start = Offset(center.x - dx, center.y - dy),
                        end = Offset(center.x + dx, center.y + dy),
                        strokeWidth = 1.1f * density,
                        alpha = alpha,
                    )
                }
            }
        }
        Season.AUTUMN -> drawLeaf(center, sizePx, rotation, color, alpha, scaleX = scaleX)
        Season.SPRING -> drawPetal(center, sizePx, rotation, color, alpha, scaleX = scaleX)
        Season.SUMMER -> {
            drawSparkle(center, sizePx, color, alpha)
            drawCircle(color, sizePx * 0.14f, center, alpha)
        }
    }
}

// ---------------------------------------------------------------------
// Formas unitarias compartilhadas (sem alocacao por particula/frame)
// ---------------------------------------------------------------------

private object UnitPaths {
    val leaf: Path by lazy {
        Path().apply {
            moveTo(0f, -0.5f)
            quadraticBezierTo(0.42f, -0.1f, 0f, 0.5f)
            quadraticBezierTo(-0.42f, -0.1f, 0f, -0.5f)
            close()
        }
    }
    val petal: Path by lazy {
        Path().apply {
            moveTo(0f, -0.5f)
            cubicTo(0.5f, -0.25f, 0.38f, 0.35f, 0f, 0.5f)
            cubicTo(-0.38f, 0.35f, -0.5f, -0.25f, 0f, -0.5f)
            close()
        }
    }
    val sparkle: Path by lazy {
        Path().apply {
            moveTo(0f, -0.5f)
            quadraticBezierTo(0.11f, -0.11f, 0.5f, 0f)
            quadraticBezierTo(0.11f, 0.11f, 0f, 0.5f)
            quadraticBezierTo(-0.11f, 0.11f, -0.5f, 0f)
            quadraticBezierTo(-0.11f, -0.11f, 0f, -0.5f)
            close()
        }
    }
}

/** Folha: elipse apontada com nervura e cabinho, rotacionada. */
private fun DrawScope.drawLeaf(
    center: Offset,
    sizePx: Float,
    rotationDeg: Float,
    color: Color,
    alpha: Float,
    vein: Color = color,
    scaleX: Float = 1f,
) {
    withTransform({
        translate(center.x, center.y)
        rotate(rotationDeg, Offset.Zero)
        scale(sizePx * scaleX, sizePx, Offset.Zero)
    }) {
        drawPath(UnitPaths.leaf, color, alpha = alpha)
        // Nervura central + laterais curtas (folha, nao losango).
        drawLine(
            color = vein, start = Offset(0f, -0.5f), end = Offset(0f, 0.62f),
            strokeWidth = 0.07f, alpha = alpha * 0.6f,
        )
        for (k in -1..1) {
            if (k == 0) continue
            drawLine(
                color = vein, start = Offset(0f, k * 0.18f),
                end = Offset(0.26f, k * 0.18f - 0.14f),
                strokeWidth = 0.045f, alpha = alpha * 0.45f,
            )
            drawLine(
                color = vein, start = Offset(0f, k * 0.18f),
                end = Offset(-0.26f, k * 0.18f - 0.14f),
                strokeWidth = 0.045f, alpha = alpha * 0.45f,
            )
        }
    }
}

/** Petala translucida: gota suave com brilho interno. */
private fun DrawScope.drawPetal(
    center: Offset,
    sizePx: Float,
    rotationDeg: Float,
    color: Color,
    alpha: Float,
    scaleX: Float = 1f,
) {
    withTransform({
        translate(center.x, center.y)
        rotate(rotationDeg, Offset.Zero)
        scale(sizePx * scaleX, sizePx, Offset.Zero)
    }) {
        drawPath(UnitPaths.petal, color, alpha = alpha)
        drawOval(
            color = Color.White,
            topLeft = Offset(-0.16f, -0.34f),
            size = Size(0.3f, 0.42f),
            alpha = alpha * 0.4f,
        )
        drawLine(
            color = color, start = Offset(0f, -0.42f), end = Offset(0f, 0.42f),
            strokeWidth = 0.05f, alpha = alpha * 0.5f,
        )
    }
}

/** Brilho de sol: estrela de 4 pontas. */
private fun DrawScope.drawSparkle(
    center: Offset,
    sizePx: Float,
    color: Color,
    alpha: Float,
) {
    withTransform({
        translate(center.x, center.y)
        scale(sizePx, sizePx, Offset.Zero)
    }) {
        drawPath(UnitPaths.sparkle, color, alpha = alpha)
    }
}
