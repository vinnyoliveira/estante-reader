package app.estante.reader.ui.screens

import android.widget.Toast
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.estante.reader.epub.Page
import app.estante.reader.epub.Paginator
import app.estante.reader.i18n.LocalStrings
import app.estante.reader.model.AppData
import app.estante.reader.model.BlockType
import app.estante.reader.model.Book
import app.estante.reader.ui.AppViewModel
import app.estante.reader.ui.components.ProgressRing
import app.estante.reader.ui.components.pressable
import app.estante.reader.ui.theme.LocalTints
import app.estante.reader.ui.theme.ReaderStyles
import app.estante.reader.ui.theme.Spacings
import app.estante.reader.ui.theme.faceFamily
import androidx.compose.ui.text.TextLayoutResult
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ReaderScreen(book: Book, data: AppData, vm: AppViewModel, onBack: () -> Unit) {
    if (book.chapters.isEmpty()) {
        LaunchedEffect(Unit) { onBack() }
        return
    }
    val t = LocalTints.current
    val s = LocalStrings.current
    val settings = data.settings
    val style = ReaderStyles.firstOrNull { it.id == settings.style } ?: ReaderStyles[0]
    val bg = style.bg ?: t.bg
    val ink = style.ink ?: t.ink
    val ink2 = style.ink2 ?: t.ink2
    val accent1 = style.rc1 ?: t.rc1
    val accent2 = style.rc2 ?: t.rc2
    val spacing = Spacings.firstOrNull { it.first == settings.spacing } ?: Spacings[1]
    val lineFactor = spacing.third.first
    val gapEm = spacing.third.second
    val scale = settings.fontScale
    val bodySize = 18f * scale
    val family = faceFamily(settings.face)
    val weight = FontWeight(style.weight)
    val body = TextStyle(
        fontFamily = family,
        fontSize = bodySize.sp,
        lineHeight = (bodySize * lineFactor).sp,
        color = ink,
        fontWeight = weight,
        letterSpacing = 0.1.sp,
    )
    val heading = TextStyle(
        fontFamily = family,
        fontSize = (30f * scale).sp,
        lineHeight = (33f * scale).sp,
        color = ink,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = (-0.3).sp,
    )
    val quoteStyle = body.copy(color = ink2, fontStyle = FontStyle.Italic)

    val saved = data.progress[book.id]
    var chapterIndex by remember(book.id) { mutableIntStateOf((saved?.chapter ?: 0).coerceIn(0, book.chapters.lastIndex)) }
    var anchor by remember(book.id) { mutableIntStateOf(saved?.offset ?: 0) }
    var pageIndex by remember(book.id) { mutableIntStateOf(0) }
    var showAppearance by remember { mutableStateOf(false) }
    var showToc by remember { mutableStateOf(false) }
    var focusMode by remember { mutableStateOf(settings.focus) }
    var sessionSeconds by remember { mutableIntStateOf(0) }
    var tocTab by remember { mutableIntStateOf(0) }
    var pageCount by remember { mutableIntStateOf(0) }
    val context = LocalContext.current
    val chapter = book.chapters[chapterIndex]
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val sweep = remember { Animatable(0f) }
    val before = remember(chapterIndex) { book.chapters.take(chapterIndex).sumOf { it.charCount } }
    val gapPx = with(density) { (bodySize * gapEm).dp.toPx() }
    val bodyLinePx = with(density) { (bodySize * lineFactor).sp.toPx() }

    DisposableEffect(book.id) {
        vm.openBook(book.id)
        onDispose { vm.closeReader() }
    }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            sessionSeconds++
        }
    }
    LaunchedEffect(pageIndex, chapterIndex) {
        sweep.snapTo(0f)
        sweep.animateTo(1f, tween(620, easing = FastOutSlowInEasing))
        sweep.snapTo(0f)
    }

    val styleFor = { type: BlockType ->
        when (type) {
            BlockType.Heading -> heading
            BlockType.Quote -> quoteStyle
            else -> body
        }
    }

    Box(Modifier.fillMaxSize().background(bg)) {
        Column(Modifier.fillMaxSize()) {
            ReaderTopBar(
                title = chapter.title.ifBlank { s.t("Capítulo {0}", chapterIndex + 1) },
                progress = ((before + anchor).toFloat() / book.totalChars.coerceAtLeast(1)).coerceIn(0f, 1f),
                ink = ink,
                ink2 = ink2,
                accent1 = accent1,
                accent2 = accent2,
                marked = data.marks.any { it.bookId == book.id && it.chapter == chapterIndex },
                sessionSeconds = sessionSeconds,
                visible = !focusMode,
                onBack = onBack,
                onBookmark = {
                    val added = vm.toggleMark(book, chapterIndex, anchor, textAt(chapter.blocks, anchor, 180))
                    Toast.makeText(context, s.t(if (added) "Marcador salvo" else "Marcador removido"), Toast.LENGTH_SHORT).show()
                },
                onQuote = {
                    vm.addQuote(book, chapterIndex, anchor, textAt(chapter.blocks, anchor, 220))
                    Toast.makeText(context, s.t("Trecho salvo"), Toast.LENGTH_SHORT).show()
                },
                onToc = { showToc = true },
            )

            BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
                val widthPx = with(LocalDensity.current) { (maxWidth - 52.dp).roundToPx() }
                val heightPx = with(LocalDensity.current) { (maxHeight - 16.dp).roundToPx() }
                val pages = remember(chapterIndex, widthPx, heightPx, settings.face, settings.fontScale, settings.spacing, settings.style, bg) {
                    Paginator.paginate(
                        chapterIndex = chapterIndex,
                        chapter = chapter,
                        measurer = measurer,
                        width = widthPx,
                        height = heightPx,
                        body = body,
                        heading = heading,
                        quote = quoteStyle,
                        blockGapPx = gapPx,
                        bodyLinePx = bodyLinePx,
                    )
                }
                LaunchedEffect(pages) {
                    pageCount = pages.size
                    if (pages.isNotEmpty()) {
                        pageIndex = pages.indexOfLast { it.offset <= anchor }.coerceAtLeast(0)
                    }
                }
                val page = pages.getOrNull(pageIndex.coerceIn(0, (pages.size - 1).coerceAtLeast(0)))

                if (page == null) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(s.t("Este EPUB não tem capítulos legíveis"), color = ink2, fontSize = 13.sp)
                    }
                } else {
                    LaunchedEffect(pages, pageIndex, chapterIndex) {
                        anchor = page.offset
                        val finished = chapterIndex == book.chapters.lastIndex && pageIndex == pages.lastIndex
                        vm.setProgress(book, chapterIndex, page.offset, finished)
                    }
                    Box(
                        Modifier
                            .fillMaxSize()
                            .clipToBounds()
                            .padding(horizontal = 26.dp, vertical = 8.dp)
                            .pointerInput(pages, pageIndex, chapterIndex) {
                                detectTapGestures { offset ->
                                    val w = size.width.toFloat()
                                    when {
                                        offset.x < w * .28f -> {
                                            if (pageIndex > 0) pageIndex-- else if (chapterIndex > 0) {
                                                chapterIndex--; anchor = Int.MAX_VALUE; pageIndex = 0
                                            }
                                        }
                                        offset.x > w * .72f -> {
                                            if (pageIndex < pages.lastIndex) pageIndex++
                                            else if (chapterIndex < book.chapters.lastIndex) {
                                                chapterIndex++; anchor = 0; pageIndex = 0
                                            }
                                        }
                                        else -> focusMode = !focusMode
                                    }
                                }
                            }
                            .pointerInput(pages, pageIndex, chapterIndex) {
                                var drag = 0f
                                detectHorizontalDragGestures(
                                    onHorizontalDrag = { _, amount -> drag += amount },
                                    onDragEnd = {
                                        if (abs(drag) > 90f) {
                                            if (drag < 0) {
                                                if (pageIndex < pages.lastIndex) pageIndex++
                                                else if (chapterIndex < book.chapters.lastIndex) {
                                                    chapterIndex++; anchor = 0; pageIndex = 0
                                                }
                                            } else {
                                                if (pageIndex > 0) pageIndex--
                                                else if (chapterIndex > 0) {
                                                    chapterIndex--; anchor = Int.MAX_VALUE; pageIndex = 0
                                                }
                                            }
                                        }
                                        drag = 0f
                                    },
                                    onDragCancel = { drag = 0f },
                                )
                            },
                    ) {
                        Column(Modifier.fillMaxSize()) {
                            page.slices.forEachIndexed { index, slice ->
                                val previous = page.slices.getOrNull(index - 1)
                                if (index > 0 && previous?.block != slice.block) {
                                    Spacer(Modifier.height((bodySize * gapEm).dp))
                                }
                                val block = chapter.blocks[slice.block]
                                val text = if (index == 0) {
                                    block.text.substring(slice.start, slice.end).trimStart(' ', '\n')
                                } else {
                                    block.text.substring(slice.start, slice.end)
                                }
                                Text(
                                    text = text,
                                    style = styleFor(block.type).copy(
                                        textAlign = if (block.type == BlockType.Heading) TextAlign.Start else TextAlign.Start,
                                        fontStyle = if (block.type == BlockType.Quote) FontStyle.Italic else styleFor(block.type).fontStyle,
                                    ),
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        }
                        SweepOverlay(sweep.value, t.enC1, t.enC2)
                        if (t.grain) {
                            val age = (pageIndex * .06f).coerceAtMost(.45f)
                            Box(
                                Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.radialGradient(
                                            colors = listOf(
                                                Color(0xFF785428).copy(alpha = age * .5f),
                                                Color.Transparent,
                                            ),
                                            center = Offset(80f, 0f),
                                            radius = 900f,
                                        ),
                                    ),
                            )
                        }
                    }
                }
            }

            ReaderBottomBar(
                visible = !focusMode,
                ink = ink,
                ink2 = ink2,
                accent1 = accent1,
                accent2 = accent2,
                onPrev = {
                    if (pageIndex > 0) pageIndex--
                    else if (chapterIndex > 0) { chapterIndex--; anchor = Int.MAX_VALUE; pageIndex = 0 }
                },
                onNext = {
                    if (pageIndex < pageCount - 1) pageIndex++
                    else if (chapterIndex < book.chapters.lastIndex) { chapterIndex++; anchor = 0; pageIndex = 0 }
                },
                onAppearance = { showAppearance = true },
                onExit = onBack,
                nextEnabled = pageIndex < pageCount - 1 || chapterIndex < book.chapters.lastIndex,
                prevEnabled = !(chapterIndex == 0 && pageIndex == 0),
            )
        }
    }

    if (showAppearance) {
        ModalBottomSheet(
            onDismissRequest = { showAppearance = false },
            containerColor = bg,
            contentColor = ink,
        ) {
            AppearanceSheet(
                data = data,
                vm = vm,
                ink = ink,
                ink2 = ink2,
                accent1 = accent1,
                accent2 = accent2,
                focusMode = focusMode,
                onFocusChange = { focusMode = it; vm.updateSettings { c -> c.copy(focus = it) } },
                onClose = { showAppearance = false },
            )
        }
    }

    if (showToc) {
        ModalBottomSheet(
            onDismissRequest = { showToc = false },
            containerColor = bg,
            contentColor = ink,
        ) {
            TocSheet(
                book = book,
                data = data,
                tab = tocTab,
                onTab = { tocTab = it },
                ink = ink,
                ink2 = ink2,
                accent1 = accent1,
                onChapter = { index ->
                    chapterIndex = index
                    anchor = 0
                    pageIndex = 0
                    showToc = false
                },
                onDeleteMark = { id -> vm.removeQuote(id) },
                onClose = { showToc = false },
            )
        }
    }
}

private fun textAt(blocks: List<app.estante.reader.model.Block>, chapterOffset: Int, max: Int): String {
    var acc = 0
    for (block in blocks) {
        val end = acc + block.text.length
        if (chapterOffset < end) {
            if (block.type == BlockType.Body) {
                return block.text.substring((chapterOffset - acc).coerceAtLeast(0)).take(max)
            }
        }
        acc = end
    }
    return blocks.firstOrNull { it.type == BlockType.Body }?.text?.take(max) ?: ""
}

@Composable
private fun SweepOverlay(value: Float, c1: Color, c2: Color) {
    if (value <= 0.001f) return
    Canvas(Modifier.fillMaxSize()) {
        val x = size.width * (-0.45f + 1.9f * value)
        val alpha = (1f - abs(value - 0.5f) * 2f).coerceIn(0f, 1f)
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(Color.Transparent, c1.copy(alpha = .35f), c2.copy(alpha = .30f), Color.Transparent),
                start = Offset(x - size.width * .28f, 0f),
                end = Offset(x + size.width * .28f, size.height),
            ),
            alpha = alpha,
        )
    }
}

@Composable
private fun ReaderTopBar(
    title: String,
    progress: Float,
    ink: Color,
    ink2: Color,
    accent1: Color,
    accent2: Color,
    marked: Boolean,
    sessionSeconds: Int,
    visible: Boolean,
    onBack: () -> Unit,
    onBookmark: () -> Unit,
    onQuote: () -> Unit,
    onToc: () -> Unit,
) {
    val s = LocalStrings.current
    if (!visible) {
        Spacer(Modifier.statusBarsPadding().height(56.dp))
        return
    }
    Row(
        Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .height(56.dp)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBack) { Icon(Icons.Rounded.ArrowBack, s.t("Voltar para a estante"), tint = ink) }
        Column(Modifier.weight(1f).pressable { onToc() }) {
            Text(
                title.uppercase(),
                color = ink2,
                fontSize = 8.5.sp,
                letterSpacing = 1.8.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(3.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                ProgressRing(progress = progress, size = 22.dp, stroke = 2.5.dp, colors = listOf(accent1, accent2)) {
                    Text("${(progress * 100).roundToInt()}", color = ink, fontSize = 6.sp, fontWeight = FontWeight.Bold)
                }
                Text(formatDuration(sessionSeconds), color = ink2, fontSize = 9.sp)
            }
        }
        IconButton(onClick = onQuote) { Icon(Icons.Rounded.FormatQuote, s.t("Salvar trecho"), tint = ink2) }
        IconButton(onClick = onBookmark) {
            Icon(if (marked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder, s.t("Salvar marcador"), tint = if (marked) accent1 else ink2)
        }
    }
}

@Composable
private fun ReaderBottomBar(
    visible: Boolean,
    ink: Color,
    ink2: Color,
    accent1: Color,
    accent2: Color,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onAppearance: () -> Unit,
    onExit: () -> Unit,
    nextEnabled: Boolean,
    prevEnabled: Boolean,
) {
    if (!visible) {
        Spacer(Modifier.navigationBarsPadding().height(84.dp))
        return
    }
    Row(
        Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .height(84.dp)
            .padding(horizontal = 22.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ReaderBubble(icon = Icons.Rounded.ChevronLeft, label = LocalStrings.current.t("Página anterior"), enabled = prevEnabled, ink = ink, onClick = onPrev)
        ReaderBubble(icon = Icons.Rounded.TextFields, label = LocalStrings.current.t("Ajustar aparência do texto"), ink = ink, onClick = onAppearance)
        ReaderBubble(icon = Icons.Rounded.ChevronRight, label = LocalStrings.current.t("Próxima página"), enabled = nextEnabled, ink = ink, onClick = onNext)
        ReaderBubble(icon = Icons.Rounded.KeyboardArrowDown, label = LocalStrings.current.t("Voltar para a estante"), ink = ink, onClick = onExit)
    }
}

@Composable
private fun ReaderBubble(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    ink: Color,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    val t = LocalTints.current
    Box(
        Modifier
            .size(58.dp)
            .clip(CircleShape)
            .background(ink.copy(alpha = .06f))
            .border(1.dp, ink.copy(alpha = .12f), CircleShape)
            .pressable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, label, tint = ink, modifier = Modifier.size(23.dp))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AppearanceSheet(
    data: AppData,
    vm: AppViewModel,
    ink: Color,
    ink2: Color,
    accent1: Color,
    accent2: Color,
    focusMode: Boolean,
    onFocusChange: (Boolean) -> Unit,
    onClose: () -> Unit,
) {
    val s = LocalStrings.current
    val t = LocalTints.current
    val settings = data.settings
    Column(Modifier.padding(horizontal = 20.dp).navigationBarsPadding()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(s.t("Aparência"), color = ink, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            IconButton(onClick = onClose) { Icon(Icons.Rounded.Close, s.t("Fechar"), tint = ink2) }
        }
        Spacer(Modifier.height(8.dp))
        SectionLabel(s.t("Tamanho do texto"), ink2)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StepperButton("A−", ink, ink2, accent1) {
                vm.updateSettings { it.copy(fontScale = (it.fontScale - .1f).coerceAtLeast(.85f)) }
            }
            Text("${(settings.fontScale * 100).roundToInt()}%", color = ink, fontSize = 15.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(58.dp), textAlign = TextAlign.Center)
            StepperButton("A+", ink, ink2, accent1) {
                vm.updateSettings { it.copy(fontScale = (it.fontScale + .1f).coerceAtMost(2f)) }
            }
        }
        Spacer(Modifier.height(16.dp))
        SectionLabel(s.t("Fonte"), ink2)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            app.estante.reader.ui.theme.ReadingFace.entries.forEach { face ->
                Chip(
                    text = face.label,
                    selected = settings.face == face.id,
                    ink = ink,
                    ink2 = ink2,
                    accent1 = accent1,
                    accent2 = accent2,
                ) { vm.updateSettings { it.copy(face = face.id) } }
            }
        }
        Spacer(Modifier.height(16.dp))
        SectionLabel(s.t("Estilo de leitura"), ink2)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ReaderStyles.forEach { style ->
                StyleChip(style = style, selected = settings.style == style.id, ink = ink, ink2 = ink2, accent1 = accent1) {
                    vm.updateSettings { it.copy(style = style.id) }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        SectionLabel(s.t("Espaçamento"), ink2)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Spacings.forEach { spacing ->
                Chip(
                    text = spacing.second,
                    selected = settings.spacing == spacing.first,
                    ink = ink,
                    ink2 = ink2,
                    accent1 = accent1,
                    accent2 = accent2,
                ) { vm.updateSettings { it.copy(spacing = spacing.first) } }
            }
        }
        Spacer(Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(s.t("Modo foco"), color = ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Text(s.t("Tela cheia · toque no meio para ver os menus"), color = ink2, fontSize = 10.sp)
            }
            Switch(
                checked = focusMode,
                onCheckedChange = onFocusChange,
                colors = SwitchDefaults.colors(checkedTrackColor = accent1, checkedThumbColor = Color.White),
            )
        }
        Spacer(Modifier.height(24.dp))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TocSheet(
    book: Book,
    data: AppData,
    tab: Int,
    onTab: (Int) -> Unit,
    ink: Color,
    ink2: Color,
    accent1: Color,
    onChapter: (Int) -> Unit,
    onDeleteMark: (String) -> Unit,
    onClose: () -> Unit,
) {
    val s = LocalStrings.current
    val t = LocalTints.current
    Column(Modifier.padding(horizontal = 20.dp).navigationBarsPadding()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(s.t("Índice"), color = ink, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            IconButton(onClick = onClose) { Icon(Icons.Rounded.Close, s.t("Fechar"), tint = ink2) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Chip(s.t("Capítulos"), tab == 0, ink, ink2, accent1, accent1) { onTab(0) }
            Chip(s.t("Marcadores"), tab == 1, ink, ink2, accent1, accent1) { onTab(1) }
        }
        Spacer(Modifier.height(10.dp))
        if (tab == 0) {
            LazyColumn(Modifier.height(420.dp)) {
                items(book.chapters.size) { index ->
                    val chapter = book.chapters[index]
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .pressable { onChapter(index) }
                            .padding(horizontal = 12.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            chapter.title.ifBlank { s.t("Capítulo {0}", index + 1) },
                            color = ink,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text("${index + 1}", color = ink2, fontSize = 10.sp)
                    }
                }
            }
        } else {
            val marks = data.marks.filter { it.bookId == book.id }
            if (marks.isEmpty()) {
                Box(Modifier.fillMaxWidth().height(160.dp), contentAlignment = Alignment.Center) {
                    Text(s.t("Nenhum marcador neste livro"), color = ink2, fontSize = 12.sp)
                }
            } else {
                LazyColumn(Modifier.height(420.dp)) {
                    items(marks, key = { it.id }) { mark ->
                        Row(
                            Modifier.fillMaxWidth().padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(mark.text, color = ink, fontSize = 12.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                Text(book.chapters.getOrNull(mark.chapter)?.title.orEmpty(), color = ink2, fontSize = 9.sp)
                            }
                            IconButton(onClick = { onDeleteMark(mark.id) }) {
                                Icon(Icons.Rounded.Delete, s.t("Remover"), tint = ink2, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun SectionLabel(text: String, color: Color) {
    Text(
        text.uppercase(),
        color = color,
        fontSize = 8.5.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.6.sp,
        modifier = Modifier.padding(bottom = 8.dp),
    )
}

@Composable
private fun Chip(
    text: String,
    selected: Boolean,
    ink: Color,
    ink2: Color,
    accent1: Color,
    accent2: Color,
    onClick: () -> Unit,
) {
    val onAccent = if (app.estante.reader.ui.components.isDark(accent1)) Color.White else Color(0xFF16130F)
    Row(
        Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) Brush.linearGradient(listOf(accent1, accent2)) else Brush.linearGradient(listOf(ink.copy(alpha = .05f), ink.copy(alpha = .05f))))
            .border(1.dp, if (selected) Color.Transparent else ink.copy(alpha = .12f), RoundedCornerShape(16.dp))
            .pressable { onClick() }
            .padding(horizontal = 13.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        if (selected) Icon(Icons.Rounded.Check, null, tint = onAccent, modifier = Modifier.size(13.dp))
        Text(text, color = if (selected) onAccent else ink2, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun StyleChip(
    style: app.estante.reader.ui.theme.ReaderStyle,
    selected: Boolean,
    ink: Color,
    ink2: Color,
    accent1: Color,
    onClick: () -> Unit,
) {
    val t = LocalTints.current
    val swatchBg = style.bg ?: t.bg
    val swatchInk = style.ink ?: t.ink
    val onAccent = if (app.estante.reader.ui.components.isDark(accent1)) Color.White else Color(0xFF16130F)
    Row(
        Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) Brush.linearGradient(listOf(accent1, t.rc2)) else Brush.linearGradient(listOf(ink.copy(alpha = .05f), ink.copy(alpha = .05f))))
            .border(1.dp, if (selected) Color.Transparent else ink.copy(alpha = .12f), RoundedCornerShape(16.dp))
            .pressable { onClick() }
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            Modifier
                .size(width = 26.dp, height = 22.dp)
                .clip(RoundedCornerShape(7.dp))
                .background(swatchBg)
                .border(1.dp, ink.copy(alpha = .12f), RoundedCornerShape(7.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Text("Aa", color = swatchInk, fontSize = 9.sp, fontWeight = FontWeight.Bold)
        }
        Text(style.label, color = if (selected) onAccent else ink2, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun StepperButton(label: String, ink: Color, ink2: Color, accent: Color, onClick: () -> Unit) {
    Box(
        Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(ink.copy(alpha = .05f))
            .border(1.dp, ink.copy(alpha = .12f), CircleShape)
            .pressable { onClick() },
        contentAlignment = Alignment.Center,
    ) {
        Text(label, color = ink, fontSize = 13.sp, fontWeight = FontWeight.Bold)
    }
}

private fun formatDuration(seconds: Int): String {
    val m = seconds / 60
    val s = seconds % 60
    return "%d:%02d".format(m, s)
}
