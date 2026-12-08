package app.estante.reader.ui.theme

import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.sp

val LocalTints = staticCompositionLocalOf { Prisma }

fun themeFamily(themeId: String): FontFamily = when (themeId) {
    "aurora" -> NewsreaderFamily
    "pergaminho" -> LiterataFamily
    "afterglow" -> AtkinsonFamily
    "revista" -> LoraFamily
    else -> UiFont
}

private fun schemeFor(t: Tints) = if (t.isLight) {
    lightColorScheme(
        primary = t.rc1,
        onPrimary = Color.White,
        primaryContainer = t.popSoft(),
        onPrimaryContainer = t.ink,
        secondary = t.rc2,
        onSecondary = Color.White,
        background = t.bg,
        onBackground = t.ink,
        surface = t.bg,
        onSurface = t.ink,
        surfaceVariant = t.card2,
        onSurfaceVariant = t.ink2,
        outline = t.ink3,
        outlineVariant = t.line,
        error = Color(0xFFB3261E),
        onError = Color.White,
        scrim = Color(0xCC000000),
    )
} else {
    darkColorScheme(
        primary = t.rc1,
        onPrimary = t.onPop,
        primaryContainer = t.popSoft(),
        onPrimaryContainer = t.ink,
        secondary = t.rc2,
        onSecondary = t.onPop,
        background = t.bg,
        onBackground = t.ink,
        surface = t.bg,
        onSurface = t.ink,
        surfaceVariant = t.card2,
        onSurfaceVariant = t.ink2,
        outline = t.ink3,
        outlineVariant = t.line,
        error = Color(0xFFFF8A80),
        onError = Color(0xFF3B0906),
        scrim = Color(0xCC000000),
    )
}

private fun Tints.popSoft(): Color = b2.copy(alpha = if (isLight) .45f else .25f)

@Composable
fun EstanteTheme(themeId: String = "prisma", content: @Composable () -> Unit) {
    val tints = themeOf(themeId)
    CompositionLocalProvider(LocalTints provides tints) {
        MaterialTheme(
            colorScheme = schemeFor(tints),
            typography = Typography,
        ) {
            CompositionLocalProvider(
                LocalTextStyle provides TextStyle(
                    fontFamily = themeFamily(themeId),
                    color = tints.ink,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                ),
                content = content,
            )
        }
    }
}
