package app.estante.reader.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import app.estante.reader.R

val UiFont = FontFamily(
    Font(R.font.gs_flex_400, FontWeight.Normal),
    Font(R.font.gs_flex_500, FontWeight.Medium),
    Font(R.font.gs_flex_600, FontWeight.SemiBold),
    Font(R.font.gs_flex_700, FontWeight.Bold),
)

val LiterataFamily = FontFamily(
    Font(R.font.literata_400, FontWeight.Normal),
    Font(R.font.literata_500, FontWeight.Medium),
    Font(R.font.literata_700, FontWeight.Bold),
    Font(R.font.literata_italic_400, FontWeight.Normal, FontStyle.Italic),
)

val NewsreaderFamily = FontFamily(
    Font(R.font.newsreader_400, FontWeight.Normal),
    Font(R.font.newsreader_700, FontWeight.Bold),
    Font(R.font.newsreader_italic_400, FontWeight.Normal, FontStyle.Italic),
)

val LoraFamily = FontFamily(
    Font(R.font.lora_400, FontWeight.Normal),
    Font(R.font.lora_700, FontWeight.Bold),
    Font(R.font.lora_italic_400, FontWeight.Normal, FontStyle.Italic),
)

val AtkinsonFamily = FontFamily(
    Font(R.font.atkinson_400, FontWeight.Normal),
    Font(R.font.atkinson_700, FontWeight.Bold),
)

fun faceFamily(face: String): FontFamily = when (face) {
    "news" -> NewsreaderFamily
    "lora" -> LoraFamily
    "sans" -> UiFont
    "atkinson" -> AtkinsonFamily
    else -> LiterataFamily
}

enum class ReadingFace(val id: String, val label: String, val family: FontFamily) {
    Literata("literata", "Literata", LiterataFamily),
    News("news", "Newsreader", NewsreaderFamily),
    Lora("lora", "Lora", LoraFamily),
    Sans("sans", "Sans", UiFont),
    Atkinson("atkinson", "Atkinson", AtkinsonFamily),
}

val Typography = Typography(
    displayLarge = TextStyle(fontFamily = UiFont, fontWeight = FontWeight.Bold, fontSize = 44.sp, lineHeight = 46.sp, letterSpacing = (-1.6).sp),
    headlineLarge = TextStyle(fontFamily = UiFont, fontWeight = FontWeight.Bold, fontSize = 30.sp, lineHeight = 31.sp, letterSpacing = (-1.3).sp),
    headlineMedium = TextStyle(fontFamily = UiFont, fontWeight = FontWeight.Bold, fontSize = 26.sp, lineHeight = 28.sp, letterSpacing = (-1.0).sp),
    titleLarge = TextStyle(fontFamily = UiFont, fontWeight = FontWeight.Bold, fontSize = 20.sp, lineHeight = 24.sp, letterSpacing = (-0.7).sp),
    titleMedium = TextStyle(fontFamily = UiFont, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 20.sp, letterSpacing = (-0.2).sp),
    bodyLarge = TextStyle(fontFamily = UiFont, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 23.sp, letterSpacing = 0.sp),
    bodyMedium = TextStyle(fontFamily = UiFont, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.sp),
    bodySmall = TextStyle(fontFamily = UiFont, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 17.sp, letterSpacing = 0.1.sp),
    labelLarge = TextStyle(fontFamily = UiFont, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, lineHeight = 17.sp, letterSpacing = 0.1.sp),
    labelMedium = TextStyle(fontFamily = UiFont, fontWeight = FontWeight.Medium, fontSize = 11.sp, lineHeight = 15.sp, letterSpacing = 0.3.sp),
    labelSmall = TextStyle(fontFamily = UiFont, fontWeight = FontWeight.Medium, fontSize = 9.5.sp, lineHeight = 13.sp, letterSpacing = 1.4.sp),
)
