package app.estante.reader.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import app.estante.reader.ui.theme.LocalTints
import kotlin.math.atan2
import kotlin.math.min

/**
 * Dobra de canto fisicamente correta: a dobra e a mediatriz entre o canto
 * original (w,h) e o canto arrastado (target). A parte dobrada da pagina e o
 * triangulo entre a dobra e o canto; o verso e essa mesma area espelhada.
 */
internal data class CurlFold(
    val width: Float,
    val height: Float,
    val targetX: Float,
    val targetY: Float,
    val edgeAX: Float,
    val edgeAY: Float,
    val edgeBX: Float,
    val edgeBY: Float,
) {
    val cornerX: Float get() = width
    val cornerY: Float get() = height
    val active: Boolean get() = targetX < width - .5f || targetY < height - .5f
    val angleDeg: Float
        get() = Math.toDegrees(
            atan2((edgeAY - edgeBY).toDouble(), (edgeAX - edgeBX).toDouble()),
        ).toFloat()
    val creaseMidX: Float get() = (edgeAX + edgeBX) / 2f
    val creaseMidY: Float get() = (edgeAY + edgeBY) / 2f
}

/**
 * Quanto o canto pode andar para a esquerda sem a dobra sair pela borda
 * superior. Em telas largas (paisagem/tablet) o alcance encolhe; no telefone
 * fica nos 88% de sempre.
 */
internal fun curlReach(width: Float, height: Float): Float =
    if (width <= 0f || height <= 0f) .88f else min(.88f, .50f * height / width)

internal fun curlFold(width: Float, height: Float, progress: Float): CurlFold {
    val p = progress.coerceIn(0f, 1f)
    val reach = curlReach(width, height)
    val targetX = width - p * width * reach
    val targetY = height - p * height * .14f
    if (p < .001f) {
        return CurlFold(width, height, width, height, width, height, width, height)
    }
    val nx = width - targetX
    val ny = height - targetY
    if (nx <= .001f || ny <= .001f) {
        return CurlFold(width, height, targetX, targetY, width, height, width, height)
    }
    // Mediatriz: n . (X - M) = 0. Corta a borda direita (x = w) e a base (y = h).
    val mx = (width + targetX) / 2f
    val my = (height + targetY) / 2f
    val ay = (my - (nx * nx) / (2f * ny)).coerceIn(0f, height)
    val bx = (mx - (ny * ny) / (2f * nx)).coerceIn(0f, width)
    return CurlFold(width, height, targetX, targetY, width, ay, bx, height)
}

/** Triangulo que foi levantado: dobra + canto original. */
internal fun cornerPath(path: Path, f: CurlFold): Path = path.apply {
    rewind()
    moveTo(f.edgeAX, f.edgeAY)
    lineTo(f.edgeBX, f.edgeBY)
    lineTo(f.cornerX, f.cornerY)
    close()
}

/** Triangulo do verso: dobra + canto arrastado. */
internal fun flapPath(path: Path, f: CurlFold): Path = path.apply {
    rewind()
    moveTo(f.edgeAX, f.edgeAY)
    lineTo(f.edgeBX, f.edgeBY)
    lineTo(f.targetX, f.targetY)
    close()
}

/**
 * Sobreposicao do canto dobrado. A pagina atual continua no pager por baixo;
 * aqui desenhamos a proxima pagina na area levantada e o verso espelhado da
 * pagina atual, com sombra na dobra e brilho na borda do papel.
 */
@Composable
fun PageCurl(
    progress: () -> Float,
    modifier: Modifier = Modifier,
    current: @Composable () -> Unit,
    next: @Composable () -> Unit,
) {
    val t = LocalTints.current
    val revealNext = remember { Path() }
    val revealBack = remember { Path() }
    val revealShadow = remember { Path() }
    val flap = remember { Path() }
    val crease = remember { Path() }
    Box(modifier.fillMaxSize().clearAndSetSemantics {}) {
        Box(
            Modifier
                .fillMaxSize()
                .drawWithContent {
                    val f = curlFold(size.width, size.height, progress())
                    if (!f.active) return@drawWithContent
                    clipPath(cornerPath(revealNext, f)) {
                        drawRect(t.bg)
                        this@drawWithContent.drawContent()
                    }
                },
        ) { next() }

        // Sombra da dobra projetada na pagina de tras.
        Canvas(Modifier.fillMaxSize()) {
            val f = curlFold(size.width, size.height, progress())
            if (!f.active) return@Canvas
            cornerPath(revealShadow, f)
            clipPath(revealShadow) {
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(Color.Black.copy(alpha = .34f), Color.Transparent),
                        start = Offset(f.creaseMidX, f.creaseMidY),
                        end = Offset(f.cornerX, f.cornerY),
                    ),
                    topLeft = Offset.Zero,
                    size = size,
                )
            }
        }

        // Verso: pagina atual recortada no triangulo dobrado e refletida na dobra.
        Box(
            Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val f = curlFold(size.width, size.height, progress())
                    transformOrigin = TransformOrigin(
                        (f.edgeAX / size.width).coerceIn(0f, 1f),
                        (f.edgeAY / size.height).coerceIn(0f, 1f),
                    )
                    rotationZ = f.angleDeg
                },
        ) {
            Box(
                Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val f = curlFold(size.width, size.height, progress())
                        transformOrigin = TransformOrigin(
                            (f.edgeAX / size.width).coerceIn(0f, 1f),
                            (f.edgeAY / size.height).coerceIn(0f, 1f),
                        )
                        scaleY = -1f
                    },
            ) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            val f = curlFold(size.width, size.height, progress())
                            transformOrigin = TransformOrigin(
                                (f.edgeAX / size.width).coerceIn(0f, 1f),
                                (f.edgeAY / size.height).coerceIn(0f, 1f),
                            )
                            rotationZ = -f.angleDeg
                        },
                ) {
                    Box(
                        Modifier
                            .fillMaxSize()
                            .drawWithContent {
                                val f = curlFold(size.width, size.height, progress())
                                if (!f.active) return@drawWithContent
                                clipPath(cornerPath(revealBack, f)) {
                                    drawRect(t.bg)
                                    this@drawWithContent.drawContent()
                                }
                            },
                    ) { current() }
                }
            }
        }

        Canvas(Modifier.fillMaxSize()) {
            val f = curlFold(size.width, size.height, progress())
            if (!f.active) return@Canvas
            flapPath(flap, f)
            drawPath(
                path = flap,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = .10f),
                        Color.Black.copy(alpha = .30f),
                    ),
                    start = Offset(f.creaseMidX, f.creaseMidY),
                    end = Offset(f.targetX, f.targetY),
                ),
            )
            crease.rewind()
            crease.moveTo(f.edgeAX, f.edgeAY)
            crease.lineTo(f.edgeBX, f.edgeBY)
            drawPath(crease, Color.Black.copy(alpha = .22f), style = Stroke(width = 5.dp.toPx()))
            drawPath(crease, Color.White.copy(alpha = .30f), style = Stroke(width = 1.2.dp.toPx()))
            drawLine(
                color = t.ink.copy(alpha = .10f),
                start = Offset(f.edgeAX, f.edgeAY),
                end = Offset(f.targetX, f.targetY),
                strokeWidth = 1.dp.toPx(),
            )
            drawLine(
                color = t.ink.copy(alpha = .10f),
                start = Offset(f.edgeBX, f.edgeBY),
                end = Offset(f.targetX, f.targetY),
                strokeWidth = 1.dp.toPx(),
            )
        }
    }
}
