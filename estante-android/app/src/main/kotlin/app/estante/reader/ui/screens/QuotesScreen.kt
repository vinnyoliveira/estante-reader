package app.estante.reader.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.IosShare
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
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
    val quotes = data.quotes.sortedByDescending { it.createdAt }
    LazyColumn(
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(s.t("Trechos"), color = t.ink, fontSize = 30.sp, fontWeight = FontWeight.Bold, lineHeight = 31.sp, letterSpacing = (-1.2).sp)
            Text("${quotes.size} ${s.t("salvos")}", color = t.ink3, fontSize = 11.sp)
            Spacer(Modifier.height(8.dp))
        }
        if (quotes.isEmpty()) {
            item { EmptyNote(s.t("Nenhum trecho ainda. No leitor, toque no ícone de citação para guardar a página."), Modifier.padding(top = 30.dp)) }
        } else {
            items(quotes, key = { it.id }) { quote ->
                QuoteCard(quote, data, onDelete = { vm.removeQuote(quote.id) })
            }
        }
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
                IconButton(onClick = {
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    clipboard.setPrimaryClip(ClipData.newPlainText("Trecho", quote.text))
                    Toast.makeText(context, s.t("Texto copiado"), Toast.LENGTH_SHORT).show()
                }) { Icon(Icons.Rounded.ContentCopy, s.t("Copiar texto"), tint = t.ink2, modifier = Modifier.size(18.dp)) }
                IconButton(onClick = {
                    val send = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, "“${quote.text}”\n— ${book?.title.orEmpty()}")
                    }
                    context.startActivity(Intent.createChooser(send, s.t("Compartilhar")))
                }) { Icon(Icons.Rounded.IosShare, s.t("Compartilhar"), tint = t.ink2, modifier = Modifier.size(18.dp)) }
                IconButton(onClick = onDelete) { Icon(Icons.Rounded.Delete, s.t("Remover"), tint = t.ink2, modifier = Modifier.size(18.dp)) }
            }
        }
    }
}
