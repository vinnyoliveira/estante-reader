package app.estante.reader.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import app.estante.reader.ui.theme.LocalTints
import kotlinx.coroutines.delay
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
    Canvas(modifier.fillMaxSize()) {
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
    }
}

@Composable
private fun ParchmentWear(chapter: Int, page: Int, modifier: Modifier) {
    val kind = (((chapter * 17 + page * 11) % 7) + 7) % 7
    if (kind != 0) {
        Canvas(modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val random = java.util.Random(chapter * 7_919L + page * 104_729L + 17L)
            when (kind) {
                1 -> {
                    repeat(26) {
                        drawCircle(
                            color = Color(0x247A4E24),
                            radius = (.7f + random.nextFloat() * 1.9f).dp.toPx(),
                            center = Offset(w * random.nextFloat(), h * random.nextFloat()),
                        )
                    }
                    drawLine(Color(0x146B4A24), Offset(w * .62f, 0f), Offset(w * .57f, h), strokeWidth = 1.1f)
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
                3 -> {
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
                    repeat(14) {
                        drawCircle(
                            color = Color(0x1C5A3616),
                            radius = (.6f + random.nextFloat() * 1.3f).dp.toPx(),
                            center = Offset(w * random.nextFloat(), h * random.nextFloat()),
                        )
                    }
                }
                4 -> {
                    val cx = w * (.2f + random.nextFloat() * .6f)
                    val cy = h * (.2f + random.nextFloat() * .6f)
                    val ring = (18 + random.nextFloat() * 28).dp.toPx()
                    drawCircle(Color(0x1C6B4A24), ring, Offset(cx, cy), style = Stroke(width = 2.2f))
                    drawCircle(Color(0x126B4A24), ring * .82f, Offset(cx, cy), style = Stroke(width = 5f))
                    drawCircle(
                        color = Color(0x0E6B4A24),
                        radius = ring * .7f,
                        center = Offset(cx + ring * .12f, cy - ring * .08f),
                    )
                }
                5 -> {
                    val cx = w * (.18f + random.nextFloat() * .64f)
                    val cy = h * (.18f + random.nextFloat() * .64f)
                    val radius = (8 + random.nextFloat() * 16).dp.toPx()
                    val tear = Path().apply {
                        moveTo(cx + radius * .45f, cy)
                        var angle = 0.2f
                        while (angle < 6.1f) {
                            val r = radius * (.55f + random.nextFloat() * .75f)
                            lineTo(cx + cos(angle) * r, cy + sin(angle) * r)
                            angle += .55f
                        }
                        close()
                    }
                    drawPath(tear, Color(0x3A3A2A18))
                    drawPath(tear, Color(0x266B4A24), style = Stroke(width = 1.2f))
                    repeat(8) {
                        drawCircle(
                            color = Color(0x1E5A3A1C),
                            radius = (.5f + random.nextFloat() * 1.1f).dp.toPx(),
                            center = Offset(cx + (random.nextFloat() - .5f) * radius * 2.4f, cy + (random.nextFloat() - .5f) * radius * 2.4f),
                        )
                    }
                }
                else -> {
                    val cx = w * (.2f + random.nextFloat() * .6f)
                    val cy = h * (.2f + random.nextFloat() * .6f)
                    repeat(5) {
                        drawCircle(
                            color = Color(0x1C3A2A18),
                            radius = (2 + random.nextFloat() * 7).dp.toPx(),
                            center = Offset(cx + (random.nextFloat() - .5f) * 18.dp.toPx(), cy + (random.nextFloat() - .5f) * 18.dp.toPx()),
                        )
                    }
                    drawLine(
                        color = Color(0x1A5A3A1C),
                        start = Offset(w * .05f, h * .16f),
                        end = Offset(w * .16f, h * .2f),
                        strokeWidth = 1.4f,
                    )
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
    ParchmentMite(chapter, page, modifier)
}

@Composable
private fun ParchmentMite(chapter: Int, page: Int, modifier: Modifier) {
    var path by remember(chapter, page) { mutableStateOf<MitePath?>(null) }
    val progress = remember(chapter, page) { Animatable(0f) }
    LaunchedEffect(chapter, page) {
        val random = java.util.Random()
        var first = true
        while (true) {
            delay(if (first) 12_000L + random.nextInt(18_000) else 60_000L + random.nextInt(15 * 60_000))
            first = false
            if (random.nextInt(3) != 0) continue
            val x1 = .08f + random.nextFloat() * .84f
            val y1 = .08f + random.nextFloat() * .84f
            path = MitePath(
                x1 = x1,
                y1 = y1,
                x2 = (x1 + (random.nextFloat() - .5f) * .3f).coerceIn(.05f, .95f),
                y2 = (y1 + (random.nextFloat() - .5f) * .3f).coerceIn(.05f, .95f),
            )
            progress.snapTo(0f)
            progress.animateTo(1f, tween(6_000 + random.nextInt(5_000), easing = LinearEasing))
            path = null
        }
    }
    val current = path ?: return
    Canvas(modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val t = progress.value
        val x = w * (current.x1 + (current.x2 - current.x1) * t)
        val y = h * (current.y1 + (current.y2 - current.y1) * t)
        val body = Color(0xDD3A2A18)
        val leg = Color(0xAA3A2A18)
        drawOval(body, topLeft = Offset(x - 1.7.dp.toPx(), y - 1.1.dp.toPx()), size = Size(3.4.dp.toPx(), 2.2.dp.toPx()))
        for (i in -1..1) {
            drawLine(leg, Offset(x + i * 1.1.dp.toPx(), y), Offset(x + i * 1.8.dp.toPx(), y + 2.1.dp.toPx()), strokeWidth = .4.dp.toPx())
            drawLine(leg, Offset(x + i * 1.1.dp.toPx(), y), Offset(x + i * 1.8.dp.toPx(), y - 2.1.dp.toPx()), strokeWidth = .4.dp.toPx())
        }
        drawLine(leg, Offset(x - .8.dp.toPx(), y - 1.dp.toPx()), Offset(x - 2.4.dp.toPx(), y - 2.2.dp.toPx()), strokeWidth = .35.dp.toPx())
        drawLine(leg, Offset(x + .8.dp.toPx(), y - 1.dp.toPx()), Offset(x + 2.4.dp.toPx(), y - 2.2.dp.toPx()), strokeWidth = .35.dp.toPx())
    }
}

private data class MitePath(val x1: Float, val y1: Float, val x2: Float, val y2: Float)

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
        val warm = Offset(w * (.20f + .04f * phase), h * .12f)
        val warmRadius = w * .62f
        drawCircle(
            brush = Brush.radialGradient(
                listOf(t.enC1.copy(alpha = .18f), Color.Transparent),
                center = warm,
                radius = warmRadius,
            ),
            radius = warmRadius,
            center = warm,
        )
        val cool = Offset(w * (.88f - .04f * phase), h * .9f)
        drawCircle(
            brush = Brush.radialGradient(
                listOf(t.enC2.copy(alpha = .10f), Color.Transparent),
                center = cool,
                radius = w * .55f,
            ),
            radius = w * .55f,
            center = cool,
        )

        // Filtro noturno: reduz o azul e deixa a Aurora como modo antifadiga.
        drawRect(
            brush = Brush.verticalGradient(
                listOf(Color(0x268A5A20), Color(0x349A6424), Color(0x268A5A20)),
            ),
        )
        val wave = Offset(w * .5f, h * (.5f + .04f * phase))
        val waveRadius = w * .9f
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color(0x128A5A20), Color.Transparent),
                center = wave,
                radius = waveRadius,
            ),
            radius = waveRadius,
            center = wave,
        )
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
            tween(30_000, easing = LinearEasing),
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

        repeat(22) {
            val random = java.util.Random(it * 3_571L + 9L)
            val offset = random.nextFloat()
            val progress = (phase + offset) % 1f
            val fade = sin(progress * Math.PI).toFloat().coerceIn(0f, 1f)
            val x = w * (.06f + random.nextFloat() * .88f) + sin(progress * 6.28f) * w * .01f
            val y = h * (.12f + progress * .8f)
            drawCircle(
                color = t.rc1.copy(alpha = .22f * fade),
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
    }
}
