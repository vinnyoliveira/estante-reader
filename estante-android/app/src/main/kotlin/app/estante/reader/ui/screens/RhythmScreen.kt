package app.estante.reader.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.IosShare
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
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.estante.reader.i18n.LocalStrings
import app.estante.reader.data.booksDoneIn
import app.estante.reader.data.pagesThisYear
import app.estante.reader.model.AppData
import app.estante.reader.ui.components.FlickerFire
import app.estante.reader.ui.components.GlassCard
import app.estante.reader.ui.components.GradientText
import app.estante.reader.ui.components.pressable
import app.estante.reader.ui.theme.LocalTints
import app.estante.reader.ui.theme.NewsreaderFamily
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import kotlin.math.max

@Composable
fun RhythmScreen(data: AppData, streak: Int) {
    val t = LocalTints.current
    val s = LocalStrings.current
    val context = LocalContext.current
    val goal = data.settings.goal * 60L
    val today = LocalDate.now(ZoneOffset.UTC)
    val days = remember { (6 downTo 0).map { today.minusDays(it.toLong()) } }
    val values = remember(data.habit.secondsByDay) {
        days.map { data.habit.secondsByDay[it.toEpochDay().toString()] ?: 0L }
    }
    val maxValue = max(values.maxOrNull() ?: 1L, goal.coerceAtLeast(1L))
    val weekMinutes = (values.sum() / 60).toInt()
    val formatter = remember { DateTimeFormatter.ofPattern("EEEEE") }
    val best = remember(data.habit.secondsByDay) { bestStreak(data) }
    val lastQuote = data.quotes.maxByOrNull { it.createdAt }
    val monthKey = listOf(
        "Janeiro", "Fevereiro", "Março", "Abril", "Maio", "Junho",
        "Julho", "Agosto", "Setembro", "Outubro", "Novembro", "Dezembro",
    )[today.monthValue - 1]

    LazyColumn(
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 110.dp),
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
                Row(
                    Modifier
                        .clip(RoundedCornerShape(15.dp))
                        .background(t.card)
                        .border(1.dp, t.glassLine, RoundedCornerShape(15.dp))
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                ) {
                    Text(s.t(monthKey), color = t.ink2, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                }
            }
            Spacer(Modifier.height(10.dp))
            val hours = weekMinutes / 60
            val mins = weekMinutes % 60
            val big = if (hours > 0) "${hours}h ${mins}m" else "${mins}m"
            GradientText(
                text = big,
                colors = t.popInk,
                style = androidx.compose.ui.text.TextStyle(
                    fontSize = 44.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-2).sp,
                    lineHeight = 46.sp,
                ),
            )
            Text(s.t("lidos nesta semana"), color = t.ink3, fontSize = 10.5.sp)
        }

        item {
            Column {
                Row(
                    Modifier.fillMaxWidth().height(118.dp),
                    horizontalArrangement = Arrangement.spacedBy(9.dp),
                    verticalAlignment = Alignment.Bottom,
                ) {
                    days.forEachIndexed { index, day ->
                        val value = values[index]
                        val ratio = (value.toFloat() / maxValue).coerceIn(0f, 1f).coerceAtLeast(0.04f)
                        val isToday = day == today
                        val shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp, bottomStart = 4.dp, bottomEnd = 4.dp)
                        Box(
                            Modifier
                                .weight(1f)
                                .fillMaxHeight(ratio)
                                .clip(shape)
                                .background(
                                    if (isToday) Brush.verticalGradient(t.pop)
                                    else Brush.verticalGradient(listOf(t.b1, t.b2)),
                                )
                                .border(1.dp, t.glassLine, shape),
                        )
                    }
                }
                Box(Modifier.fillMaxWidth().height(1.dp).background(t.line))
                Spacer(Modifier.height(7.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    days.forEachIndexed { index, day ->
                        val isToday = day == today
                        Text(
                            formatter.format(day).uppercase(),
                            color = if (isToday) t.ink else t.ink3,
                            fontSize = 8.5.sp,
                            fontWeight = if (isToday) FontWeight.Bold else FontWeight.SemiBold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                StatCard(
                    value = "$streak ${s.t("dias")}",
                    label = s.t("Sequência"),
                    sub = s.t("recorde: {0}", best),
                    modifier = Modifier.weight(1f),
                    fire = true,
                )
                StatCard(
                    value = "${weekMinutes / 7} ${s.t("min")}",
                    label = s.t("Média"),
                    sub = s.t("por dia"),
                    modifier = Modifier.weight(1f),
                )
                StatCard(
                    value = "${data.quotes.size}",
                    label = s.t("Trechos"),
                    sub = s.t("salvos"),
                    modifier = Modifier.weight(1f),
                )
            }
        }

        item {
            val monthly = data.settings.booksGoalPeriod == "monthly"
            val pages = remember(data.habit.pagesByDay) { data.pagesThisYear() }
            val done = remember(data.books, data.settings.booksGoalPeriod) {
                data.booksDoneIn(data.settings.booksGoalPeriod)
            }
            val goalBooks = data.settings.booksGoal.coerceAtLeast(1)
            GlassCard(Modifier.fillMaxWidth(), corner = 22.dp) {
                Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                "$pages",
                                color = t.ink,
                                fontSize = 30.sp,
                                fontWeight = FontWeight.Bold,
                                lineHeight = 32.sp,
                                letterSpacing = (-1.3).sp,
                            )
                            Text(s.t("páginas lidas em {0}", today.year), color = t.ink3, fontSize = 10.sp)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Row(
                                Modifier
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(t.card2)
                                    .border(1.dp, t.line, RoundedCornerShape(11.dp))
                                    .padding(horizontal = 7.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                Icon(Icons.Rounded.Check, null, tint = t.rc1, modifier = Modifier.size(10.dp))
                                Text(
                                    s.t("{0} lidos", done),
                                    color = t.ink2,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            Spacer(Modifier.height(5.dp))
                            Text("$done/$goalBooks", color = t.ink, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                            Text(
                                s.t(if (monthly) "meta mensal" else "meta anual"),
                                color = t.ink3,
                                fontSize = 9.5.sp,
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(t.ink.copy(alpha = .10f)),
                    ) {
                        Box(
                            Modifier
                                .fillMaxWidth((done.toFloat() / goalBooks).coerceIn(0f, 1f))
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(4.dp))
                                .background(Brush.horizontalGradient(t.pop)),
                        )
                    }
                }
            }
        }

        item {
            GlassCard(Modifier.fillMaxWidth(), corner = 22.dp) {
                Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(s.t("Últimos 30 dias"), color = t.ink, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.weight(1f))
                        Text(s.t("{0} de {1} dias na meta", daysOnGoal(data, 30), 30), color = t.ink3, fontSize = 9.sp)
                    }
                    Spacer(Modifier.height(11.dp))
                    val cells = (29 downTo 0).map { offset ->
                        data.habit.secondsByDay[today.minusDays(offset.toLong()).toEpochDay().toString()] ?: 0L
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        cells.chunked(10).forEachIndexed { rowIndex, row ->
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                row.forEachIndexed { colIndex, seconds ->
                                    val level = when {
                                        seconds <= 0 -> 0
                                        seconds >= goal -> 3
                                        seconds >= goal / 2 -> 2
                                        else -> 1
                                    }
                                    val isTodayCell = rowIndex * 10 + colIndex == cells.lastIndex
                                    val shape = RoundedCornerShape(4.dp)
                                    Box(
                                        Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .clip(shape)
                                            .background(
                                                when (level) {
                                                    0 -> t.card2
                                                    else -> t.ink.copy(alpha = arrayOf(0f, .14f, .34f, .62f)[level])
                                                },
                                            )
                                            .border(
                                                width = if (isTodayCell) 1.5.dp else if (level == 0) 1.dp else 0.dp,
                                                color = if (isTodayCell) t.ink else t.line,
                                                shape = shape,
                                            ),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            GlassCard(Modifier.fillMaxWidth(), corner = 22.dp) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                listOf(t.b1.copy(alpha = .20f), t.b2.copy(alpha = .18f), t.b3.copy(alpha = .16f)),
                            ),
                        ),
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text(
                            s.t("Trecho da semana").uppercase(),
                            color = t.ink3,
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.6.sp,
                        )
                        Spacer(Modifier.height(9.dp))
                        if (lastQuote != null) {
                            Text(
                                "“${lastQuote.text}”",
                                color = t.ink,
                                fontFamily = NewsreaderFamily,
                                fontStyle = FontStyle.Italic,
                                fontSize = 15.5.sp,
                                lineHeight = 23.sp,
                                maxLines = 4,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(Modifier.height(10.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                val book = data.books.firstOrNull { it.id == lastQuote.bookId }
                                Text(book?.title.orEmpty(), color = t.ink3, fontSize = 9.5.sp, modifier = Modifier.weight(1f))
                                Row(
                                    Modifier
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(t.card)
                                        .border(1.dp, t.glassLine, RoundedCornerShape(14.dp))
                                        .pressable {
                                            val send = Intent(Intent.ACTION_SEND).apply {
                                                type = "text/plain"
                                                putExtra(Intent.EXTRA_TEXT, "“${lastQuote.text}”\n— ${book?.title.orEmpty()}")
                                            }
                                            runCatching { context.startActivity(Intent.createChooser(send, s.t("Compartilhar"))) }
                                        }
                                        .padding(horizontal = 11.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    Icon(Icons.Rounded.IosShare, null, tint = t.ink, modifier = Modifier.size(14.dp))
                                    Text(s.t("Compartilhar"), color = t.ink, fontSize = 9.5.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        } else {
                            Text(s.t("Nenhum trecho ainda."), color = t.ink3, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatCard(
    value: String,
    label: String,
    sub: String,
    modifier: Modifier = Modifier,
    fire: Boolean = false,
) {
    val t = LocalTints.current
    GlassCard(modifier, corner = 18.dp) {
        Column(Modifier.padding(horizontal = 12.dp, vertical = 11.dp)) {
            Text(
                label.uppercase(),
                color = t.ink3,
                fontSize = 8.5.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.1.sp,
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                if (fire) FlickerFire(modifier = Modifier.size(15.dp))
                Text(value, color = t.ink, fontSize = 17.sp, fontWeight = FontWeight.Bold, letterSpacing = (-.4).sp)
            }
            Text(sub, color = t.ink3, fontSize = 9.sp)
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
