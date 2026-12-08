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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import app.estante.reader.ui.theme.LocalTints

internal data class CurlFold(
    val foldX: Float,
    val foldY: Float,
    val controlX: Float,
    val controlY: Float,
    val backX: Float,
    val backY: Float,
)

internal fun curlFold(width: Float, height: Float, progress: Float): CurlFold {
    val p = progress.coerceIn(0f, 1f)
    val fx = width * (1f - p)
    val fy = height * (1f - p)
    return CurlFold(
        foldX = fx,
        foldY = fy,
        controlX = (fx + width) / 2f + width * .06f * p,
        controlY = (fy + height) / 2f - height * .06f * p,
        backX = width - width * p * .92f,
        backY = height - height * p * .92f,
    )
}

internal fun curlRevealPath(path: Path, f: CurlFold, width: Float, height: Float): Path = path.apply {
    rewind()
    moveTo(f.foldX, height)
    quadraticTo(f.controlX, f.controlY, width, f.foldY)
    lineTo(width, height)
    close()
}

internal fun curlFlapPath(path: Path, f: CurlFold, width: Float, height: Float): Path = path.apply {
    rewind()
    moveTo(f.foldX, height)
    quadraticTo(f.controlX, f.controlY, width, f.foldY)
    lineTo(f.backX, f.backY)
    close()
}

/**
 * Sobreposição do canto dobrado. A página atual continua no pager por baixo;
 * aqui desenhamos a próxima página na região revelada (com fundo opaco), o
 * verso do papel que cobre a dobra e o fade final. `progress` é lido só no
 * desenho para não recompor a página.
 */
@Composable
fun PageCurl(
    progress: () -> Float,
    modifier: Modifier = Modifier,
    next: @Composable () -> Unit,
) {
    val t = LocalTints.current
    val reveal = remember { Path() }
    val flap = remember { Path() }
    val foldPath = remember { Path() }
    Box(modifier.fillMaxSize()) {
        Box(
            Modifier
                .fillMaxSize()
                .drawWithContent {
                    val f = curlFold(size.width, size.height, progress())
                    clipPath(curlRevealPath(reveal, f, size.width, size.height)) {
                        drawRect(t.bg)
                        this@drawWithContent.drawContent()
                    }
                },
        ) { next() }

        Canvas(Modifier.fillMaxSize()) {
            val p = progress()
            val w = size.width
            val h = size.height
            val f = curlFold(w, h, p)
            if (f.foldX >= w - .5f) return@Canvas

            val fold = foldPath.apply {
                rewind()
                moveTo(f.foldX, h)
                quadraticTo(f.controlX, f.controlY, w, f.foldY)
            }
            drawPath(fold, Color.Black.copy(alpha = .18f * p), style = Stroke(width = 18.dp.toPx()))
            drawPath(fold, Color.Black.copy(alpha = .10f * p), style = Stroke(width = 34.dp.toPx()))
            curlFlapPath(flap, f, w, h)
            drawPath(
                flap,
                Brush.linearGradient(
                    colors = listOf(
                        t.bg,
                        t.card.copy(alpha = 1f),
                        t.bg,
                    ),
                    start = Offset(f.foldX, h),
                    end = Offset(f.backX, f.backY),
                ),
            )
            drawPath(fold, Color.White.copy(alpha = .22f * p), style = Stroke(width = 1.2f))
            drawPath(fold, t.ink.copy(alpha = .12f * p), style = Stroke(width = 2.2f))
        }

        Box(
            Modifier
                .fillMaxSize()
                .graphicsLayer {
                    alpha = ((progress() - .86f) / .14f).coerceIn(0f, 1f)
                },
        ) { next() }
    }
}
