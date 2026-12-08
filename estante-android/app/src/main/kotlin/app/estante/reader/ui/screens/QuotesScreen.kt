package app.estante.reader.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.IosShare
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.estante.reader.i18n.LocalStrings
import app.estante.reader.model.AppData
import app.estante.reader.model.Quote
import app.estante.reader.ui.AppViewModel
import app.estante.reader.ui.components.EmptyNote
import app.estante.reader.ui.components.GlassCard
import app.estante.reader.ui.components.pressable
import app.estante.reader.ui.theme.LocalTints
import app.estante.reader.ui.theme.NewsreaderFamily
import kotlin.math.roundToInt

@Composable
fun QuotesScreen(data: AppData, vm: AppViewModel) {
    val t = LocalTints.current
    val s = LocalStrings.current
    val context = LocalContext.current
    val quotes = data.quotes.sortedByDescending { it.createdAt }
    var tab by remember { mutableIntStateOf(0) }
    val filtered = when (tab) {
        1 -> quotes.filter { it.bookId == data.lastId }
        2 -> quotes.filter { it.box >= 2 }
        else -> quotes
    }
    val featured = filtered.firstOrNull()

    LazyColumn(
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(s.t("Trechos"), color = t.ink, fontSize = 30.sp, fontWeight = FontWeight.Bold, lineHeight = 31.sp, letterSpacing = (-1.2).sp)
                    Text(
                        s.t("{0} guardados · {1} neste livro", quotes.size, quotes.count { it.bookId == data.lastId }),
                        color = t.ink3,
                        fontSize = 11.sp,
                    )
                }
                val streak = vm.streak()
                Row(
                    Modifier
                        .clip(RoundedCornerShape(18.dp))
                        .background(t.card)
                        .border(1.dp, t.glassLine, RoundedCornerShape(18.dp))
                        .padding(horizontal = 11.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(Icons.Rounded.LocalFireDepartment, null, tint = Color(0xFFFF8C28), modifier = Modifier.size(19.dp))
                    Column {
                        Text("$streak ${s.t("dias")}", color = t.ink, fontSize = 12.sp, fontWeight = FontWeight.Bold, lineHeight = 13.sp)
                        Text(s.t("seguidos").uppercase(), color = t.ink3, fontSize = 7.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.2.sp)
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                QuoteTab(s.t("Todos"), tab == 0) { tab = 0 }
                QuoteTab(s.t("Deste livro"), tab == 1) { tab = 1 }
                QuoteTab(s.t("Favoritos"), tab == 2) { tab = 2 }
            }
            Spacer(Modifier.height(6.dp))
        }

        if (filtered.isEmpty()) {
            item {
                EmptyNote(
                    s.t("Nenhum trecho ainda. No leitor, toque no ícone de citação para guardar a página."),
                    Modifier.padding(top = 50.dp),
                )
            }
        } else {
            item {
                QuoteFan(quotes = filtered, data = data)
                Spacer(Modifier.height(4.dp))
                featured?.let { quote ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            Modifier
                                .weight(1f)
                                .height(50.dp)
                                .clip(RoundedCornerShape(25.dp))
                                .background(Brush.linearGradient(t.pop))
                                .pressable { share(context, data, quote, s.t("Compartilhar")) },
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            Icon(Icons.Rounded.IosShare, null, tint = t.onPop, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(7.dp))
                            Text(s.t("Compartilhar cartão"), color = t.onPop, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                        }
                        Row(
                            Modifier
                                .height(50.dp)
                                .clip(RoundedCornerShape(25.dp))
                                .background(t.card)
                                .border(1.dp, t.line, RoundedCornerShape(25.dp))
                                .pressable { copy(context, quote, s.t("Texto copiado"), s.t("Não foi possível copiar")) }
                                .padding(horizontal = 15.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            Icon(Icons.Rounded.ContentCopy, null, tint = t.ink2, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(s.t("Copiar texto"), color = t.ink2, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
                Text(s.t("Todos os trechos").uppercase(), color = t.ink3, fontSize = 8.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.6.sp)
            }
            items(filtered, key = { it.id }) { quote ->
                QuoteCard(
                    quote = quote,
                    data = data,
                    onDelete = { vm.removeQuote(quote.id) },
                )
            }
        }
    }
}

@Composable
private fun QuoteTab(text: String, selected: Boolean, onClick: () -> Unit) {
    val t = LocalTints.current
    Row(
        Modifier
            .clip(RoundedCornerShape(17.dp))
            .background(if (selected) Brush.linearGradient(t.pop) else Brush.linearGradient(listOf(t.card, t.card)))
            .border(1.dp, if (selected) Color.Transparent else t.line, RoundedCornerShape(17.dp))
            .pressable { onClick() }
            .padding(horizontal = 13.dp, vertical = 8.dp),
    ) {
        Text(text, color = if (selected) t.onPop else t.ink2, fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun QuoteFan(quotes: List<Quote>, data: AppData) {
    val t = LocalTints.current
    Box(Modifier.fillMaxWidth().height(310.dp)) {
        if (quotes.size > 1) {
            Box(
                Modifier
                    .align(Alignment.CenterStart)
                    .graphicsLayer { rotationZ = -9f }
                    .padding(start = 6.dp),
            ) {
                FanCard(quotes[1], data, Brush.linearGradient(listOf(t.card, t.card)), t.ink, 220.dp, 278.dp)
            }
        }
        if (quotes.size > 2) {
            Box(
                Modifier
                    .align(Alignment.CenterEnd)
                    .graphicsLayer { rotationZ = 7f }
                    .padding(end = 6.dp),
            ) {
                FanCard(quotes[2], data, Brush.linearGradient(listOf(t.card, t.card)), t.ink, 220.dp, 278.dp)
            }
        }
        Box(Modifier.align(Alignment.Center)) {
            FanCard(
                quote = quotes[0],
                data = data,
                background = Brush.linearGradient(t.pop),
                textColor = Color.White,
                width = 244.dp,
                height = 292.dp,
                gradient = true,
            )
        }
    }
}

@Composable
private fun FanCard(
    quote: Quote,
    data: AppData,
    background: Brush,
    textColor: Color,
    width: androidx.compose.ui.unit.Dp,
    height: androidx.compose.ui.unit.Dp,
    gradient: Boolean = false,
) {
    val book = data.books.firstOrNull { it.id == quote.bookId }
    Column(
        Modifier
            .size(width, height)
            .clip(RoundedCornerShape(26.dp))
            .background(background)
            .padding(22.dp),
    ) {
        Text("“", color = textColor.copy(alpha = .55f), fontSize = 40.sp, fontFamily = NewsreaderFamily, lineHeight = 34.sp)
        Spacer(Modifier.height(6.dp))
        Text(
            quote.text,
            color = textColor,
            fontFamily = NewsreaderFamily,
            fontStyle = FontStyle.Normal,
            fontSize = 15.sp,
            lineHeight = 21.sp,
            maxLines = 6,
            overflow = TextOverflow.Ellipsis,
            style = androidx.compose.ui.text.TextStyle(
                shadow = if (gradient) Shadow(Color.Black.copy(alpha = .22f), Offset(0f, 1f), 2f) else null,
            ),
        )
        Spacer(Modifier.weight(1f))
        Text(
            "${book?.title.orEmpty()} · ${quote.chapterTitle}".uppercase(),
            color = textColor.copy(alpha = .72f),
            fontSize = 8.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.2.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun QuoteCard(quote: Quote, data: AppData, onDelete: () -> Unit) {
    val t = LocalTints.current
    val s = LocalStrings.current
    val context = LocalContext.current
    val book = data.books.firstOrNull { it.id == quote.bookId }
    GlassCard(Modifier.fillMaxWidth(), corner = 24.dp) {
        Column(Modifier.padding(16.dp)) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Brush.linearGradient(t.hl)),
            )
            Spacer(Modifier.height(12.dp))
            Text(
                quote.text,
                color = t.ink,
                fontFamily = NewsreaderFamily,
                fontStyle = FontStyle.Italic,
                fontSize = 15.sp,
                lineHeight = 21.sp,
                maxLines = 6,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(book?.title ?: s.t("Livro"), color = t.ink2, fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                    Text(
                        quote.chapterTitle.ifBlank { s.t("Capítulo {0}", quote.chapter + 1) },
                        color = t.ink3,
                        fontSize = 9.sp,
                        maxLines = 1,
                    )
                }
                IconButton(onClick = { copy(context, quote, s.t("Texto copiado"), s.t("Não foi possível copiar")) }) {
                    Icon(Icons.Rounded.ContentCopy, s.t("Copiar texto"), tint = t.ink2, modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = { share(context, data, quote, s.t("Compartilhar")) }) {
                    Icon(Icons.Rounded.IosShare, s.t("Compartilhar"), tint = t.ink2, modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Rounded.Delete, s.t("Remover"), tint = t.ink2, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

private fun copy(context: Context, quote: Quote, ok: String, fail: String) {
    runCatching {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("Trecho", quote.text))
        Toast.makeText(context, ok, Toast.LENGTH_SHORT).show()
    }.onFailure { Toast.makeText(context, fail, Toast.LENGTH_SHORT).show() }
}

private fun share(context: Context, data: AppData, quote: Quote, chooser: String) {
    val book = data.books.firstOrNull { it.id == quote.bookId }
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, "“${quote.text}”\n— ${book?.title.orEmpty()}")
    }
    runCatching { context.startActivity(Intent.createChooser(send, chooser)) }
}
