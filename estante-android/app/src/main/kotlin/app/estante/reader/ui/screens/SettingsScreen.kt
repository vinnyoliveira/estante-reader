package app.estante.reader.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.estante.reader.i18n.LocalStrings
import app.estante.reader.i18n.Strings
import app.estante.reader.model.AppData
import app.estante.reader.ui.AppViewModel
import app.estante.reader.ui.components.GlassCard
import app.estante.reader.ui.components.pressable
import app.estante.reader.ui.theme.LocalTints
import app.estante.reader.ui.theme.Prisma
import app.estante.reader.ui.theme.ReadingFace
import app.estante.reader.ui.theme.ReaderStyles
import app.estante.reader.ui.theme.Spacings
import app.estante.reader.ui.theme.Themes
import app.estante.reader.ui.theme.Tints
import app.estante.reader.ui.theme.themeOf
import kotlin.math.roundToInt

private val themeNames = mapOf(
    "prisma" to ("Prisma" to "Pastel · claro"),
    "aurora" to ("Aurora" to "Quente · claro"),
    "afterglow" to ("Afterglow" to "Neon · escuro"),
    "oled" to ("OLED" to "Preto puro · energia"),
    "pergaminho" to ("Pergaminho" to "Papel envelhecido · tinta sépia"),
    "revista" to ("Revista" to "Risograph · cores vivas"),
)

@Composable
fun SettingsScreen(data: AppData, vm: AppViewModel, onImport: () -> Unit) {
    val t = LocalTints.current
    val s = LocalStrings.current
    val context = LocalContext.current
    val langs = remember { Strings.langList(context) }
    val settings = data.settings

    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        item {
            Text(s.t("Ajustes"), color = t.ink, fontSize = 30.sp, fontWeight = FontWeight.Bold, lineHeight = 31.sp, letterSpacing = (-1.2).sp)
            Text(s.t("Cor, leitura e hábito"), color = t.ink3, fontSize = 11.sp)
        }

        item {
            SettingsSection("Aparência") {
                Themes.entries.chunked(2).forEach { pair ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        pair.forEach { (id, tints) ->
                            val names = themeNames[id] ?: (id to "")
                            ThemeCard(
                                tints = tints,
                                name = names.first,
                                description = s.t(names.second),
                                selected = settings.theme == id,
                                modifier = Modifier.weight(1f),
                            ) { vm.updateSettings { it.copy(theme = id) } }
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(10.dp))
                }
            }
        }

        item {
            SettingsSection("Leitura") {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(s.t("Tamanho do texto"), color = t.ink2, fontSize = 12.sp, modifier = Modifier.weight(1f))
                    StepButton(icon = Icons.Rounded.Remove) {
                        vm.updateSettings { it.copy(fontScale = (it.fontScale - .1f).coerceAtLeast(.85f)) }
                    }
                    Text(
                        "${(settings.fontScale * 100).roundToInt()}%",
                        color = t.ink,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.width(54.dp),
                    )
                    StepButton(icon = Icons.Rounded.Add) {
                        vm.updateSettings { it.copy(fontScale = (it.fontScale + .1f).coerceAtMost(2f)) }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text(s.t("Fonte"), color = t.ink3, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                Spacer(Modifier.height(7.dp))
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ReadingFace.entries.forEach { face ->
                        Pill(face.label, settings.face == face.id, tints = t) {
                            vm.updateSettings { it.copy(face = face.id) }
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text(s.t("Estilo de leitura"), color = t.ink3, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                Spacer(Modifier.height(7.dp))
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ReaderStyles.take(4).forEach { style ->
                        StylePill(style.label, style.bg ?: t.bg, style.ink ?: t.ink, settings.style == style.id, t) {
                            vm.updateSettings { it.copy(style = style.id) }
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ReaderStyles.drop(4).forEach { style ->
                        StylePill(style.label, style.bg ?: t.bg, style.ink ?: t.ink, settings.style == style.id, t) {
                            vm.updateSettings { it.copy(style = style.id) }
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text(s.t("Espaçamento"), color = t.ink3, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                Spacer(Modifier.height(7.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Spacings.forEach { spacing ->
                        Pill(spacing.second, settings.spacing == spacing.first, tints = t) {
                            vm.updateSettings { it.copy(spacing = spacing.first) }
                        }
                    }
                }
            }
        }

        item {
            SettingsSection("Hábito") {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(s.t("Meta diária"), color = t.ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Text("${settings.goal} ${s.t("minutos")}", color = t.ink3, fontSize = 10.sp)
                    }
                    StepButton(icon = Icons.Rounded.Remove) {
                        vm.updateSettings { it.copy(goal = (it.goal - 5).coerceAtLeast(5)) }
                    }
                    Text(
                        "${settings.goal}",
                        color = t.ink,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.width(44.dp),
                    )
                    StepButton(icon = Icons.Rounded.Add) {
                        vm.updateSettings { it.copy(goal = (it.goal + 5).coerceAtMost(120)) }
                    }
                }
            }
        }

        item {
            SettingsSection("Idioma") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    langs.chunked(2).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            row.forEach { lang ->
                                Pill(lang.name, settings.lang == lang.id, tints = t) {
                                    vm.updateSettings { it.copy(lang = lang.id) }
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            SettingsSection("Armazenamento") {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(s.t("Livros no armazenamento"), color = t.ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Text("${data.books.size}", color = t.ink3, fontSize = 10.sp)
                    }
                    Row(
                        Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(Brush.linearGradient(t.pop))
                            .pressable { onImport() }
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(Icons.Rounded.Add, null, tint = t.onPop, modifier = Modifier.size(16.dp))
                        Text(s.t("Importar"), color = t.onPop, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item {
            SettingsSection(s.t("Sobre")) {
                Text(
                    "Estante · engine app de referência · Android + Jetpack Compose",
                    color = t.ink2,
                    fontSize = 11.sp,
                    lineHeight = 17.sp,
                )
                Text(
                    s.t("Leitor de EPUB offline. Seus livros e o progresso ficam no aparelho."),
                    color = t.ink3,
                    fontSize = 10.sp,
                    lineHeight = 15.sp,
                )
            }
        }
    }
}

@Composable
private fun SettingsSection(title: String, content: @Composable () -> Unit) {
    val t = LocalTints.current
    Column {
        Text(
            title.uppercase(),
            color = t.ink3,
            fontSize = 8.5.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.8.sp,
            modifier = Modifier.padding(bottom = 8.dp, start = 4.dp),
        )
        GlassCard(Modifier.fillMaxWidth(), corner = 24.dp) {
            Column(Modifier.padding(14.dp)) { content() }
        }
    }
}

@Composable
private fun ThemeCard(
    tints: Tints,
    name: String,
    description: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val t = LocalTints.current
    Column(
        modifier
            .clip(RoundedCornerShape(18.dp))
            .background(t.card2)
            .border(if (selected) 2.dp else 1.dp, if (selected) t.ink else t.line, RoundedCornerShape(18.dp))
            .pressable { onClick() }
            .padding(9.dp),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(54.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(tints.bg),
        ) {
            Box(
                Modifier
                    .padding(9.dp)
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(tints.b2),
            )
            Box(
                Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 9.dp, bottom = 12.dp)
                    .width(26.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(tints.ink),
            )
            Box(
                Modifier
                    .align(Alignment.BottomEnd)
                    .padding(8.dp)
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(tints.pop)),
            )
        }
        Spacer(Modifier.height(7.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(name, color = t.ink, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            if (selected) Icon(Icons.Rounded.Check, null, tint = t.ink, modifier = Modifier.size(15.dp))
        }
        Text(description, color = t.ink3, fontSize = 8.5.sp, maxLines = 1)
    }
}

@Composable
private fun Pill(text: String, selected: Boolean, tints: Tints, onClick: () -> Unit) {
    Row(
        Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) Brush.linearGradient(tints.pop) else Brush.linearGradient(listOf(tints.card, tints.card)))
            .border(1.dp, if (selected) Color.Transparent else tints.line, RoundedCornerShape(16.dp))
            .pressable { onClick() }
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        if (selected) Icon(Icons.Rounded.Check, null, tint = tints.onPop, modifier = Modifier.size(12.dp))
        Text(text, color = if (selected) tints.onPop else tints.ink2, fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun StylePill(label: String, bg: Color, ink: Color, selected: Boolean, tints: Tints, onClick: () -> Unit) {
    Row(
        Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) Brush.linearGradient(tints.pop) else Brush.linearGradient(listOf(tints.card, tints.card)))
            .border(1.dp, if (selected) Color.Transparent else tints.line, RoundedCornerShape(14.dp))
            .pressable { onClick() }
            .padding(horizontal = 7.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(
            Modifier
                .size(width = 20.dp, height = 18.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(bg)
                .border(1.dp, tints.line, RoundedCornerShape(6.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Text("Aa", color = ink, fontSize = 7.sp, fontWeight = FontWeight.Bold)
        }
        Text(label, color = if (selected) tints.onPop else tints.ink2, fontSize = 9.5.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun StepButton(icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    val t = LocalTints.current
    Box(
        Modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(t.card2)
            .border(1.dp, t.line, CircleShape)
            .pressable { onClick() },
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, null, tint = t.ink, modifier = Modifier.size(16.dp))
    }
}
