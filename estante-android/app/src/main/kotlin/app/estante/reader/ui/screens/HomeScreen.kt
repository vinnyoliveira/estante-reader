package app.estante.reader.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.TravelExplore
import androidx.compose.material.icons.rounded.ViewWeek
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.estante.reader.data.fractionOf
import app.estante.reader.i18n.LocalStrings
import app.estante.reader.model.AppData
import app.estante.reader.model.Book
import app.estante.reader.ui.AppViewModel
import app.estante.reader.ui.components.BookCover
import app.estante.reader.ui.components.EmptyNote
import app.estante.reader.ui.components.FlickerFire
import app.estante.reader.ui.components.GlassCard
import app.estante.reader.ui.components.estanteCardShadow
import app.estante.reader.ui.components.MarqueeTicker
import app.estante.reader.ui.components.ProgressRing
import app.estante.reader.ui.components.pressable
import app.estante.reader.ui.components.shorten
import app.estante.reader.ui.theme.LocalTints
import kotlinx.coroutines.launch
import kotlin.math.ln
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    data: AppData,
    todaySeconds: Long,
    streak: Int,
    onOpenBook: (Book) -> Unit,
    onSearch: () -> Unit,
    onRemoveBook: (String) -> Unit,
) {
    val t = LocalTints.current
    val s = LocalStrings.current
    val context = LocalContext.current
    val books = data.books
    val inProgress = books.count {
        val f = data.fractionOf(it.id)
        f > 0.01f && f < 0.9f
    }
    val continueBook = data.lastId?.let { id -> books.firstOrNull { it.id == id } }
        ?: books.firstOrNull { data.fractionOf(it.id) in 0.01f..0.9f }
        ?: books.firstOrNull()
    val todayMinutes = (todaySeconds / 60).toInt()
    val goal = data.settings.goal
    val progress = (todaySeconds.toFloat() / (goal * 60f)).coerceIn(0f, 1f)
    var detailsBook by remember { mutableStateOf<Book?>(null) }
    var confirmRemove by remember { mutableStateOf(false) }
    var shelfMode by rememberSaveable { mutableStateOf("covers") }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()

    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 96.dp),
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(s.t("A sua"), color = t.ink, fontSize = 30.sp, fontWeight = FontWeight.Bold, lineHeight = 31.sp, letterSpacing = (-1.2).sp)
                        Text(s.t("biblioteca"), color = t.ink, fontSize = 30.sp, fontWeight = FontWeight.Bold, lineHeight = 31.sp, letterSpacing = (-1.2).sp)
                    }
                    Row(
                        Modifier
                            .clip(RoundedCornerShape(18.dp))
                            .background(t.card)
                            .border(1.dp, t.glassLine, RoundedCornerShape(18.dp))
                            .padding(horizontal = 11.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        FlickerFire(modifier = Modifier.size(19.dp))
                        Column {
                            Text("$streak ${s.t("dias")}", color = t.ink, fontSize = 12.sp, fontWeight = FontWeight.Bold, lineHeight = 13.sp)
                            Text(s.t("seguidos").uppercase(), color = t.ink3, fontSize = 7.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.2.sp)
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    s.t("{0} livros · {1} em andamento", books.size, inProgress),
                    color = t.ink3,
                    fontSize = 11.sp,
                )
                Spacer(Modifier.height(16.dp))
            }

            item {
                if (books.isNotEmpty()) {
                    Fan(books, data, onOpenBook)
                } else {
                    Box(Modifier.fillMaxWidth().height(140.dp), contentAlignment = Alignment.Center) {
                        EmptyNote(s.t("Nenhum livro na estante. Importe um EPUB ou busque um clássico."))
                    }
                }
                Spacer(Modifier.height(18.dp))
            }

            if (continueBook != null && data.fractionOf(continueBook.id) > 0.005f) {
                item {
                    ContinueCard(continueBook, data.fractionOf(continueBook.id), onOpenBook)
                    Spacer(Modifier.height(14.dp))
                }
            }

            item {
                    MarqueeTicker(
                    listOf(
                        "${s.t("Meta diária")}: $goal min",
                        s.t("{0} dias seguidos", streak),
                        s.t("{0} trechos salvos", data.quotes.size),
                        s.t("{0} livros", books.size),
                    ),
                )
                Spacer(Modifier.height(14.dp))
            }

            item {
                GlassCard(Modifier.fillMaxWidth(), corner = 26.dp) {
                    Row(
                        Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        ProgressRing(progress = progress, size = 62.dp, stroke = 5.dp) {
                            Text(
                                "$todayMinutes/$goal",
                                color = t.ink,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Column(Modifier.weight(1f)) {
                            Text(
                                if (progress >= 1f) s.t("Meta batida") else s.t("Faltam {0} minutos", (goal - todayMinutes).coerceAtLeast(0)),
                                color = t.ink,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                s.t("Hoje: {0} de {1} min", todayMinutes, goal),
                                color = t.ink3,
                                fontSize = 11.sp,
                            )
                        }
                    }
                }
                Spacer(Modifier.height(22.dp))
            }

            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(s.t("Na estante"), color = t.ink, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(8.dp))
                    Text("${books.size}", color = t.ink3, fontSize = 11.sp)
                    Spacer(Modifier.weight(1f))
                    IconButton(onClick = { shelfMode = "covers" }) {
                        Icon(
                            Icons.Rounded.GridView,
                            s.t("Ver capas"),
                            tint = if (shelfMode == "covers") t.ink else t.ink3,
                            modifier = Modifier.size(19.dp),
                        )
                    }
                    IconButton(onClick = { shelfMode = "spines" }) {
                        Icon(
                            Icons.Rounded.ViewWeek,
                            s.t("Ver lombadas"),
                            tint = if (shelfMode == "spines") t.ink else t.ink3,
                            modifier = Modifier.size(19.dp),
                        )
                    }
                    IconButton(onClick = onSearch) {
                        Icon(Icons.Rounded.Search, s.t("Buscar livros"), tint = t.ink2, modifier = Modifier.size(21.dp))
                    }
                }
                Spacer(Modifier.height(10.dp))
                if (books.isEmpty()) {
                    EmptyNote(s.t("Sua estante está vazia. Toque em + para importar um EPUB."))
                } else if (shelfMode == "covers") {
                    ShelfCovers(
                        books = books,
                        data = data,
                        onOpen = onOpenBook,
                        onDetails = { book -> detailsBook = book; confirmRemove = false },
                    )
                } else {
                    Shelf3D(
                        books = books,
                        data = data,
                        onOpen = onOpenBook,
                        onDetails = { book -> detailsBook = book; confirmRemove = false },
                    )
                }
                Spacer(Modifier.height(20.dp))
            }
        }
    }

    detailsBook?.let { book ->
        ModalBottomSheet(
            onDismissRequest = { detailsBook = null },
            sheetState = sheetState,
            containerColor = t.bg,
            dragHandle = null,
        ) {
            BookDetailsSheet(
                book = book,
                data = data,
                confirmRemove = confirmRemove,
                onConfirmRemove = { confirmRemove = true },
                onOpen = {
                    detailsBook = null
                    onOpenBook(book)
                },
                onFind = {
                    val query = java.net.URLEncoder.encode("${book.title} ${book.author}", "UTF-8")
                    runCatching {
                        context.startActivity(
                            android.content.Intent(
                                android.content.Intent.ACTION_VIEW,
                                android.net.Uri.parse("https://openlibrary.org/search?q=$query"),
                            ),
                        )
                    }
                },
                onRemove = {
                    onRemoveBook(book.id)
                    detailsBook = null
                },
                onDismiss = { detailsBook = null },
            )
        }
    }
}

@Composable
private fun Fan(books: List<Book>, data: AppData, onOpen: (Book) -> Unit) {
    val t = LocalTints.current
    Box(Modifier.fillMaxWidth().height(216.dp)) {
        Box(
            Modifier
                .offset(x = 10.dp, y = 10.dp)
                .fillMaxWidth()
                .padding(end = 10.dp)
                .height(200.dp)
                .clip(
                    RoundedCornerShape(
                        topStart = 120.dp,
                        topEnd = 120.dp,
                        bottomStart = 60.dp,
                        bottomEnd = 60.dp,
                    ),
                )
                .background(
                    Brush.linearGradient(
                        listOf(
                            t.b1.copy(alpha = .24f),
                            t.b2.copy(alpha = .24f),
                            t.b3.copy(alpha = .20f),
                        ),
                    ),
                ),
        )
        if (books.isNotEmpty()) {
            WobbleCover(books[0], data, -8f, 0, 12.dp, 26.dp, 98.dp, 146.dp, onOpen)
        }
        if (books.size > 1) {
            WobbleCover(books[1], data, 3f, 600, 104.dp, 8.dp, 106.dp, 156.dp, onOpen)
        }
        if (books.size > 2) {
            WobbleCover(books[2], data, -3f, 1200, 208.dp, 32.dp, 88.dp, 136.dp, onOpen)
        }
        Box(
            Modifier
                .offset(x = 250.dp, y = 146.dp)
                .size(50.dp)
                .clip(CircleShape)
                .background(t.card)
                .border(1.dp, t.glassLine, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                "+${(books.size - 3).coerceAtLeast(0)}",
                color = t.ink2,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun WobbleCover(
    book: Book,
    data: AppData,
    baseRotation: Float,
    delayMs: Int,
    x: androidx.compose.ui.unit.Dp,
    y: androidx.compose.ui.unit.Dp,
    width: androidx.compose.ui.unit.Dp,
    height: androidx.compose.ui.unit.Dp,
    onOpen: (Book) -> Unit,
) {
    val infinite = rememberInfiniteTransition(label = "wobble$delayMs")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(8000, easing = androidx.compose.animation.core.FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
            initialStartOffset = androidx.compose.animation.core.StartOffset(delayMs),
        ),
        label = "wobble",
    )
    Box(
        Modifier
            .offset(x = x, y = y)
            .graphicsLayer {
                rotationZ = baseRotation + 2f * phase
                translationY = -6.dp.toPx() * phase
            }
            .pressable { onOpen(book) },
    ) {
        BookCover(
            book = book,
            width = width,
            height = height,
            progress = data.fractionOf(book.id),
            titleSp = 9f,
        )
    }
}

@Composable
private fun ContinueCard(book: Book, fraction: Float, onOpen: (Book) -> Unit) {
    val t = LocalTints.current
    val s = LocalStrings.current
    val radius = if (t.hardShadow) 8.dp else 28.dp
    val shape = RoundedCornerShape(radius)
    val infinite = rememberInfiniteTransition(label = "continueHue")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(9000, easing = androidx.compose.animation.core.FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "hue",
    )
    Row(
        Modifier
            .fillMaxWidth()
            .height(86.dp)
            .estanteCardShadow(t, shape, radius, hardOffset = 6.dp)
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = t.pop,
                    start = Offset(-260f + phase * 520f, 0f),
                    end = Offset(260f + phase * 520f, 600f),
                ),
            )
            .pressable { onOpen(book) }
            .padding(start = 11.dp, end = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        BookCover(book, width = 54.dp, height = 60.dp, radius = 14.dp, showTitle = true, showProgress = false, titleSp = 8f)
        Column(Modifier.weight(1f)) {
            Text(s.t("Continuar").uppercase(), color = t.onPop.copy(alpha = .72f), fontSize = 8.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
            Text(book.title, color = t.onPop, fontSize = 14.5.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                "${(fraction * 100).roundToInt()}% · ${book.author}",
                color = t.onPop.copy(alpha = .72f),
                fontSize = 9.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Box(
            Modifier.size(44.dp).clip(CircleShape).background(Color.White.copy(alpha = .92f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Rounded.PlayArrow, s.t("Retomar leitura de {0}", book.title), tint = Color(0xFF1A1226), modifier = Modifier.size(24.dp))
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ShelfCovers(
    books: List<Book>,
    data: AppData,
    onOpen: (Book) -> Unit,
    onDetails: (Book) -> Unit,
) {
    val t = LocalTints.current
    LazyRow(horizontalArrangement = Arrangement.spacedBy(11.dp)) {
        items(books, key = { it.id }) { book ->
            Column(
                Modifier
                    .width(96.dp)
                    .combinedClickable(
                        onClick = { onOpen(book) },
                        onLongClick = { onDetails(book) },
                    ),
            ) {
                BookCover(
                    book = book,
                    width = 96.dp,
                    height = 134.dp,
                    progress = data.fractionOf(book.id),
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    book.title,
                    color = t.ink,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    book.author,
                    color = t.ink3,
                    fontSize = 9.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun Shelf3D(
    books: List<Book>,
    data: AppData,
    onOpen: (Book) -> Unit,
    onDetails: (Book) -> Unit,
) {
    val t = LocalTints.current
    Column {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            items(books, key = { it.id }) { book ->
                val fraction = data.fractionOf(book.id)
                val thickness = (ln((book.pageCount.coerceAtLeast(40) / 40f)) * 2.4f + 2.5f)
                    .coerceIn(3f, 14f)
                val w = (thickness * 2.2f + 18f).dp
                Box(
                    Modifier
                        .width(w)
                        .height(152.dp)
                        .clip(RoundedCornerShape(topStart = 2.dp, topEnd = 4.dp, bottomEnd = 3.dp, bottomStart = 2.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(book.c1), Color(book.c2), Color(book.c1)),
                            ),
                        )
                        .border(1.dp, Color.White.copy(alpha = .18f), RoundedCornerShape(3.dp))
                        .combinedClickable(
                            onClick = { onOpen(book) },
                            onLongClick = { onDetails(book) },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        book.title,
                        color = Color.White.copy(alpha = .9f),
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .graphicsLayer { rotationZ = -90f }
                            .width(146.dp),
                        textAlign = TextAlign.Center,
                    )
                    Box(
                        Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .height(3.dp)
                            .background(t.rc2.copy(alpha = .55f))
                            .graphicsLayer { scaleX = fraction.coerceAtLeast(.02f); transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0f, .5f) },
                    )
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(t.ink.copy(alpha = .10f)),
        )
    }
}

@Composable
private fun BookDetailsSheet(
    book: Book,
    data: AppData,
    confirmRemove: Boolean,
    onConfirmRemove: () -> Unit,
    onOpen: () -> Unit,
    onFind: () -> Unit,
    onRemove: () -> Unit,
    onDismiss: () -> Unit,
) {
    val t = LocalTints.current
    val s = LocalStrings.current
    val fraction = data.fractionOf(book.id)
    Column(Modifier.padding(20.dp)) {
        Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            BookCover(book, width = 64.dp, height = 92.dp, radius = 12.dp, showProgress = false)
            Column(Modifier.weight(1f)) {
                Text(book.title, color = t.ink, fontSize = 18.sp, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(book.author, color = t.ink2, fontSize = 11.sp)
                Spacer(Modifier.height(6.dp))
                Text(
                    s.t("{0} capítulos · {1}% lido", book.chapters.size, (fraction * 100).roundToInt()),
                    color = t.ink3,
                    fontSize = 9.sp,
                )
                Spacer(Modifier.height(6.dp))
                if (book.finished) {
                    Text(s.t("Concluído"), color = t.rc1, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
            IconButton(onClick = onDismiss) { Icon(Icons.Rounded.Close, s.t("Fechar"), tint = t.ink3) }
        }
        Spacer(Modifier.height(14.dp))
        Text(book.description.ifBlank { s.t("Sem descrição.") }, color = t.ink2, fontSize = 12.sp, lineHeight = 18.sp, maxLines = 6, overflow = TextOverflow.Ellipsis)
        Spacer(Modifier.height(18.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                Modifier
                    .weight(1f)
                    .height(48.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Brush.linearGradient(t.pop))
                    .pressable { onOpen() },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Icon(Icons.Rounded.MenuBook, null, tint = t.onPop, modifier = Modifier.size(19.dp))
                Spacer(Modifier.width(7.dp))
                Text(s.t("Abrir"), color = t.onPop, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
            Row(
                Modifier
                    .height(48.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(t.card)
                    .border(1.dp, t.line, RoundedCornerShape(24.dp))
                    .pressable { onFind() }
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Icon(Icons.Rounded.TravelExplore, null, tint = t.ink2, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(s.t("Encontrar"), color = t.ink2, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(
            Modifier
                .fillMaxWidth()
                .height(44.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(if (confirmRemove) Color(0xFFE5372B) else t.card2)
                .pressable { if (confirmRemove) onRemove() else onConfirmRemove() },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(Icons.Rounded.Delete, null, tint = if (confirmRemove) Color.White else Color(0xFFE5372B), modifier = Modifier.size(17.dp))
            Spacer(Modifier.width(6.dp))
            Text(
                if (confirmRemove) s.t("Confirmar?") else s.t("Remover da estante"),
                color = if (confirmRemove) Color.White else Color(0xFFE5372B),
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }
        Spacer(Modifier.height(24.dp))
    }
}
