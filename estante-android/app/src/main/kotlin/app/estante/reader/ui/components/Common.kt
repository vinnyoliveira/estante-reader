package app.estante.reader.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocalFireDepartment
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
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
import app.estante.reader.ui.theme.Tints
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun EnergyBackground(modifier: Modifier = Modifier, dim: Float = 1f) {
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
    val random = remember { java.util.Random(19) }
    val orbs = remember {
        List(4) { Triple(random.nextFloat(), random.nextFloat(), 18f + random.nextFloat() * 22f) }
    }
    Canvas(modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val blobW = t.enW.dp.toPx()
        val blobH = t.enH.dp.toPx()
        val dx = 24.dp.toPx() * drift
        val dy = -18.dp.toPx() * drift
        val grow = 1f + 0.12f * drift
        val ringCenter = Offset(w * t.enX, h * t.enY)

        val r1 = blobW * 0.50f * grow
        val c1 = Offset(w * t.enX + dx, h * t.enY + dy)
        drawCircle(
            brush = Brush.radialGradient(
                colorStops = arrayOf(
                    0f to t.enC1.copy(alpha = t.enOpacity * dim),
                    0.68f to Color.Transparent,
                ),
                center = c1,
                radius = r1,
            ),
            radius = r1,
            center = c1,
        )

        val r2 = blobW * 0.36f * grow
        val c2 = Offset(w * t.enX + dx, h + blobH * 0.06f + dy)
        drawCircle(
            brush = Brush.radialGradient(
                colorStops = arrayOf(
                    0f to t.enC2.copy(alpha = t.enOpacity * dim),
                    0.68f to Color.Transparent,
                ),
                center = c2,
                radius = r2,
            ),
            radius = r2,
            center = c2,
        )

        // Terceira cor de energia: o encontro das duas primeiras (1 + 1 = 3).
        val r3 = blobW * 0.42f * grow
        val c3 = Offset(w * (1f - t.enX) + dx * .6f, h * .18f + dy)
        drawCircle(
            brush = Brush.radialGradient(
                colorStops = arrayOf(
                    0f to t.b2.copy(alpha = .14f * dim),
                    0.72f to Color.Transparent,
                ),
                center = c3,
                radius = r3,
            ),
            radius = r3,
            center = c3,
        )

        if (t.enRing > 0f) {
            val ringRadius = blobW * 0.29f
            rotate(spin, ringCenter) {
                drawCircle(
                    brush = Brush.sweepGradient(
                        listOf(
                            Color.Transparent,
                            t.enC1.copy(alpha = t.enRing * dim),
                            t.enC2.copy(alpha = t.enRing * dim),
                            Color.Transparent,
                        ),
                        center = ringCenter,
                    ),
                    radius = ringRadius,
                    center = ringCenter,
                    style = Stroke(width = blobW * 0.02f),
                )
            }
        }
        orbs.forEachIndexed { index, orb ->
            val angle = Math.toRadians((spin + index * 87f + orb.third * 3f).toDouble())
            val x = (orb.first + 0.05f * kotlin.math.sin(angle).toFloat()) * w
            val y = (orb.second + 0.05f * kotlin.math.cos(angle).toFloat()) * h
            val radius = orb.third.dp.toPx()
            drawCircle(
                brush = Brush.radialGradient(
                    colorStops = arrayOf(
                        0f to t.enC1.copy(alpha = .12f * dim),
                        .7f to Color.Transparent,
                    ),
                    center = Offset(x, y),
                    radius = radius,
                ),
                radius = radius,
                center = Offset(x, y),
            )
        }
    }
}

@Composable
fun CalmPulse(modifier: Modifier = Modifier) {
    val t = LocalTints.current
    val infinite = rememberInfiniteTransition(label = "calmPulse")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            tween(2400, easing = FastOutSlowInEasing),
            RepeatMode.Reverse,
        ),
        label = "calmPulsePhase",
    )
    Canvas(modifier.fillMaxWidth().height(4.dp)) {
        val w = size.width
        val x = w * (-.4f + 1.8f * phase)
        drawRoundRect(
            brush = Brush.linearGradient(
                listOf(
                    Color.Transparent,
                    t.rc1.copy(alpha = .85f),
                    t.rc2.copy(alpha = .85f),
                    Color.Transparent,
                ),
                start = Offset(x - w * .35f, 0f),
                end = Offset(x + w * .35f, 0f),
            ),
            size = size,
            cornerRadius = CornerRadius(size.height / 2f, size.height / 2f),
        )
    }
}

@Composable
fun FlickerFire(modifier: Modifier = Modifier, tint: Color = Color(0xFFFF8C28)) {    val t = LocalTints.current
    val duration = if (t.hardShadow) 1100 else 1800
    val infinite = rememberInfiniteTransition(label = "fire")
    val scale by infinite.animateFloat(
        initialValue = 1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            keyframes {
                durationMillis = duration
                1f at 0
                1.14f at (duration * .22f).toInt()
                0.94f at (duration * .44f).toInt()
                1.09f at (duration * .66f).toInt()
                0.98f at (duration * .84f).toInt()
                1f at duration
            },
            RepeatMode.Restart,
        ),
        label = "fireScale",
    )
    val rotation by infinite.animateFloat(
        initialValue = -3f,
        targetValue = -3f,
        animationSpec = infiniteRepeatable(
            keyframes {
                durationMillis = duration
                -3f at 0
                3f at (duration * .22f).toInt()
                -4f at (duration * .44f).toInt()
                2f at (duration * .66f).toInt()
                -1f at (duration * .84f).toInt()
                -3f at duration
            },
            RepeatMode.Restart,
        ),
        label = "fireRotation",
    )
    val flameObject = t.streak == "torch" || t.streak == "candle" || t.streak == "lighter"
    Canvas(
        modifier.graphicsLayer {
            scaleX = scale
            scaleY = scale
            rotationZ = if (flameObject) rotation else rotation * .35f
        },
    ) {
        val w = size.width
        val h = size.height
        when (t.streak) {
            "bulb" -> {
                drawCircle(
                    color = tint.copy(alpha = .22f),
                    radius = w * .46f,
                    center = Offset(w * .5f, h * .42f),
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(Color.White, tint.copy(alpha = .92f)),
                        center = Offset(w * .44f, h * .32f),
                        radius = w * .36f,
                    ),
                    radius = w * .30f,
                    center = Offset(w * .5f, h * .38f),
                )
                drawRoundRect(
                    color = Color(0xFF6E6E78),
                    topLeft = Offset(w * .40f, h * .60f),
                    size = Size(w * .20f, h * .20f),
                    cornerRadius = CornerRadius(w * .04f, w * .04f),
                )
                drawLine(Color(0xFF8E8E98), Offset(w * .41f, h * .74f), Offset(w * .59f, h * .74f), strokeWidth = w * .05f, cap = StrokeCap.Round)
                repeat(4) { index ->
                    val angle = (index * 90f + 45f) * Math.PI.toFloat() / 180f
                    drawLine(
                        color = tint.copy(alpha = .55f),
                        start = Offset(w * .5f + kotlin.math.cos(angle) * w * .36f, h * .38f + kotlin.math.sin(angle) * h * .36f),
                        end = Offset(w * .5f + kotlin.math.cos(angle) * w * .48f, h * .38f + kotlin.math.sin(angle) * h * .48f),
                        strokeWidth = w * .045f,
                        cap = StrokeCap.Round,
                    )
                }
            }
            "candle" -> {
                drawCircle(Color(0x2EFFC46B), w * .4f, Offset(w * .5f, h * .3f))
                drawRoundRect(
                    color = Color(0xFFF4ECD9),
                    topLeft = Offset(w * .39f, h * .42f),
                    size = Size(w * .22f, h * .52f),
                    cornerRadius = CornerRadius(w * .06f, w * .06f),
                )
                drawLine(Color(0xFF7A5A3A), Offset(w * .5f, h * .42f), Offset(w * .5f, h * .31f), strokeWidth = w * .06f, cap = StrokeCap.Round)
                drawFlame(w * .5f, h * .24f, w * .26f, h * .24f, tint)
            }
            "glowstick" -> {
                rotate(-38f, pivot = Offset(w * .5f, h * .5f)) {
                    drawLine(tint.copy(alpha = .28f), Offset(w * .30f, h * .74f), Offset(w * .70f, h * .20f), strokeWidth = w * .32f, cap = StrokeCap.Round)
                    drawLine(tint, Offset(w * .34f, h * .70f), Offset(w * .66f, h * .25f), strokeWidth = w * .18f, cap = StrokeCap.Round)
                    drawLine(Color.White.copy(alpha = .8f), Offset(w * .38f, h * .65f), Offset(w * .62f, h * .30f), strokeWidth = w * .06f, cap = StrokeCap.Round)
                }
            }
            "laser" -> {
                rotate(-38f, pivot = Offset(w * .5f, h * .5f)) {
                    drawLine(tint.copy(alpha = .30f), Offset(w * .34f, h * .80f), Offset(w * .62f, h * .16f), strokeWidth = w * .30f, cap = StrokeCap.Round)
                    drawLine(tint, Offset(w * .37f, h * .74f), Offset(w * .60f, h * .21f), strokeWidth = w * .16f, cap = StrokeCap.Round)
                    drawLine(Color.White, Offset(w * .40f, h * .68f), Offset(w * .57f, h * .28f), strokeWidth = w * .055f, cap = StrokeCap.Round)
                }
                drawRoundRect(
                    color = Color(0xFF3A3A46),
                    topLeft = Offset(w * .38f, h * .72f),
                    size = Size(w * .24f, h * .15f),
                    cornerRadius = CornerRadius(w * .04f, w * .04f),
                )
            }
            "lighter" -> {
                drawCircle(Color(0x30FF9A4A), w * .38f, Offset(w * .5f, h * .28f))
                drawRoundRect(
                    color = Color(0xFF3A3A46),
                    topLeft = Offset(w * .34f, h * .58f),
                    size = Size(w * .32f, h * .36f),
                    cornerRadius = CornerRadius(w * .06f, w * .06f),
                )
                drawRoundRect(
                    color = Color(0xFFB4B4BE),
                    topLeft = Offset(w * .36f, h * .49f),
                    size = Size(w * .28f, h * .11f),
                    cornerRadius = CornerRadius(w * .03f, w * .03f),
                )
                drawCircle(Color(0xFF8A8A96), w * .07f, Offset(w * .62f, h * .49f))
                drawFlame(w * .5f, h * .36f, w * .24f, h * .26f, tint)
            }
            else -> {
                drawLine(
                    color = Color(0xFF6B4A2A),
                    start = Offset(w * .50f, h * .98f),
                    end = Offset(w * .50f, h * .48f),
                    strokeWidth = w * .16f,
                    cap = StrokeCap.Round,
                )
                drawCircle(Color(0x33FF8C28), w * .36f, Offset(w * .50f, h * .30f))
                val flame = androidx.compose.ui.graphics.Path().apply {
                    moveTo(w * .50f, h * .02f)
                    cubicTo(w * .82f, h * .24f, w * .72f, h * .52f, w * .50f, h * .52f)
                    cubicTo(w * .28f, h * .52f, w * .18f, h * .24f, w * .50f, h * .02f)
                    close()
                }
                drawPath(
                    flame,
                    brush = Brush.verticalGradient(
                        listOf(Color(0xFFFFE082), tint, Color(0xFFE5372B)),
                        startY = h * .02f,
                        endY = h * .52f,
                    ),
                )
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawFlame(
    cx: Float,
    cy: Float,
    width: Float,
    height: Float,
    tint: Color,
) {
    val path = androidx.compose.ui.graphics.Path().apply {
        moveTo(cx, cy - height * .5f)
        cubicTo(cx + width * .62f, cy - height * .12f, cx + width * .46f, cy + height * .44f, cx, cy + height * .44f)
        cubicTo(cx - width * .46f, cy + height * .44f, cx - width * .62f, cy - height * .12f, cx, cy - height * .5f)
        close()
    }
    drawPath(
        path,
        brush = Brush.verticalGradient(
            listOf(Color(0xFFFFE082), tint, Color(0xFFE5372B)),
            startY = cy - height * .5f,
            endY = cy + height * .44f,
        ),
    )
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    corner: Dp = 24.dp,
    color: Color = LocalTints.current.card,
    content: @Composable BoxScope.() -> Unit,
) {
    val t = LocalTints.current
    val radius = if (t.hardShadow) 8.dp else corner
    val shape = RoundedCornerShape(radius)
    val borderBrush = if (t.hardShadow) {
        Brush.linearGradient(listOf(t.ink.copy(alpha = .55f), t.ink.copy(alpha = .20f)))
    } else {
        Brush.linearGradient(
            listOf(
                Color.White.copy(alpha = if (t.isLight) .92f else .28f),
                t.rc1.copy(alpha = if (t.isLight) .18f else .26f),
                t.glassLine.copy(alpha = .35f),
            ),
            start = Offset.Zero,
            end = Offset(700f, 700f),
        )
    }
    Box(
        modifier = modifier
            .estanteCardShadow(t, shape, radius)
            .clip(shape)
            .background(color)
            .border(1.dp, borderBrush, shape),
        content = content,
    )
}

fun Modifier.estanteCardShadow(
    t: Tints,
    shape: androidx.compose.ui.graphics.Shape,
    corner: Dp,
    hardOffset: Dp = 6.dp,
): Modifier = if (t.hardShadow) {
    this.drawBehind {
        drawRoundRect(
            color = t.ink,
            topLeft = Offset(hardOffset.toPx(), hardOffset.toPx()),
            size = Size(size.width, size.height),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(corner.toPx()),
        )
        // Cobre a parte da sombra que fica sob o cartão; só a borda deslocada aparece.
        drawRoundRect(
            color = t.bg,
            topLeft = Offset.Zero,
            size = Size(size.width, size.height),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(corner.toPx()),
        )
    }
} else {
    val low = t.shadow.copy(alpha = t.shadow.alpha.coerceAtMost(.14f))
    this.shadow(2.dp, shape, ambientColor = low, spotColor = low)
}

@Composable
fun GrainOverlay(modifier: Modifier = Modifier, strength: Float = .55f) {
    val image = remember {
        val bitmap = android.graphics.Bitmap.createBitmap(128, 128, android.graphics.Bitmap.Config.ARGB_8888)
        val random = java.util.Random(7)
        for (y in 0 until 128) {
            for (x in 0 until 128) {
                val alpha = 8 + random.nextInt(52)
                bitmap.setPixel(x, y, android.graphics.Color.argb(alpha, 58, 42, 24))
            }
        }
        bitmap.asImageBitmap()
    }
    val brush = remember(image) {
        ShaderBrush(ImageShader(image, TileMode.Repeated, TileMode.Repeated))
    }
    Box(
        modifier
            .fillMaxSize()
            .graphicsLayer { alpha = strength }
            .background(brush),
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
            fontFamily = style.fontFamily ?: androidx.compose.material3.LocalTextStyle.current.fontFamily,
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
    showProgress: Boolean = true,
    progress: Float = 0f,
    titleSp: Float = 11f,
) {
    val shape = RoundedCornerShape(topStart = 5.dp, bottomStart = 5.dp, topEnd = radius, bottomEnd = radius)
    val bitmap = remember(book.coverPath) {
        book.coverPath?.let { path ->
            runCatching { android.graphics.BitmapFactory.decodeFile(path)?.asImageBitmap() }.getOrNull()
        }
    }
    val t = LocalTints.current
    val coverCorner = if (t.hardShadow) 3.dp else radius
    val coverShape = if (t.hardShadow) {
        RoundedCornerShape(3.dp)
    } else {
        shape
    }
    Box(
        modifier
            .size(width, height)
            .then(
                if (t.hardShadow) {
                    Modifier.estanteCardShadow(t, coverShape, coverCorner, 5.dp)
                } else {
                    Modifier.shadow(7.dp, coverShape, ambientColor = t.shadow, spotColor = t.shadow)
                },
            )
            .clip(coverShape)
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
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(start = 8.dp, end = 8.dp, bottom = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = book.title,
                        color = Color.White.copy(alpha = .94f),
                        fontFamily = NewsreaderFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = titleSp.sp,
                        lineHeight = (titleSp * 1.15f).sp,
                        maxLines = 4,
                        textAlign = TextAlign.Center,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
        if (showProgress) {
            Box(
                Modifier
                    .align(Alignment.TopStart)
                    .fillMaxWidth(progress.coerceIn(0f, 1f))
                    .height(3.dp)
                    .background(Color.White.copy(alpha = .72f)),
            )
            Text(
                "${(progress * 100).roundToInt()}%",
                color = Color.White.copy(alpha = .85f),
                fontSize = 8.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 8.dp, top = 8.dp),
            )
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
    val tickerDuration = if (t.hardShadow) 12000 else 20000
    val shift by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            tween(tickerDuration, easing = LinearEasing),
            RepeatMode.Restart,
        ),
        label = "tickerShift",
    )
    Row(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(t.card)
            .border(1.dp, t.glassLine, RoundedCornerShape(12.dp))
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
