package app.estante.reader.ui.theme

import androidx.compose.ui.graphics.Color

private fun c(hex: Long, alpha: Float = 1f): Color =
    Color(0xFF000000L or (hex and 0xFFFFFFL)).copy(alpha = alpha)

data class Tints(
    val bg: Color,
    val ink: Color,
    val ink2: Color,
    val ink3: Color,
    val card: Color,
    val card2: Color,
    val glassLine: Color,
    val line: Color,
    val onPop: Color,
    val shadow: Color,
    val fireGlow: Color,
    val b1: Color,
    val b2: Color,
    val b3: Color,
    val b4: Color,
    val rc1: Color,
    val rc2: Color,
    val pop: List<Color>,
    val popInk: List<Color>,
    val hl: List<Color>,
    val enC1: Color,
    val enC2: Color,
    val enG1: Color,
    val enG2: Color,
    val enOpacity: Float,
    val enDurationMs: Int,
    val enBlur: Float,
    val enW: Float,
    val enH: Float,
    val enX: Float,
    val enY: Float,
    val enRing: Float,
    val isLight: Boolean,
    val grain: Boolean = false,
    val hardShadow: Boolean = false,
    val streak: String = "torch",
)

// Tokens portados de docs/estante-ui-spec.md (§2). Energia AI Era em todos os temas.
val Prisma = Tints(
    bg = c(0xFFF6EC), ink = c(0x1D1730), ink2 = c(0x5C5470), ink3 = c(0x8C83A0),
    card = c(0xFFFFFF, .72f), card2 = c(0xFFFFFF, .55f),
    glassLine = c(0xFFFFFF, .90f), line = c(0x503C6E, .10f),
    onPop = c(0x1A1226), shadow = c(0x785078, .35f), fireGlow = c(0xFF8C28, .55f),
    b1 = c(0xCFF3E2), b2 = c(0xDED2FF), b3 = c(0xFFD9C7), b4 = c(0xFFC6E0),
    rc1 = c(0x5FE3B6), rc2 = c(0xA98CFF),
    pop = listOf(c(0x5FE3B6), c(0xA98CFF), c(0xFF9EC4), c(0xFFC58A)),
    popInk = listOf(c(0x0E9068), c(0x6D3EE8), c(0xE03C7C)),
    hl = listOf(c(0x5FE3B6), c(0xA98CFF), c(0xFF9EC4)),
    enC1 = c(0xCFF3E2), enC2 = c(0xFFD9C7),
    enG1 = c(0x5FE3B6, .20f), enG2 = c(0xA98CFF, .18f),
    enOpacity = .42f, enDurationMs = 18000, enBlur = 40f,
    enW = 280f, enH = 280f, enX = .62f, enY = -.08f, enRing = 0f, isLight = true,
    streak = "bulb",
)

val Aurora = Tints(
    bg = c(0xF7EDE4), ink = c(0x241A16), ink2 = c(0x6E5B51), ink3 = c(0x9B8678),
    card = c(0xFFFFFF, .68f), card2 = c(0xFFFFFF, .50f),
    glassLine = c(0xFFFFFF, .82f), line = c(0x78503C, .12f),
    onPop = c(0x2A1710), shadow = c(0x8C5A3C, .40f), fireGlow = c(0xFF7828, .50f),
    b1 = c(0xFFB49A), b2 = c(0xD3BEFF), b3 = c(0xA6D8FF), b4 = c(0xFFD8A6),
    rc1 = c(0xFF8F6B), rc2 = c(0x8FCEFF),
    pop = listOf(c(0xFF8F6B), c(0xFFB88C), c(0xD9A7FF), c(0x8FCEFF)),
    popInk = listOf(c(0xD9481F), c(0xA63C9B), c(0x3E63C9)),
    hl = listOf(c(0xFF8F6B), c(0xD9A7FF), c(0x8FCEFF)),
    enC1 = c(0xFF8F6B), enC2 = c(0x8FCEFF),
    enG1 = c(0xFF8F6B, .22f), enG2 = c(0x8FCEFF, .18f),
    enOpacity = .32f, enDurationMs = 22000, enBlur = 42f,
    enW = 300f, enH = 300f, enX = .66f, enY = -.10f, enRing = 0f, isLight = true,
    streak = "candle",
)

val Afterglow = Tints(
    bg = c(0x0B0A1E), ink = c(0xEDEBF3), ink2 = c(0xA5A1B4), ink3 = c(0x6F6B80),
    card = c(0x7A70FF, .09f), card2 = c(0x7A70FF, .05f),
    glassLine = c(0x9A90FF, .22f), line = c(0x9A90FF, .13f),
    onPop = c(0x0A0A12), shadow = c(0x000000, .70f), fireGlow = c(0xFF783C, .60f),
    b1 = c(0x2F6BFF), b2 = c(0x8B5CF6), b3 = c(0xEC4899), b4 = c(0xFB923C),
    rc1 = c(0x00D1FF), rc2 = c(0xFF2E88),
    pop = listOf(c(0x3B82F6), c(0x8B5CF6), c(0xEC4899), c(0xFB923C)),
    popInk = listOf(c(0x7FB0FF), c(0xC3A6FF), c(0xFF8FC4)),
    hl = listOf(c(0x00D1FF), c(0x7C5CFF), c(0xFF2E88)),
    enC1 = c(0x3B82F6), enC2 = c(0xEC4899),
    enG1 = c(0x3B82F6, .26f), enG2 = c(0xEC4899, .22f),
    enOpacity = .40f, enDurationMs = 20000, enBlur = 56f,
    enW = 420f, enH = 420f, enX = .54f, enY = -.14f, enRing = .22f, isLight = false,
    streak = "glowstick",
)

val Oled = Tints(
    bg = c(0x000000), ink = c(0xF4F2F9), ink2 = c(0x9C98AC), ink3 = c(0x615D70),
    card = c(0xFFFFFF, .045f), card2 = c(0xFFFFFF, .03f),
    glassLine = c(0xFFFFFF, .12f), line = c(0xFFFFFF, .08f),
    onPop = c(0x000000), shadow = c(0x000000, .90f), fireGlow = c(0xFF7828, .70f),
    b1 = c(0x00D1FF), b2 = c(0x7C5CFF), b3 = c(0xFF2E88), b4 = c(0xFFA13B),
    rc1 = c(0x00D1FF), rc2 = c(0xFF2E88),
    pop = listOf(c(0x00D1FF), c(0x7C5CFF), c(0xFF2E88), c(0xFFA13B)),
    popInk = listOf(c(0x63D8FF), c(0xB09CFF), c(0xFF7FB0)),
    hl = listOf(c(0x00D1FF), c(0x7C5CFF), c(0xFF2E88)),
    enC1 = c(0x00D1FF), enC2 = c(0xFF2E88),
    enG1 = c(0x00D1FF, .24f), enG2 = c(0xFF2E88, .20f),
    enOpacity = .50f, enDurationMs = 11000, enBlur = 18f,
    enW = 150f, enH = 150f, enX = .50f, enY = .26f, enRing = .85f, isLight = false,
    streak = "laser",
)

val Pergaminho = Tints(
    bg = c(0xE9DCC4), ink = c(0x3A2A18), ink2 = c(0x6B5334), ink3 = c(0x8F7654),
    card = c(0xFFFAEE, .55f), card2 = c(0xFFFAEE, .38f),
    glassLine = c(0xFFFCF2, .65f), line = c(0x5A4223, .18f),
    onPop = c(0xFBF4E4), shadow = c(0x5A3C1E, .45f), fireGlow = c(0xB46E1E, .55f),
    b1 = c(0xD9C49A), b2 = c(0xC7AB78), b3 = c(0xB98A55), b4 = c(0xDCC9A6),
    rc1 = c(0xB0722A), rc2 = c(0xA8452A),
    pop = listOf(c(0xB0722A), c(0xC99A4E), c(0x9A6B3A), c(0xA8452A)),
    popInk = listOf(c(0x7A4416), c(0x9A6B2A), c(0xA8452A)),
    hl = listOf(c(0xC99A4E), c(0xB0722A), c(0xA8452A)),
    enC1 = c(0xC99A4E), enC2 = c(0x8F7654),
    enG1 = c(0xB0722A, .16f), enG2 = c(0x785428, .14f),
    enOpacity = .24f, enDurationMs = 30000, enBlur = 48f,
    enW = 260f, enH = 260f, enX = .70f, enY = -.10f, enRing = 0f, isLight = true, grain = true,
    streak = "torch",
)

val Revista = Tints(
    bg = c(0xF6F1E4), ink = c(0x16130F), ink2 = c(0x6E6357), ink3 = c(0x9A9083),
    card = c(0xFFFFFF, .78f), card2 = c(0xFFFFFF, .55f),
    glassLine = c(0xFFFFFF, .95f), line = c(0x16130F, .13f),
    onPop = c(0x16130F), shadow = c(0x3C2814, .32f), fireGlow = c(0xFF8C28, .50f),
    b1 = c(0xE5372B), b2 = c(0xC6F24B), b3 = c(0xFFB43A), b4 = c(0x1F6FEB),
    rc1 = c(0xE5372B), rc2 = c(0x7EA300),
    pop = listOf(c(0xE5372B), c(0xFFB43A), c(0xC6F24B), c(0x1F6FEB)),
    popInk = listOf(c(0xB8231A), c(0xC97A00), c(0x4E7C00)),
    hl = listOf(c(0xE5372B), c(0xFFB43A), c(0x7EA300)),
    enC1 = c(0xE5372B), enC2 = c(0xC6F24B),
    enG1 = c(0xE5372B, .20f), enG2 = c(0xC6F24B, .18f),
    enOpacity = .32f, enDurationMs = 14000, enBlur = 34f,
    enW = 320f, enH = 320f, enX = .60f, enY = -.12f, enRing = .40f, isLight = true,
    hardShadow = true,
    streak = "lighter",
)

val Themes: Map<String, Tints> = mapOf(
    "prisma" to Prisma,
    "aurora" to Aurora,
    "afterglow" to Afterglow,
    "oled" to Oled,
    "pergaminho" to Pergaminho,
    "revista" to Revista,
)

fun themeOf(id: String): Tints = Themes[id] ?: Prisma

// Estilos de leitura (§3.1). null = herda o tema do app.
data class ReaderStyle(
    val id: String,
    val label: String,
    val bg: Color? = null,
    val ink: Color? = null,
    val ink2: Color? = null,
    val rc1: Color? = null,
    val rc2: Color? = null,
    val weight: Int = 400,
)

val ReaderStyles: List<ReaderStyle> = listOf(
    ReaderStyle("app", "Tema do app"),
    ReaderStyle("original", "Original", c(0x0A0A0B), c(0xE9E4DC), c(0x9C968E), c(0xE8202E), c(0x8E1B26)),
    ReaderStyle("quiet", "Quiet", c(0x2C2C30), c(0xB4B0B8), c(0x8D8994), c(0xE5737B), c(0x9C4E58)),
    ReaderStyle("paper", "Paper", c(0xEDEDEB), c(0x1C1B1D), c(0x5A595E), c(0xE8202E), c(0x8E1B26)),
    ReaderStyle("bold", "Bold", c(0xFFFFFF), c(0x000000), c(0x4A4A4A), c(0xE8202E), c(0x8E1B26), weight = 700),
    ReaderStyle("calm", "Calm", c(0xF0E3CC), c(0x3D2F22), c(0x6E5C49), c(0xB23A2E), c(0x7E5AA6)),
    ReaderStyle("focus", "Focus", c(0xFBF6E8), c(0x29251F), c(0x5E574C), c(0xE8202E), c(0xB23A2E)),
)

val Spacings = listOf(
    Triple("compact", "Compacto", 1.55f to .9f),
    Triple("comfortable", "Confortável", 1.72f to 1.25f),
    Triple("relaxed", "Amplo", 1.85f to 1.55f),
)
