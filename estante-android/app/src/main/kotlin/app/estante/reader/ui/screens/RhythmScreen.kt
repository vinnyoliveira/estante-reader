package app.estante.reader.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.estante.reader.i18n.LocalStrings
import app.estante.reader.model.AppData
import app.estante.reader.ui.AppViewModel
import app.estante.reader.ui.components.EmptyNote
import app.estante.reader.ui.components.GlassCard
import app.estante.reader.ui.components.GradientText
import app.estante.reader.ui.theme.LocalTints
import app.estante.reader.ui.theme.NewsreaderFamily
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import kotlin.math.max
import kotlin.math.roundToInt

@Composable
fun RhythmScreen(data: AppData, vm: AppViewModel) {
    val t = LocalTints.current
    val s = LocalStrings.current
    val goal = data.settings.goal * 60L
    val today = LocalDate.now(ZoneOffset.UTC)
    val days = remember { (6 downTo 0).map { today.minusDays(it.toLong()) } }
    val values = remember(data.habit.secondsByDay) { days.map { data.habit.secondsByDay[it.toEpochDay().toString()] ?: 0L } }
    val maxValue = max(values.maxOrNull() ?: 1L, goal.coerceAtLeast(1L))
    val todayMinutes = (vm.todaySeconds() / 60).toInt()
    val weekMinutes = (values.sum() / 60).toInt()
    val formatter = remember { DateTimeFormatter.ofPattern("EEEEE") }
    val lastQuote = data.quotes.maxByOrNull { it.createdAt }

    LazyColumn(
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    s.t("Seu ritmo"),
                    color = t.ink,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 30.sp,
                    letterSpacing = (-1.1).sp,
                    modifier = Modifier.weight(1f),
                )
                val monthKey = listOf(
                    "Janeiro", "Fevereiro", "Março", "Abril", "Maio", "Junho",
                    "Julho", "Agosto", "Setembro", "Outubro", "Novembro", "Dezembro",
                )[today.monthValue - 1]
                Row(
                    Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(t.card)
                        .border(1.dp, t.glassLine, RoundedCornerShape(16.dp))
                        .padding(horizontal = 11.dp, vertical = 6.dp),
                ) {
                    Text(s.t(monthKey), color = t.ink2, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                val hours = weekMinutes / 60
                val mins = weekMinutes % 60
                val big = if (hours > 0) "${hours}h ${mins}m" else "${mins}m"
                GradientText(big, style = androidx.compose.ui.text.TextStyle(fontSize = 44.sp, fontWeight = FontWeight.Bold, letterSpacing = (-2).sp))
                Text(" ${s.t("lidos nesta semana")}", color = t.ink2, fontSize = 12.sp, modifier = Modifier.padding(bottom = 8.dp))
            }
        }
        item {
            GlassCard(Modifier.fillMaxWidth(), corner = 26.dp) {
                Column(Modifier.padding(16.dp)) {
                    Row(
                        Modifier.fillMaxWidth().height(132.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        days.forEachIndexed { index, day ->
                            val value = values[index]
                            val ratio = (value.toFloat() / maxValue).let { if (value > 0) it.coerceIn(.05f, 1f) else 0f }
                            val isToday = day == today
                            Column(
                                Modifier.weight(1f),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Box(
                                    Modifier
                                        .weight(1f)
                                        .fillMaxWidth(),
                                    contentAlignment = Alignment.BottomCenter,
                                ) {
                                    Box(
                                        Modifier
                                            .fillMaxSize()
                                            .clip(RoundedCornerShape(9.dp))
                                            .background(t.card2),
                                    )
                                    Box(
                                        Modifier
                                            .fillMaxWidth()
                                            .fillMaxHeight(ratio)
                                            .clip(RoundedCornerShape(9.dp))
                                            .background(
                                                if (isToday) Brush.verticalGradient(t.pop)
                                                else Brush.verticalGradient(
                                                    listOf(t.b2.copy(alpha = .62f), t.b1.copy(alpha = .42f)),
                                                ),
                                            ),
                                    )
                                }
                                Spacer(Modifier.height(5.dp))
                                Text(
                                    formatter.format(day).uppercase(),
                                    color = if (isToday) t.ink else t.ink3,
                                    fontSize = 9.sp,
                                    fontWeight = if (isToday) FontWeight.Bold else FontWeight.Medium,
                                )
                            }
                        }
                    }
                }
            }
        }
        item {
            val best = remember(data.habit.secondsByDay) { bestStreak(data) }
            val avg = (weekMinutes / 7)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard("${vm.streak()} ${s.t("dias")}", s.t("Sequência"), s.t("recorde: {0}", best), Modifier.weight(1f))
                StatCard("$avg ${s.t("min")}", s.t("Média"), s.t("por dia"), Modifier.weight(1f))
                StatCard("${data.quotes.size}", s.t("Trechos"), s.t("salvos"), Modifier.weight(1f))
            }
        }
        item {
            GlassCard(Modifier.fillMaxWidth(), corner = 26.dp) {
                Column(Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(s.t("Últimos 30 dias"), color = t.ink, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.weight(1f))
                        Text(s.t("{0} de {1} dias na meta", daysOnGoal(data, 30), 30), color = t.ink3, fontSize = 9.sp)
                    }
                    Spacer(Modifier.height(12.dp))
                    val cells = (29 downTo 0).map { offset ->
                        val d = today.minusDays(offset.toLong()).toEpochDay().toString()
                        data.habit.secondsByDay[d] ?: 0L
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        cells.chunked(10).forEachIndexed { rowIndex, row ->
                            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                row.forEachIndexed { colIndex, seconds ->
                                    val level = when {
                                        seconds <= 0 -> 0
                                        seconds >= goal -> 3
                                        seconds >= goal / 2 -> 2
                                        else -> 1
                                    }
                                    val isTodayCell = rowIndex * 10 + colIndex == cells.lastIndex
                                    val shape = RoundedCornerShape(5.dp)
                                    Box(
                                        Modifier
                                            .weight(1f)
                                            .height(22.dp)
                                            .clip(shape)
                                            .background(
                                                listOf(
                                                    t.ink.copy(alpha = .10f),
                                                    t.ink.copy(alpha = .28f),
                                                    t.ink.copy(alpha = .55f),
                                                    t.ink.copy(alpha = .85f),
                                                )[level],
                                            )
                                            .border(if (isTodayCell) 1.5.dp else 0.dp, t.ink, shape),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        item {
            GlassCard(Modifier.fillMaxWidth(), corner = 26.dp, color = t.card2) {
                Column(Modifier.padding(18.dp)) {
                    Text(s.t("Trecho da semana").uppercase(), color = t.ink3, fontSize = 8.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.6.sp)
                    Spacer(Modifier.height(8.dp))
                    if (lastQuote != null) {
                        Text(
                            "“${lastQuote.text}”",
                            color = t.ink,
                            fontFamily = NewsreaderFamily,
                            fontSize = 15.sp,
                            lineHeight = 21.sp,
                            maxLines = 4,
                            overflow = TextOverflow.Ellipsis,
                        )
                        val book = data.books.firstOrNull { it.id == lastQuote.bookId }
                        Text(book?.title.orEmpty(), color = t.ink3, fontSize = 10.sp)
                    } else {
                        EmptyNote(s.t("Nenhum trecho ainda."))
                    }
                }
            }
        }
    }
}

@Composable
private fun StatCard(value: String, label: String, sub: String, modifier: Modifier = Modifier) {
    val t = LocalTints.current
    GlassCard(modifier, corner = 20.dp) {
        Column(Modifier.padding(12.dp)) {
            Text(label.uppercase(), color = t.ink3, fontSize = 7.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.1.sp)
            Spacer(Modifier.height(3.dp))
            Text(value, color = t.ink, fontSize = 16.sp, fontWeight = FontWeight.Bold, letterSpacing = (-.4).sp, maxLines = 1)
            Text(sub, color = t.ink3, fontSize = 8.5.sp, maxLines = 1)
        }
    }
}

private fun bestStreak(data: AppData): Int {
    val goal = data.settings.goal * 60L
    val days = data.habit.secondsByDay
        .filterValues { it >= goal }
        .keys
        .mapNotNull { it.toLongOrNull() }
        .sorted()
    var best = 0
    var current = 0
    var previous: Long? = null
    for (day in days) {
        current = if (previous != null && day == previous + 1) current + 1 else 1
        if (current > best) best = current
        previous = day
    }
    return best
}

private fun daysOnGoal(data: AppData, span: Int): Int {
    val goal = data.settings.goal * 60L
    val today = LocalDate.now(ZoneOffset.UTC)
    return (0 until span).count { offset ->
        val day = today.minusDays(offset.toLong()).toEpochDay().toString()
        (data.habit.secondsByDay[day] ?: 0L) >= goal
    }
}
