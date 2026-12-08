package app.estante.reader.ui.theme

import androidx.compose.animation.core.CubicBezierEasing

/** Curvas assimétricas da identidade de energia: entram rápido, pousam devagar. */
object EnergyMotion {
    val EaseEmerge = CubicBezierEasing(.05f, .7f, .1f, 1f)
    val EaseRecede = CubicBezierEasing(.3f, 0f, .8f, .15f)
    val EaseMorph = CubicBezierEasing(.2f, 0f, 0f, 1f)
}
