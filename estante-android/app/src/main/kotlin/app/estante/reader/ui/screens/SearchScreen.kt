package app.estante.reader.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.estante.reader.i18n.LocalStrings
import app.estante.reader.model.AppData
import app.estante.reader.ui.AppViewModel
import app.estante.reader.ui.components.EmptyNote
import app.estante.reader.ui.components.GlassCard
import app.estante.reader.ui.components.pressable
import app.estante.reader.ui.theme.LocalTints
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

@Serializable
private data class GutendexResponse(val results: List<GutendexBook> = emptyList())

@Serializable
private data class GutendexBook(
    val id: Int,
    val title: String = "",
    val authors: List<GutendexAuthor> = emptyList(),
    val languages: List<String> = emptyList(),
    val formats: Map<String, String> = emptyMap(),
    val download_count: Int = 0,
)

@Serializable
private data class GutendexAuthor(val name: String = "")

@Composable
fun SearchScreen(data: AppData, vm: AppViewModel, onBack: () -> Unit) {
    val t = LocalTints.current
    val s = LocalStrings.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var query by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var results by remember { mutableStateOf<List<GutendexBook>>(emptyList()) }
    var searched by remember { mutableStateOf(false) }
    var downloading by remember { mutableStateOf<Int?>(null) }
    val gutLang = when (data.settings.lang) {
        "pt-BR", "pt-PT" -> "pt"
        "es" -> "es"
        "fr" -> "fr"
        else -> "en"
    }

    fun search() {
        if (query.isBlank() || loading) return
        loading = true
        error = null
        searched = true
        scope.launch {
            val response = withContext(Dispatchers.IO) {
                runCatching {
                    val url = "https://gutendex.com/books?search=" +
                        URLEncoder.encode(query.trim(), "UTF-8") +
                        "&languages=" + gutLang
                    val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                        connectTimeout = 12000
                        readTimeout = 12000
                        setRequestProperty("User-Agent", "Estante/1.0 (personal ebook reader)")
                    }
                    val text = conn.inputStream.bufferedReader().use { it.readText() }
                    Json { ignoreUnknownKeys = true }.decodeFromString<GutendexResponse>(text).results
                }
            }
            response.onSuccess { results = it }
                .onFailure { error = it.message ?: s.t("Sem internet agora") }
            loading = false
        }
    }

    fun download(book: GutendexBook) {
        val url = book.formats["application/epub+zip"] ?: return
        downloading = book.id
        scope.launch {
            val ok = withContext(Dispatchers.IO) {
                runCatching {
                    val file = File(context.cacheDir, "gutendex-${book.id}.epub")
                    val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                        connectTimeout = 20000
                        readTimeout = 60000
                        setRequestProperty("User-Agent", "Estante/1.0 (personal ebook reader)")
                    }
                    conn.inputStream.use { input -> file.outputStream().use { input.copyTo(it) } }
                    file
                }
            }
            ok.onSuccess { file ->
                vm.importFile(file)
                file.delete()
            }.onFailure { error = it.message }
            downloading = null
        }
    }

    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().padding(start = 8.dp, end = 20.dp, top = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) { Icon(Icons.Rounded.ArrowBack, s.t("Voltar"), tint = t.ink) }
            Column(Modifier.weight(1f)) {
                Text(s.t("Buscar livros"), color = t.ink, fontSize = 22.sp, fontWeight = FontWeight.Bold, letterSpacing = (-.6).sp)
                Text(s.t("Domínio público · Project Gutenberg"), color = t.ink3, fontSize = 9.5.sp)
            }
        }
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            TextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.weight(1f).clip(RoundedCornerShape(23.dp)),
                placeholder = { Text(s.t("Título ou autor"), color = t.ink3, fontSize = 13.sp) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { search() }),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = t.card,
                    unfocusedContainerColor = t.card,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    focusedTextColor = t.ink,
                    unfocusedTextColor = t.ink,
                    cursorColor = t.rc1,
                ),
            )
            Box(
                Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(t.pop))
                    .pressable { search() },
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Rounded.Search, s.t("Buscar"), tint = t.onPop, modifier = Modifier.size(21.dp))
            }
        }
        Text(
            s.t("Priorizando {0}", gutLang.uppercase()),
            color = t.ink3,
            fontSize = 9.5.sp,
            modifier = Modifier.padding(horizontal = 24.dp),
        )
        Spacer(Modifier.height(8.dp))

        when {
            loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = t.rc1)
            }
            error != null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                EmptyNote(error ?: s.t("Sem internet agora"))
            }
            searched && results.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                EmptyNote(s.t("Nenhum resultado"))
            }
            else -> LazyColumn(
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(results, key = { it.id }) { book ->
                    val inShelf = data.books.any { it.title.equals(book.title, ignoreCase = true) }
                    GlassCard(Modifier.fillMaxWidth(), corner = 18.dp) {
                        Row(
                            Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Box(
                                Modifier
                                    .size(width = 46.dp, height = 66.dp)
                                    .clip(RoundedCornerShape(topStart = 4.dp, bottomStart = 4.dp, topEnd = 9.dp, bottomEnd = 9.dp))
                                    .background(Brush.linearGradient(listOf(t.b2, t.b3))),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(book.title.take(1).uppercase(), color = t.onPop, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            }
                            Column(Modifier.weight(1f)) {
                                Text(book.title, color = t.ink, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                Text(book.authors.firstOrNull()?.name.orEmpty(), color = t.ink2, fontSize = 10.sp, maxLines = 1)
                                Text(
                                    "${book.languages.joinToString(", ")} · ${book.download_count} downloads",
                                    color = t.ink3,
                                    fontSize = 8.5.sp,
                                )
                            }
                            Row(
                                Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(if (inShelf) Brush.linearGradient(listOf(t.card2, t.card2)) else Brush.linearGradient(t.pop))
                                    .pressable(enabled = !inShelf && downloading == null) { download(book) }
                                    .padding(horizontal = 11.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                if (downloading == book.id) {
                                    CircularProgressIndicator(modifier = Modifier.size(12.dp), color = t.ink2, strokeWidth = 1.5.dp)
                                } else if (inShelf) {
                                    Icon(Icons.Rounded.Check, null, tint = t.ink2, modifier = Modifier.size(13.dp))
                                }
                                Text(
                                    when {
                                        downloading == book.id -> s.t("Baixando livro…")
                                        inShelf -> s.t("Na estante ✓")
                                        else -> s.t("Adicionar")
                                    },
                                    color = if (inShelf) t.ink2 else t.onPop,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
