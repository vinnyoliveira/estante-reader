package app.estante.reader.ui.screens

import android.text.Html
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
import androidx.compose.ui.focus.onFocusChanged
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
import app.estante.reader.ui.components.CalmPulse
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
    var fieldFocused by remember { mutableStateOf(false) }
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
                    val url = "https://gutendex.com/books/?search=" +
                        URLEncoder.encode(query.trim(), "UTF-8")
                    val gutendex = runCatching { fetchJson(url).results }.getOrNull().orEmpty()
                    val books = if (gutendex.isNotEmpty()) gutendex else searchGutenberg(query.trim())
                    books.sortedWith(
                        compareByDescending<GutendexBook> { it.languages.contains(gutLang) }
                            .thenByDescending { it.download_count },
                    )
                }
            }
            response.onSuccess { results = it }
                .onFailure { error = it.message ?: s.t("Sem internet agora") }
            loading = false
        }
    }

    fun download(book: GutendexBook) {
        val urls = buildList {
            book.formats.entries
                .firstOrNull { it.key.startsWith("application/epub+zip") }
                ?.value
                ?.let(::add)
            add("https://www.gutenberg.org/ebooks/${book.id}.epub3.images")
            add("https://www.gutenberg.org/ebooks/${book.id}.epub.images")
            add("https://www.gutenberg.org/ebooks/${book.id}.epub.noimages")
        }.distinct()
        downloading = book.id
        error = null
        scope.launch {
            val ok = withContext(Dispatchers.IO) {
                runCatching {
                    val file = File(context.cacheDir, "gutendex-${book.id}.epub")
                    downloadEpub(urls, file)
                    file
                }
            }
            ok.onSuccess { file ->
                vm.importFile(file, deleteAfter = true)
            }.onFailure {
                android.widget.Toast.makeText(
                    context,
                    it.message ?: s.t("Não consegui baixar este livro"),
                    android.widget.Toast.LENGTH_LONG,
                ).show()
            }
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
            Box(
                Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(23.dp))
                    .border(
                        1.dp,
                        if (fieldFocused) {
                            Brush.linearGradient(listOf(t.rc1, t.rc2, Color.Transparent))
                        } else {
                            Brush.linearGradient(listOf(t.line, t.line))
                        },
                        RoundedCornerShape(23.dp),
                    ),
            ) {
                TextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth().onFocusChanged { fieldFocused = it.isFocused },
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
            }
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
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CalmPulse(Modifier.width(140.dp))
                    Spacer(Modifier.height(10.dp))
                    Text(s.t("Buscando…"), color = t.ink3, fontSize = 10.sp)
                }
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
                                val meta = buildList {
                                    if (book.languages.isNotEmpty()) add(book.languages.joinToString(", ").uppercase())
                                    if (book.download_count > 0) add("${book.download_count} downloads")
                                    if (isEmpty()) add(s.t("Project Gutenberg"))
                                }.joinToString(" · ")
                                Text(meta, color = t.ink3, fontSize = 8.5.sp)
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

private fun fetchJson(url: String): GutendexResponse {
    val text = httpText(url, "application/json")
    return Json { ignoreUnknownKeys = true }.decodeFromString<GutendexResponse>(text)
}

private fun searchGutenberg(query: String): List<GutendexBook> {
    val url = "https://www.gutenberg.org/ebooks/search/?query=" +
        URLEncoder.encode(query, "UTF-8")
    val html = httpText(url, "text/html")
    val item = Regex(
        """<li class="booklink">.*?href="/ebooks/(\d+)".*?<span class="title">(.*?)</span>.*?<span class="subtitle">(.*?)</span>""",
        RegexOption.DOT_MATCHES_ALL,
    )
    return item.findAll(html).mapNotNull { match ->
        val id = match.groupValues[1].toIntOrNull() ?: return@mapNotNull null
        val rawTitle = Html.fromHtml(match.groupValues[2], Html.FROM_HTML_MODE_LEGACY).toString().trim()
        val language = when {
            rawTitle.contains("(Portuguese)", ignoreCase = true) -> "pt"
            rawTitle.contains("(Spanish)", ignoreCase = true) -> "es"
            rawTitle.contains("(French)", ignoreCase = true) -> "fr"
            rawTitle.contains("(German)", ignoreCase = true) -> "de"
            rawTitle.contains("(Italian)", ignoreCase = true) -> "it"
            rawTitle.contains("(English)", ignoreCase = true) -> "en"
            else -> ""
        }
        val title = rawTitle.replace(
            Regex("""\s*\((Portuguese|English|Spanish|French|German|Italian)\)\s*$""", RegexOption.IGNORE_CASE),
            "",
        )
        val author = Html.fromHtml(match.groupValues[3], Html.FROM_HTML_MODE_LEGACY).toString().trim()
        GutendexBook(
            id = id,
            title = title,
            authors = listOf(GutendexAuthor(author)),
            languages = listOfNotNull(language.ifBlank { null }),
            formats = mapOf("application/epub+zip" to "https://www.gutenberg.org/ebooks/$id.epub3.images"),
        )
    }.toList()
}

private fun httpText(url: String, accept: String): String {
    var conn: HttpURLConnection? = null
    try {
        conn = (URL(url).openConnection() as HttpURLConnection).apply {
            connectTimeout = 12000
            readTimeout = 18000
            instanceFollowRedirects = true
            setRequestProperty("User-Agent", "Estante/1.0 (personal ebook reader)")
            setRequestProperty("Accept", accept)
        }
        val code = conn.responseCode
        if (code !in 200..299) throw java.io.IOException("Servidor respondeu $code")
        return conn.inputStream.bufferedReader().use { it.readText() }
    } finally {
        conn?.disconnect()
    }
}

private fun downloadEpub(urls: List<String>, file: File): File {
    var last: Throwable? = null
    for (url in urls) {
        var conn: HttpURLConnection? = null
        try {
            conn = (URL(url).openConnection() as HttpURLConnection).apply {
                connectTimeout = 20000
                readTimeout = 90000
                instanceFollowRedirects = true
                setRequestProperty("User-Agent", "Estante/1.0 (personal ebook reader)")
            }
            if (conn.responseCode !in 200..299) {
                throw java.io.IOException("Gutenberg respondeu ${conn.responseCode}")
            }
            conn.inputStream.use { input -> file.outputStream().use { input.copyTo(it) } }
            if (!isZip(file)) throw java.io.IOException("O arquivo baixado não é um EPUB")
            return file
        } catch (t: Throwable) {
            last = t
            file.delete()
        } finally {
            conn?.disconnect()
        }
    }
    throw last ?: java.io.IOException("Este livro não tem EPUB disponível")
}

private fun isZip(file: File): Boolean {
    if (file.length() < 4L) return false
    return file.inputStream().use { input ->
        input.read() == 'P'.code && input.read() == 'K'.code
    }
}
