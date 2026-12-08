package app.estante.reader.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import app.estante.reader.ui.theme.LocalTints
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin

/**
 * Fundo de página por tema. Fica atrás do texto para que cada tema tenha
 * uma experiência de leitura própria, não só uma troca de cores.
 */
@Composable
fun PageAtmosphere(theme: String, chapter: Int, page: Int, modifier: Modifier = Modifier) {
    when (theme) {
        "pergaminho" -> ParchmentPage(chapter, page, modifier)
        "oled" -> OledGlow(modifier)
        "afterglow" -> AfterglowField(modifier)
        "aurora" -> AuroraWash(modifier)
        "revista" -> RisoPaper(modifier)
        else -> PrismaAura(modifier)
    }
}

/** Manchas, foxing e desgaste por cima do texto. Determinístico por capítulo/página. */
@Composable
fun PageWear(theme: String, chapter: Int, page: Int, modifier: Modifier = Modifier) {
    if (theme == "pergaminho") ParchmentWear(chapter, page, modifier)
}

@Composable
private fun ParchmentPage(chapter: Int, page: Int, modifier: Modifier) {
    val infinite = rememberInfiniteTransition(label = "parchmentDust")
    val dust by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            tween(26_000, easing = LinearEasing),
            RepeatMode.Restart,
        ),
        label = "parchmentDustPhase",
    )
    Box(modifier) {
        Canvas(Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val random = java.util.Random(chapter * 92_821L + page * 68_917L + 11L)

        // Manchas largas e difusas, sem virar bolinhas.
        repeat(16) {
            val x = random.nextFloat() * w
            val y = random.nextFloat() * h
            val radius = w * (.18f + random.nextFloat() * .22f)
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0x076B4A24), Color.Transparent),
                    center = Offset(x, y),
                    radius = radius,
                ),
                radius = radius,
                center = Offset(x, y),
            )
        }

        // Grão e foxing miúdo.
        repeat(260) {
            drawCircle(
                color = Color(0x167A4E24),
                radius = (.35f + random.nextFloat() * .9f).dp.toPx(),
                center = Offset(w * random.nextFloat(), h * random.nextFloat()),
            )
        }

        // Fibras e vincos curtos.
        repeat(64) {
            val x = random.nextFloat() * w
            val y = random.nextFloat() * h
            drawLine(
                color = Color(0x0A5C4326),
                start = Offset(x, y),
                end = Offset(x + w * (.06f + random.nextFloat() * .22f), y + (random.nextFloat() - .5f) * 3f),
                strokeWidth = .65f,
            )
        }
        repeat(18) {
            val x = random.nextFloat() * w
            val y = random.nextFloat() * h
            drawOval(
                color = Color(0x085C4326),
                topLeft = Offset(x, y),
                size = Size(w * (.08f + random.nextFloat() * .2f), (2 + random.nextFloat() * 7).dp.toPx()),
            )
        }

        // Borda queimada/vinheta.
        drawRect(
            brush = Brush.radialGradient(
                colorStops = arrayOf(
                    0f to Color.Transparent,
                    .60f to Color.Transparent,
                    1f to Color(0x385A3A1C),
                ),
                center = Offset(w / 2, h / 2),
                radius = max(w, h) * .74f,
            ),
        )

        // Vinco antigo, diferente em cada página.
        val foldX = w * (.28f + random.nextFloat() * .38f)
        drawLine(
            color = Color(0x0C6B4A24),
            start = Offset(foldX, 0f),
            end = Offset(foldX + (random.nextFloat() - .5f) * 24f, h),
            strokeWidth = 2.2f,
        )
        drawLine(
            color = Color(0x086B4A24),
            start = Offset(foldX + 2.5f, 0f),
            end = Offset(foldX + 2.5f + (random.nextFloat() - .5f) * 20f, h),
            strokeWidth = 1f,
        )

        // Borda direita gasta, página a página.
        val baseX = w * (.965f + random.nextFloat() * .012f)
        val edge = Path().apply {
            moveTo(w, 0f)
            lineTo(baseX, 0f)
            var y = 0f
            while (y < h) {
                y += (14 + random.nextInt(18)).dp.toPx()
                lineTo(baseX - random.nextInt(4).dp.toPx(), y.coerceAtMost(h))
            }
            lineTo(w, h)
            close()
        }
        drawPath(edge, Color(0x1C5A3A1C))

        // Mancha de umidade no canto inferior.
        val damp = Offset(w * .12f, h * .9f)
        val dampRadius = w * .32f
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color(0x126B4A24), Color.Transparent),
                center = damp,
                radius = dampRadius,
            ),
            radius = dampRadius,
            center = damp,
        )

        // Poeira suspensa em camada separada para animar sem redesenhar o papel.
        }
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val phase = dust
            repeat(14) {
                val mote = java.util.Random(it * 5_003L + 41L)
                val x = w * mote.nextFloat()
                val y = ((h * mote.nextFloat()) + phase * h * .07f) % h
                drawCircle(
                    color = Color(0x1AFFF4DC),
                    radius = (.5f + mote.nextFloat() * .9f).dp.toPx(),
                    center = Offset(x, y),
                )
            }
        }
    }
}

@Composable
private fun ParchmentWear(chapter: Int, page: Int, modifier: Modifier) {
    val kind = (((chapter * 13 + page * 7) % 4) + 4) % 4
    if (kind == 0) return
    Canvas(modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val random = java.util.Random(chapter * 7_919L + page * 104_729L + 17L)
        when (kind) {
            1 -> {
                repeat(22) {
                    drawCircle(
                        color = Color(0x247A4E24),
                        radius = (.7f + random.nextFloat() * 1.9f).dp.toPx(),
                        center = Offset(w * random.nextFloat(), h * random.nextFloat()),
                    )
                }
                drawLine(
                    color = Color(0x146B4A24),
                    start = Offset(w * .62f, 0f),
                    end = Offset(w * .57f, h),
                    strokeWidth = 1.1f,
                )
            }
            2 -> {
                val center = Offset(w * .14f, h * .86f)
                val radius = w * .34f
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(Color(0x1E6B4A24), Color.Transparent),
                        center = center,
                        radius = radius,
                    ),
                    radius = radius,
                    center = center,
                )
                drawRect(
                    brush = Brush.verticalGradient(
                        listOf(Color.Transparent, Color(0x1A6B4A24)),
                        startY = h * .7f,
                        endY = h,
                    ),
                    topLeft = Offset(0f, h * .7f),
                    size = Size(w, h * .3f),
                )
            }
            else -> {
                val radius = w * .26f
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(Color(0x305A3616), Color(0x146B4A24), Color.Transparent),
                        center = Offset(w, 0f),
                        radius = radius,
                    ),
                    radius = radius,
                    center = Offset(w, 0f),
                )
                repeat(12) {
                    drawCircle(
                        color = Color(0x1C5A3616),
                        radius = (.6f + random.nextFloat() * 1.3f).dp.toPx(),
                        center = Offset(w * random.nextFloat(), h * random.nextFloat()),
                    )
                }
            }
        }

        drawRect(
            brush = Brush.verticalGradient(
                listOf(Color(0x125A3C1E), Color.Transparent),
                startY = 0f,
                endY = 18.dp.toPx(),
            ),
            size = Size(w, 18.dp.toPx()),
        )
        drawRect(
            brush = Brush.verticalGradient(
                listOf(Color.Transparent, Color(0x145A3C1E)),
                startY = h - 20.dp.toPx(),
                endY = h,
            ),
            topLeft = Offset(0f, h - 20.dp.toPx()),
            size = Size(w, 20.dp.toPx()),
        )
    }
}

@Composable
private fun PrismaAura(modifier: Modifier) {
    val t = LocalTints.current
    val infinite = rememberInfiniteTransition(label = "prismaPage")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            tween(16_000, easing = FastOutSlowInEasing),
            RepeatMode.Reverse,
        ),
        label = "prismaPhase",
    )
    Canvas(modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val drift = (phase - .5f) * w * .12f
        listOf(
            Triple(.18f, .22f, t.enC1),
            Triple(.82f, .74f, t.enC2),
            Triple(.52f, .5f, t.b3),
        ).forEachIndexed { index, (x, y, color) ->
            val radius = w * (.46f + index * .07f)
            val center = Offset(w * x + drift * (if (index % 2 == 0) 1 else -1), h * y - drift * .35f)
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(color.copy(alpha = .13f), Color.Transparent),
                    center = center,
                    radius = radius,
                ),
                radius = radius,
                center = center,
            )
        }
        repeat(18) {
            val random = java.util.Random(it * 7_919L + 3L)
            val x = w * random.nextFloat()
            val y = ((h * random.nextFloat()) + phase * h * .05f) % h
            val twinkle = .5f + .5f * sin(phase * 6.28f + it)
            drawCircle(
                color = Color.White.copy(alpha = .08f + .10f * twinkle),
                radius = (.8f + random.nextFloat() * .7f).dp.toPx(),
                center = Offset(x, y),
            )
        }
    }
}

@Composable
private fun AuroraWash(modifier: Modifier) {
    val t = LocalTints.current
    val infinite = rememberInfiniteTransition(label = "auroraPage")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            tween(20_000, easing = FastOutSlowInEasing),
            RepeatMode.Reverse,
        ),
        label = "auroraPhase",
    )
    Canvas(modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val sun = Offset(w * .18f, h * (.12f + .04f * phase))
        val sunRadius = w * .62f
        drawCircle(
            brush = Brush.radialGradient(
                listOf(t.enC1.copy(alpha = .22f), Color.Transparent),
                center = sun,
                radius = sunRadius,
            ),
            radius = sunRadius,
            center = sun,
        )
        val cool = Offset(w * .9f, h * .86f)
        drawCircle(
            brush = Brush.radialGradient(
                listOf(t.enC2.copy(alpha = .14f), Color.Transparent),
                center = cool,
                radius = w * .55f,
            ),
            radius = w * .55f,
            center = cool,
        )
        rotate(-26f + phase * 9f, pivot = Offset.Zero) {
            repeat(4) {
                val x = w * (.06f * it - .02f)
                drawRect(
                    brush = Brush.linearGradient(
                        listOf(Color.Transparent, Color.White.copy(alpha = .07f), Color.Transparent),
                        start = Offset(x, 0f),
                        end = Offset(x + w * .22f, h),
                    ),
                    topLeft = Offset(x, 0f),
                    size = Size(w * .18f, h),
                )
            }
        }
    }
}

@Composable
private fun AfterglowField(modifier: Modifier) {
    val t = LocalTints.current
    val infinite = rememberInfiniteTransition(label = "afterglowPage")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            tween(12_000, easing = LinearEasing),
            RepeatMode.Restart,
        ),
        label = "afterglowPhase",
    )
    Canvas(modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        val top = Offset(w * .82f, -h * .04f)
        drawCircle(
            brush = Brush.radialGradient(
                listOf(t.rc1.copy(alpha = .16f), Color.Transparent),
                center = top,
                radius = w * .62f,
            ),
            radius = w * .62f,
            center = top,
        )
        val bottom = Offset(w * .08f, h * .92f)
        drawCircle(
            brush = Brush.radialGradient(
                listOf(t.rc2.copy(alpha = .14f), Color.Transparent),
                center = bottom,
                radius = w * .5f,
            ),
            radius = w * .5f,
            center = bottom,
        )

        // Horizonte synthwave.
        val horizon = h * .7f
        for (i in 0..6) {
            val ratio = i / 6f
            val y = horizon + (h - horizon) * ratio * ratio
            drawLine(
                color = t.rc1.copy(alpha = .11f),
                start = Offset(0f, y),
                end = Offset(w, y),
                strokeWidth = 1f,
            )
        }
        val vanishing = Offset(w / 2, horizon)
        for (i in -4..4) {
            drawLine(
                color = t.rc2.copy(alpha = .09f),
                start = vanishing,
                end = Offset(w / 2 + i * w * .23f, h),
                strokeWidth = 1f,
            )
        }

        val bandY = h * (.18f + .62f * phase)
        drawRect(
            brush = Brush.verticalGradient(
                listOf(Color.Transparent, t.rc1.copy(alpha = .07f), Color.Transparent),
                startY = bandY - 44f,
                endY = bandY + 44f,
            ),
            topLeft = Offset(0f, bandY - 44f),
            size = Size(w, 88f),
        )

        repeat(22) {
            val random = java.util.Random(it * 3_571L + 9L)
            val x = w * random.nextFloat()
            val y = ((h * random.nextFloat()) + phase * h * .12f) % h
            drawCircle(
                color = t.rc1.copy(alpha = .10f + .10f * random.nextFloat()),
                radius = (.7f + random.nextFloat() * 1.4f).dp.toPx(),
                center = Offset(x, y),
            )
        }
    }
}

@Composable
private fun OledGlow(modifier: Modifier) {
    val t = LocalTints.current
    val infinite = rememberInfiniteTransition(label = "oledPage")
    val orbit by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            tween(11_000, easing = FastOutSlowInEasing),
            RepeatMode.Reverse,
        ),
        label = "oledOrbit",
    )
    val sweep by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            tween(7_000, easing = LinearEasing),
            RepeatMode.Restart,
        ),
        label = "oledSweep",
    )
    val pulse by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            tween(2_600, easing = FastOutSlowInEasing),
            RepeatMode.Reverse,
        ),
        label = "oledPulse",
    )
    Canvas(modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val angle = orbit * 6.283f
        val center = Offset(
            w * (.5f + .3f * cos(angle)),
            h * (.46f + .22f * sin(angle)),
        )
        val radius = w * (.5f + .06f * pulse)
        drawCircle(
            brush = Brush.radialGradient(
                colorStops = arrayOf(
                    0f to t.rc1.copy(alpha = .13f),
                    .42f to t.rc2.copy(alpha = .06f),
                    1f to Color.Transparent,
                ),
                center = center,
                radius = radius,
            ),
            radius = radius,
            center = center,
        )
        repeat(3) { index ->
            drawCircle(
                color = t.rc1.copy(alpha = .10f - index * .025f),
                radius = w * (.24f + index * .08f) + pulse * 6f,
                center = center,
                style = Stroke(width = 1.4f),
            )
        }

        // Scanlines discretas.
        var y = 0f
        val step = 4.dp.toPx()
        while (y < h) {
            drawLine(Color.White.copy(alpha = .022f), Offset(0f, y), Offset(w, y), 1f)
            y += step
        }

        // Faixa de glitch que percorre a página.
        val glitchY = h * sweep
        drawRect(
            brush = Brush.verticalGradient(
                listOf(Color.Transparent, t.rc2.copy(alpha = .10f), Color.Transparent),
                startY = glitchY - 26f,
                endY = glitchY + 26f,
            ),
            topLeft = Offset(0f, glitchY - 26f),
            size = Size(w, 52f),
        )

        drawRect(
            brush = Brush.radialGradient(
                colorStops = arrayOf(
                    0f to Color.Transparent,
                    .6f to Color.Transparent,
                    1f to Color.Black.copy(alpha = .45f),
                ),
                center = Offset(w / 2, h / 2),
                radius = max(w, h) * .72f,
            ),
        )
    }
}

@Composable
private fun RisoPaper(modifier: Modifier) {
    val t = LocalTints.current
    val infinite = rememberInfiniteTransition(label = "risoPage")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            tween(10_000, easing = LinearEasing),
            RepeatMode.Restart,
        ),
        label = "risoPhase",
    )
    Canvas(modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        // Retícula de risograph.
        val step = 7.dp.toPx()
        val dot = t.ink.copy(alpha = .045f)
        var y = step / 2
        while (y < h) {
            var x = step / 2
            while (x < w) {
                drawCircle(dot, .8.dp.toPx(), Offset(x, y))
                x += step
            }
            y += step
        }

        // Barras de cor e deslocamento de impressão.
        val bar = 3.dp.toPx()
        drawRect(
            brush = Brush.horizontalGradient(listOf(t.rc1.copy(alpha = .60f), t.rc2.copy(alpha = .60f), t.b3.copy(alpha = .55f))),
            size = Size(w, bar),
        )
        drawRect(
            brush = Brush.horizontalGradient(listOf(t.rc2.copy(alpha = .55f), t.rc1.copy(alpha = .55f))),
            topLeft = Offset(0f, h - bar),
            size = Size(w, bar),
        )
        val inset = 5.dp.toPx()
        drawRect(
            color = t.rc1.copy(alpha = .18f),
            topLeft = Offset(inset, inset),
            size = Size(w - inset * 2, h - inset * 2),
            style = Stroke(width = 1.5f),
        )
        drawRect(
            color = t.rc2.copy(alpha = .14f),
            topLeft = Offset(inset * 2, inset * 2),
            size = Size(w - inset * 4, h - inset * 4),
            style = Stroke(width = 1f),
        )

        val bandX = (phase * 1.4f - .2f) * w
        drawRect(
            brush = Brush.linearGradient(
                listOf(Color.Transparent, t.rc1.copy(alpha = .07f), Color.Transparent),
                start = Offset(bandX - 130f, 0f),
                end = Offset(bandX + 130f, h),
            ),
            topLeft = Offset(bandX - 130f, 0f),
            size = Size(260f, h),
        )
    }
}
