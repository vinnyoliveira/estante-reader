package app.estante.reader.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.estante.reader.model.Book
import app.estante.reader.ui.theme.LocalTints
import app.estante.reader.ui.theme.NewsreaderFamily
import kotlinx.coroutines.delay
import kotlin.math.abs

@Composable
fun EnergyBackground(modifier: Modifier = Modifier) {
    val t = LocalTints.current
    val infinite = rememberInfiniteTransition(label = "energy")
    val drift by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            tween(t.enDurationMs, easing = FastOutSlowInEasing),
            RepeatMode.Reverse,
        ),
        label = "drift",
    )
    val spin by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            tween((t.enDurationMs * 1.7f).toInt(), easing = LinearEasing),
        ),
        label = "spin",
    )
    Canvas(modifier.fillMaxSize()) {
        val cx = size.width * t.enX
        val cy = size.height * (if (t.enY < 0f) 1f + t.enY else t.enY)
        val radius = t.enW.dp.toPx() * (0.9f + drift * 0.16f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(t.enG1, Color.Transparent),
                center = Offset(cx, cy),
                radius = radius,
            ),
            radius = radius,
            center = Offset(cx, cy),
        )
        val r2 = radius * 0.72f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(t.enG2, Color.Transparent),
                center = Offset(size.width * 0.28f, size.height),
                radius = r2,
            ),
            radius = r2,
            center = Offset(size.width * 0.28f, size.height),
        )
        if (t.enRing > 0f) {
            val stroke = 1.4.dp.toPx()
            drawArc(
                brush = Brush.sweepGradient(
                    colors = listOf(
                        Color.Transparent,
                        t.enC1.copy(alpha = t.enRing),
                        t.enC2.copy(alpha = t.enRing),
                        Color.Transparent,
                    ),
                ),
                startAngle = spin,
                sweepAngle = 290f,
                useCenter = false,
                topLeft = Offset(size.width * 0.18f, size.height * 0.06f),
                size = Size(size.width * 0.64f, size.height * 0.64f),
                style = Stroke(width = stroke),
            )
        }
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    corner: Dp = 24.dp,
    color: Color = LocalTints.current.card,
    content: @Composable BoxScope.() -> Unit,
) {
    val t = LocalTints.current
    val shape = RoundedCornerShape(corner)
    Box(
        modifier = modifier
            .shadow(14.dp, shape, ambientColor = t.shadow, spotColor = t.shadow)
            .clip(shape)
            .background(color)
            .border(1.dp, t.glassLine, shape),
        content = content,
    )
}

@Composable
fun Modifier.pressable(enabled: Boolean = true, onClick: () -> Unit): Modifier {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.95f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 800f),
        label = "press",
    )
    return this
        .graphicsLayer { scaleX = scale; scaleY = scale; alpha = if (enabled) 1f else 0.45f }
        .clickable(interactionSource = source, indication = null, enabled = enabled, onClick = onClick)
}

@Composable
fun GradientText(
    text: String,
    modifier: Modifier = Modifier,
    style: androidx.compose.ui.text.TextStyle = MaterialTheme.typography.headlineLarge,
    colors: List<Color> = LocalTints.current.pop,
) {
    Text(
        text = text,
        modifier = modifier,
        style = style.copy(
            brush = Brush.linearGradient(colors, start = Offset.Zero, end = Offset(600f, 600f)),
        ),
    )
}

@Composable
fun GradientDot(modifier: Modifier = Modifier, size: Dp = 10.dp) {
    val t = LocalTints.current
    Box(
        modifier
            .size(size)
            .clip(CircleShape)
            .background(Brush.linearGradient(t.pop)),
    )
}

@Composable
fun ProgressRing(
    progress: Float,
    modifier: Modifier = Modifier,
    size: Dp = 62.dp,
    stroke: Dp = 5.dp,
    colors: List<Color> = LocalTints.current.pop,
    track: Color = LocalTints.current.line,
    content: @Composable BoxScope.() -> Unit = {},
) {
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val sw = stroke.toPx()
            drawCircle(color = track, style = Stroke(width = sw))
            drawArc(
                brush = Brush.sweepGradient(colors),
                startAngle = -90f,
                sweepAngle = 360f * progress.coerceIn(0f, 1f),
                useCenter = false,
                topLeft = Offset(sw / 2, sw / 2),
                size = Size(this.size.width - sw, this.size.height - sw),
                style = Stroke(width = sw, cap = StrokeCap.Round),
            )
        }
        content()
    }
}

@Composable
fun BookCover(
    book: Book,
    modifier: Modifier = Modifier,
    width: Dp = 96.dp,
    height: Dp = 134.dp,
    radius: Dp = 13.dp,
    showTitle: Boolean = true,
) {
    val shape = RoundedCornerShape(topStart = 5.dp, bottomStart = 5.dp, topEnd = radius, bottomEnd = radius)
    val bitmap = remember(book.coverPath) {
        book.coverPath?.let { path ->
            runCatching { android.graphics.BitmapFactory.decodeFile(path)?.asImageBitmap() }.getOrNull()
        }
    }
    val t = LocalTints.current
    Box(
        modifier
            .size(width, height)
            .shadow(12.dp, shape, ambientColor = t.shadow, spotColor = t.shadow)
            .clip(shape)
            .background(Brush.linearGradient(listOf(Color(book.c1), Color(book.c2)))),
    ) {
        if (bitmap != null) {
            androidx.compose.foundation.Image(
                bitmap = bitmap,
                contentDescription = book.title,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
        } else {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(Color.White.copy(alpha = .18f), Color.Transparent),
                            center = Offset(width.value * 2.2f, height.value * .4f),
                            radius = width.value * 3.4f,
                        ),
                    ),
            )
            if (showTitle) {
                Column(
                    Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = 9.dp, end = 8.dp, bottom = 10.dp),
                ) {
                    Text(
                        text = book.title,
                        color = Color.White.copy(alpha = .94f),
                        fontFamily = NewsreaderFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 11.sp,
                        lineHeight = 12.5.sp,
                        maxLines = 4,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = book.author,
                        color = Color.White.copy(alpha = .62f),
                        fontSize = 8.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
        // Lombada
        Box(
            Modifier
                .fillMaxHeight()
                .width(2.dp)
                .background(Color.Black.copy(alpha = .12f)),
        )
    }
}

@Composable
fun StatPill(text: String, modifier: Modifier = Modifier, icon: ImageVector? = null) {
    val t = LocalTints.current
    Row(
        modifier
            .clip(RoundedCornerShape(18.dp))
            .background(t.card)
            .border(1.dp, t.glassLine, RoundedCornerShape(18.dp))
            .padding(horizontal = 11.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (icon != null) {
            Icon(icon, null, tint = t.rc1, modifier = Modifier.size(16.dp))
        }
        Text(text, color = t.ink2, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun MarqueeTicker(items: List<String>, modifier: Modifier = Modifier) {
    val t = LocalTints.current
    val infinite = rememberInfiniteTransition(label = "ticker")
    val shift by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            tween(20000, easing = LinearEasing),
            RepeatMode.Restart,
        ),
        label = "tickerShift",
    )
    Row(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(t.card2)
            .border(1.dp, t.line, RoundedCornerShape(12.dp))
            .clipToBounds()
            .padding(vertical = 9.dp),
    ) {
        Row(
            Modifier
                .graphicsLayer { translationX = -shift * 900f }
                .padding(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(26.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            repeat(3) {
                items.forEach { item ->
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        GradientDot(size = 6.dp)
                        Text(item, color = t.ink2, fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyNote(text: String, modifier: Modifier = Modifier) {
    val t = LocalTints.current
    Text(
        text = text,
        modifier = modifier.fillMaxWidth().padding(vertical = 22.dp),
        color = t.ink3,
        fontSize = 12.sp,
        textAlign = TextAlign.Center,
    )
}

fun shorten(text: String, max: Int): String =
    if (text.length <= max) text else text.take(max).trimEnd() + "…"

fun approxWidthPx(density: androidx.compose.ui.unit.Density, dp: Dp): Int = with(density) { dp.roundToPx() }

fun contrastLuminance(color: Color): Float = 0.2126f * color.red + 0.7152f * color.green + 0.0722f * color.blue

fun isDark(color: Color): Boolean = contrastLuminance(color) < .5f

fun daysBetween(a: Long, b: Long): Long = abs(a - b)

@Composable
fun rememberDensity(): androidx.compose.ui.unit.Density = LocalDensity.current
