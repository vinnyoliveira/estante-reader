package app.estante.reader.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.estante.reader.i18n.LocalStrings
import app.estante.reader.i18n.Strings
import app.estante.reader.model.AppData
import app.estante.reader.model.Settings
import app.estante.reader.ui.components.FlickerFire
import app.estante.reader.ui.components.GlassCard
import app.estante.reader.ui.components.PageAtmosphere
import app.estante.reader.ui.components.PageWear
import app.estante.reader.ui.components.pressable
import app.estante.reader.ui.theme.LocalTints
import app.estante.reader.ui.theme.Themes
import app.estante.reader.ui.theme.Tints
import app.estante.reader.ui.theme.themeFamily
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

private val themeNames = mapOf(
    "prisma" to ("Prisma" to "Pastel · claro"),
    "aurora" to ("Aurora" to "Quente · claro"),
    "afterglow" to ("Afterglow" to "Neon · escuro"),
    "oled" to ("OLED" to "Preto puro · energia"),
    "pergaminho" to ("Pergaminho" to "Papel envelhecido · tinta sépia"),
    "revista" to ("Revista" to "Risograph · cores vivas"),
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    data: AppData,
    streak: Int,
    onUpdateSettings: ((Settings) -> Settings) -> Unit,
    onImport: () -> Unit,
) {
    val t = LocalTints.current
    val s = LocalStrings.current
    val context = LocalContext.current
    val langs = remember {
        runCatching { Strings.langList(context) }.getOrElse {
            listOf(
                app.estante.reader.i18n.LangInfo("en", "English"),
                app.estante.reader.i18n.LangInfo("pt-BR", "Português (BR)"),
                app.estante.reader.i18n.LangInfo("pt-PT", "Português (PT)"),
                app.estante.reader.i18n.LangInfo("es", "Español"),
                app.estante.reader.i18n.LangInfo("fr", "Français"),
            )
        }
    }
    val settings = data.settings
    val year = remember { LocalDate.now(ZoneOffset.UTC).year }
    val pagesYear = remember(data.habit.pagesByDay) { pagesThisYear(data) }
    val monthly = settings.booksGoalPeriod == "monthly"
    val booksDone = remember(data.books, settings.booksGoalPeriod) {
        booksDoneIn(data, settings.booksGoalPeriod)
    }
    val booksGoal = settings.booksGoal.coerceAtLeast(1)

    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        item {
            Text(
                s.t("Ajustes"),
                color = t.ink,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 31.sp,
                letterSpacing = (-1.2).sp,
            )
            Text(s.t("Cor, leitura e hábito"), color = t.ink3, fontSize = 11.sp)
        }

        item {
            SectionTitle(s.t("Seu perfil"))
            GlassCard(Modifier.fillMaxWidth(), corner = 22.dp) {
                Column(Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.Top) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                year.toString(),
                                color = t.ink3,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 1.2.sp,
                            )
                            Text(
                                "$pagesYear",
                                color = t.ink,
                                fontSize = 34.sp,
                                fontWeight = FontWeight.Bold,
                                lineHeight = 36.sp,
                                letterSpacing = (-1.4).sp,
                            )
                            Text(s.t("páginas lidas no ano"), color = t.ink3, fontSize = 10.sp)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                FlickerFire(Modifier.size(18.dp))
                                Text("$streak", color = t.ink, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                            }
                            Text(s.t("dias seguidos"), color = t.ink3, fontSize = 9.sp)
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            s.t(if (monthly) "Meta mensal" else "Meta anual"),
                            color = t.ink,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Spacer(Modifier.weight(1f))
                        Text("$booksDone/$booksGoal", color = t.ink2, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(6.dp))
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(t.ink.copy(alpha = .10f)),
                    ) {
                        Box(
                            Modifier
                                .fillMaxWidth((booksDone.toFloat() / booksGoal).coerceIn(0f, 1f))
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(4.dp))
                                .background(Brush.horizontalGradient(t.pop)),
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        s.t("{0} livros concluídos", booksDone),
                        color = t.ink3,
                        fontSize = 9.5.sp,
                    )
                }
            }
        }

        item {
            SectionTitle(s.t("Sua meta"))
            GlassCard(Modifier.fillMaxWidth(), corner = 22.dp) {
                Column(Modifier.padding(16.dp)) {
                    Text(s.t("Meta de livros"), color = t.ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Text(
                        s.t("Escolha o período e quantos livros quer ler."),
                        color = t.ink3,
                        fontSize = 10.sp,
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Pill(
                            text = s.t("Mensal"),
                            selected = monthly,
                            selectedBrush = Brush.linearGradient(t.pop),
                        ) { onUpdateSettings { it.copy(booksGoalPeriod = "monthly") } }
                        Pill(
                            text = s.t("Anual"),
                            selected = !monthly,
                            selectedBrush = Brush.linearGradient(t.pop),
                        ) { onUpdateSettings { it.copy(booksGoalPeriod = "annual") } }
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                s.t(if (monthly) "Livros por mês" else "Livros por ano"),
                                color = t.ink,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text("$booksGoal ${s.t("livros")}", color = t.ink3, fontSize = 10.sp)
                        }
                        StepButton(Icons.Rounded.Remove) {
                            onUpdateSettings { it.copy(booksGoal = (it.booksGoal - 1).coerceAtLeast(1)) }
                        }
                        Text(
                            "$booksGoal",
                            color = t.ink,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.width(44.dp),
                        )
                        StepButton(Icons.Rounded.Add) {
                            onUpdateSettings { it.copy(booksGoal = (it.booksGoal + 1).coerceAtMost(200)) }
                        }
                    }
                }
            }
        }

        item {
            SectionTitle(s.t("Tema do app"))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Themes.entries.chunked(2).forEach { pair ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        pair.forEach { (id, tints) ->
                            val names = themeNames[id] ?: (id to "")
                            ThemeCard(
                                themeId = id,
                                tints = tints,
                                name = names.first,
                                description = s.t(names.second),
                                selected = settings.theme == id,
                                modifier = Modifier.weight(1f),
                            ) { onUpdateSettings { it.copy(theme = id) } }
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        }

        item {
            SectionTitle(s.t("Idioma"))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                langs.forEach { lang ->
                    Pill(
                        text = lang.name,
                        selected = settings.lang == lang.id,
                        selectedBrush = Brush.linearGradient(t.pop),
                        onClick = { onUpdateSettings { it.copy(lang = lang.id) } },
                    )
                }
            }
        }

        item {
            SectionTitle(s.t("Hábito"))
            GlassCard(Modifier.fillMaxWidth(), corner = 22.dp) {
                Row(
                    Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(s.t("Meta diária"), color = t.ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Text("${settings.goal} ${s.t("minutos")}", color = t.ink3, fontSize = 10.sp)
                    }
                    StepButton(Icons.Rounded.Remove) {
                        onUpdateSettings { it.copy(goal = (it.goal - 5).coerceAtLeast(5)) }
                    }
                    Text(
                        "${settings.goal}",
                        color = t.ink,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.width(44.dp),
                    )
                    StepButton(Icons.Rounded.Add) {
                        onUpdateSettings { it.copy(goal = (it.goal + 5).coerceAtMost(120)) }
                    }
                }
            }
        }

        item {
            SectionTitle(s.t("Armazenamento"))
            GlassCard(Modifier.fillMaxWidth(), corner = 22.dp) {
                Row(
                    Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(s.t("Livros no armazenamento"), color = t.ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Text("${data.books.size} ${s.t("livros")}", color = t.ink3, fontSize = 10.sp)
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
            SectionTitle(s.t("Sobre"))
            GlassCard(Modifier.fillMaxWidth(), corner = 22.dp) {
                Column(Modifier.padding(16.dp)) {
                    Text("Estante · leitor de EPUB", color = t.ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Text(
                        s.t("Leitor de EPUB offline. Seus livros e o progresso ficam no aparelho."),
                        color = t.ink3,
                        fontSize = 10.5.sp,
                        lineHeight = 15.sp,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text("Kotlin · Jetpack Compose · Material 3", color = t.ink3, fontSize = 9.5.sp)
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    val t = LocalTints.current
    Text(
        text.uppercase(),
        color = t.ink3,
        fontSize = 8.5.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.8.sp,
        modifier = Modifier.padding(start = 4.dp, bottom = 8.dp),
    )
}

@Composable
private fun ThemeCard(
    themeId: String,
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
            .height(130.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(t.card)
            .border(if (selected) 2.dp else 1.dp, if (selected) t.ink else t.line, RoundedCornerShape(18.dp))
            .pressable { onClick() }
            .padding(9.dp),
    ) {
        CompositionLocalProvider(LocalTints provides tints) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(tints.bg),
            ) {
                PageAtmosphere(themeId, 0, 2, Modifier.fillMaxSize())
                PageWear(themeId, 0, 2, Modifier.fillMaxSize())
                Column(Modifier.fillMaxSize().padding(horizontal = 9.dp, vertical = 7.dp)) {
                    Text(
                        "Aa",
                        color = tints.ink,
                        fontFamily = themeFamily(themeId),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.height(5.dp))
                    Box(Modifier.fillMaxWidth(.86f).height(1.5.dp).background(tints.ink.copy(alpha = .35f)))
                    Spacer(Modifier.height(4.dp))
                    Box(Modifier.fillMaxWidth(.94f).height(1.5.dp).background(tints.ink.copy(alpha = .28f)))
                    Spacer(Modifier.height(4.dp))
                    Box(Modifier.fillMaxWidth(.62f).height(1.5.dp).background(tints.ink.copy(alpha = .22f)))
                }
                Box(
                    Modifier
                        .align(Alignment.BottomEnd)
                        .padding(7.dp)
                        .size(width = 30.dp, height = 6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(Brush.linearGradient(tints.pop)),
                )
                Box(
                    Modifier
                        .align(Alignment.TopEnd)
                        .padding(7.dp)
                        .size(9.dp)
                        .clip(CircleShape)
                        .background(tints.rc1),
                )
            }
        }
        Spacer(Modifier.height(7.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(name, color = t.ink, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            if (selected) Icon(Icons.Rounded.Check, null, tint = t.ink, modifier = Modifier.size(15.dp))
        }
        Text(
            description,
            color = t.ink3,
            fontSize = 8.5.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun Pill(
    text: String,
    selected: Boolean,
    selectedBrush: Brush,
    onClick: () -> Unit,
) {
    val t = LocalTints.current
    Row(
        Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) selectedBrush else Brush.linearGradient(listOf(t.card, t.card)))
            .border(1.dp, if (selected) Color.Transparent else t.line, RoundedCornerShape(16.dp))
            .pressable { onClick() }
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        if (selected) Icon(Icons.Rounded.Check, null, tint = t.onPop, modifier = Modifier.size(12.dp))
        Text(text, color = if (selected) t.onPop else t.ink2, fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold)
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

private fun pagesThisYear(data: AppData): Int {
    val year = LocalDate.now(ZoneOffset.UTC).year
    return data.habit.pagesByDay.entries.sumOf { (key, count) ->
        val epochDay = key.toLongOrNull() ?: return@sumOf 0
        if (LocalDate.ofEpochDay(epochDay).year == year) count else 0
    }
}

private fun booksDoneIn(data: AppData, period: String): Int {
    val today = LocalDate.now(ZoneOffset.UTC)
    return data.books.count { book ->
        if (book.finishedAt <= 0L) return@count false
        val finished = Instant.ofEpochMilli(book.finishedAt).atZone(ZoneOffset.UTC).toLocalDate()
        if (period == "monthly") {
            finished.year == today.year && finished.month == today.month
        } else {
            finished.year == today.year
        }
    }
}
