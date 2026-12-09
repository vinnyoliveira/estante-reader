package app.estante.reader.ui.screens

import android.widget.Toast
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.PagerSnapDistance
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CropPortrait
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.StopCircle
import androidx.compose.material.icons.rounded.SwipeVertical
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.zIndex
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.estante.reader.epub.Page
import app.estante.reader.epub.Paginator
import app.estante.reader.i18n.LocalStrings
import app.estante.reader.model.AppData
import app.estante.reader.model.BlockType
import app.estante.reader.model.Book
import app.estante.reader.model.Chapter
import app.estante.reader.model.Settings
import app.estante.reader.model.annotated
import app.estante.reader.ui.AppViewModel
import app.estante.reader.ui.components.FlickerFire
import app.estante.reader.ui.components.GrainOverlay
import app.estante.reader.ui.components.CalmPulse
import app.estante.reader.ui.components.PageAtmosphere
import app.estante.reader.ui.components.PageCurl
import app.estante.reader.ui.components.PageWear
import app.estante.reader.ui.components.ProgressRing
import app.estante.reader.ui.components.curlReach
import app.estante.reader.ui.components.pressable
import app.estante.reader.ui.components.rememberTtsController
import app.estante.reader.ui.theme.LocalTints
import app.estante.reader.ui.theme.NewsreaderFamily
import app.estante.reader.ui.theme.EnergyMotion
import app.estante.reader.ui.theme.ReadingFace
import app.estante.reader.ui.theme.Spacings
import app.estante.reader.ui.theme.faceFamily
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

private val sheetBackground = Color(0xFF08070C)
private val sheetInk = Color(0xFFF2F0F6)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderScreen(book: Book, data: AppData, vm: AppViewModel, onBack: () -> Unit) {
    if (book.chapters.isEmpty()) {
        LaunchedEffect(Unit) { onBack() }
        return
    }
    val t = LocalTints.current
    val s = LocalStrings.current
    val settings = data.settings
    val bg = t.bg
    val ink = t.ink
    val ink2 = t.ink2
    val accent1 = t.rc1
    val accent2 = t.rc2
    val spacing = Spacings.firstOrNull { it.first == settings.spacing } ?: Spacings[1]
    val lineFactor = spacing.third.first
    val gapEm = spacing.third.second
    val scale = settings.fontScale
    val bodySize = 18f * scale
    val family = faceFamily(settings.face)
    val body = TextStyle(
        fontFamily = family,
        fontSize = bodySize.sp,
        lineHeight = (bodySize * lineFactor).sp,
        color = ink,
        fontWeight = FontWeight.Normal,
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
    // Abre com o chrome visível por alguns segundos, depois entra em imersão (Shelfish).
    var barsVisible by remember(book.id) { mutableStateOf(true) }
    var interactionTick by remember { mutableIntStateOf(0) }
    var barsDimmed by remember { mutableStateOf(false) }
    var sessionSeconds by remember { mutableIntStateOf(0) }
    var tocTab by remember { mutableIntStateOf(0) }
    var pageCount by remember { mutableIntStateOf(0) }
    var pageChars by remember { mutableIntStateOf(0) }
    var ttsOn by remember { mutableStateOf(false) }
    var ttsRange by remember { mutableStateOf<IntRange?>(null) }
    var ttsDone by remember { mutableIntStateOf(0) }
    var ttsPending by remember { mutableStateOf(false) }
    val barAlpha by animateFloatAsState(
        targetValue = if (barsDimmed) .35f else 1f,
        animationSpec = tween(450),
        label = "barAlpha",
    )
    val context = LocalContext.current
    val chapter = book.chapters[chapterIndex]
    val measurer = rememberTextMeasurer()
    val tts = rememberTtsController(
        language = book.lang,
        onRange = { ttsRange = it },
        onDone = { ttsDone++ },
        onError = { ttsOn = false },
    )
    val density = LocalDensity.current
    val before = remember(chapterIndex) { book.chapters.take(chapterIndex).sumOf { it.charCount } }
    val overall = ((before + anchor).toFloat() / book.totalChars.coerceAtLeast(1)).coerceIn(0f, 1f)
    val barsShown = barsVisible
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
    LaunchedEffect(interactionTick) {
        barsDimmed = false
        delay(4000)
        barsDimmed = true
    }
    // Leitura imersiva: o chrome some sozinho depois de alguns segundos.
    LaunchedEffect(barsVisible, interactionTick) {
        if (barsVisible) {
            delay(5000)
            barsVisible = false
        }
    }

    val styleFor = { type: BlockType ->
        when (type) {
            BlockType.Heading -> heading
            BlockType.Quote -> quoteStyle
            else -> body
        }
    }

    Box(Modifier.fillMaxSize().background(bg)) {
        ReaderEnergy()
        Box(Modifier.fillMaxSize()) {
            if (barsShown) {
                Column(
                    Modifier
                        .align(Alignment.TopCenter)
                        .zIndex(2f)
                        .fillMaxWidth()
                        .background(Brush.verticalGradient(listOf(bg, bg.copy(alpha = .92f), Color.Transparent)))
                        .graphicsLayer { alpha = barAlpha },
                ) {
                    ReaderTopBar(
                        title = chapter.title.ifBlank { s.t("Capítulo {0}", chapterIndex + 1) },
                        progress = overall,
                        ink = ink,
                        ink2 = ink2,
                        colors = t.pop,
                        marked = data.marks.any { it.bookId == book.id && it.chapter == chapterIndex },
                        sessionSeconds = sessionSeconds,
                        onBack = { interactionTick++; onBack() },
                        onBookmark = {
                            interactionTick++
                            val added = vm.toggleMark(book, chapterIndex, anchor, textAt(chapter.blocks, anchor, 180))
                            Toast.makeText(context, s.t(if (added) "Marcador salvo" else "Marcador removido"), Toast.LENGTH_SHORT).show()
                        },
                        onToc = { interactionTick++; showToc = true },
                    )
                    Box(Modifier.fillMaxWidth().height(3.dp).background(ink.copy(alpha = .06f))) {
                        Box(
                            Modifier
                                .fillMaxWidth(overall)
                                .height(3.dp)
                                .background(Brush.horizontalGradient(t.pop)),
                        )
                    }
                }
            }

            BoxWithConstraints(Modifier.fillMaxSize()) {
                val widthPx = with(LocalDensity.current) { (maxWidth - 52.dp).roundToPx() }
                val heightPx = with(LocalDensity.current) { (maxHeight - 88.dp).roundToPx() }
                val pages = remember(chapterIndex, widthPx, heightPx, settings.face, settings.fontScale, settings.spacing, bg) {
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
                    // Shelfish pagina o livro inteiro a partir da densidade da página,
                    // não só o capítulo. Mesma ideia aqui: página global = chars por página.
                    pageChars = pages
                        .map { p -> p.slices.sumOf { it.end - it.start } }
                        .filter { it > 0 }
                        .sorted()
                        .let { if (it.isEmpty()) 0 else it[it.size / 2] }
                    if (pages.isNotEmpty()) {
                        pageIndex = pages.indexOfLast { it.offset <= anchor }.coerceAtLeast(0)
                    }
                }

                if (pages.isEmpty()) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(s.t("Este EPUB não tem capítulos legíveis"), color = ink2, fontSize = 13.sp)
                    }
                } else {
                    val lastIndex = pages.lastIndex
                    val pager = rememberPagerState(
                        initialPage = pageIndex.coerceIn(0, lastIndex),
                        pageCount = { pages.size },
                    )
                    val fling = PagerDefaults.flingBehavior(
                        state = pager,
                        pagerSnapDistance = PagerSnapDistance.atMost(1),
                        snapAnimationSpec = tween(520, easing = FastOutSlowInEasing),
                    )
                    var curlActive by remember(book.id) { mutableStateOf(false) }
                    var curlProgress by remember(book.id) { mutableFloatStateOf(0f) }
                    var curlFade by remember(book.id) { mutableFloatStateOf(1f) }
                    var curlTarget by remember(book.id) { mutableStateOf(Offset.Zero) }
                    var curlPage by remember(book.id) { mutableIntStateOf(0) }
                    var pageSize by remember { mutableStateOf(IntSize.Zero) }
                    val curlScope = rememberCoroutineScope()
                    var lastPageKey by remember(book.id) { mutableStateOf<Int?>(null) }
                    LaunchedEffect(pages, chapterIndex, pageSize, settings.mode) {
                        if (curlActive) {
                            curlActive = false
                            curlProgress = 0f
                        }
                    }
                    LaunchedEffect(pager.currentPage, chapterIndex) {
                        val key = chapterIndex * 100_000 + pager.currentPage
                        if (lastPageKey != null && lastPageKey != key) vm.addPagesRead()
                        lastPageKey = key
                    }
                    Box(Modifier.fillMaxSize().onSizeChanged { pageSize = it }) {
                        if (settings.mode == "scroll") {
                            VerticalPager(
                                state = pager,
                                modifier = Modifier.fillMaxSize(),
                                beyondViewportPageCount = 1,
                                flingBehavior = fling,
                            ) { index ->
                                ReaderPage(
                                    page = pages[index],
                                    chapter = chapter,
                                    chapterIndex = chapterIndex,
                                    pageIndex = index,
                                    theme = settings.theme,
                                    styleFor = styleFor,
                                    bodySize = bodySize,
                                    gapEm = gapEm,
                                    highlight = if (ttsOn && index == pageIndex) ttsRange else null,
                                )
                            }
                        } else {
                            HorizontalPager(
                                state = pager,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .pointerInput(pages.size, pager.currentPage, curlActive) {
                                        detectTapGestures { tap ->
                                            if (curlActive) return@detectTapGestures
                                            interactionTick++
                                            val w = size.width.toFloat()
                                            when {
                                                tap.x < w * .28f -> {
                                                    if (pager.currentPage > 0) {
                                                        pageIndex = pager.currentPage - 1
                                                    } else if (chapterIndex > 0) {
                                                        chapterIndex--; anchor = Int.MAX_VALUE; pageIndex = 0
                                                    }
                                                }
                                                tap.x > w * .72f -> {
                                                    if (pager.currentPage < lastIndex) {
                                                        pageIndex = pager.currentPage + 1
                                                    } else if (chapterIndex < book.chapters.lastIndex) {
                                                        chapterIndex++; anchor = 0; pageIndex = 0
                                                    }
                                                }
                                                else -> {
                                                    barsVisible = !barsVisible
                                                }
                                            }
                                        }
                                    },
                                userScrollEnabled = !curlActive,
                                beyondViewportPageCount = 1,
                                flingBehavior = fling,
                            ) { index ->
                                ReaderPage(
                                    page = pages[index],
                                    chapter = chapter,
                                    chapterIndex = chapterIndex,
                                    pageIndex = index,
                                    theme = settings.theme,
                                    styleFor = styleFor,
                                    bodySize = bodySize,
                                    gapEm = gapEm,
                                    highlight = if (ttsOn && index == pageIndex) ttsRange else null,
                                )
                            }
                        }
                        if (curlActive) {
                            val current = curlPage.coerceIn(0, lastIndex)
                            val next = (current + 1).coerceAtMost(lastIndex)
                            PageCurl(
                                progress = { curlProgress },
                                modifier = Modifier.fillMaxSize().graphicsLayer { alpha = curlFade },
                                target = { curlTarget },
                                current = {
                                    ReaderPage(
                                        page = pages[current],
                                        chapter = chapter,
                                        chapterIndex = chapterIndex,
                                        pageIndex = current,
                                        theme = settings.theme,
                                        styleFor = styleFor,
                                        bodySize = bodySize,
                                        gapEm = gapEm,
                                        highlight = if (ttsOn) ttsRange else null,
                                    )
                                },
                                next = {
                                    ReaderPage(
                                        page = pages[next],
                                        chapter = chapter,
                                        chapterIndex = chapterIndex,
                                        pageIndex = next,
                                        theme = settings.theme,
                                        styleFor = styleFor,
                                        bodySize = bodySize,
                                        gapEm = gapEm,
                                    )
                                },
                            )
                        }
                        if (settings.mode == "page" && pager.currentPage < lastIndex) {
                            Box(
                                Modifier
                                    .align(Alignment.BottomEnd)
                                    .size(160.dp)
                                    .semantics {
                                        contentDescription = s.t("Arraste o canto para virar a página")
                                        onClick(label = s.t("Próxima página")) {
                                            interactionTick++
                                            if (pager.currentPage < lastIndex) {
                                                pageIndex = pager.currentPage + 1
                                            }
                                            true
                                        }
                                    }
                                    .pointerInput(pager.currentPage, lastIndex, chapterIndex, pages.size) {
                                        awaitEachGesture {
                                            val down = awaitFirstDown(requireUnconsumed = false)
                                            var total = Offset.Zero
                                            var moved = false
                                            var started = false
                                            while (true) {
                                                val event = awaitPointerEvent()
                                                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                                val delta = change.positionChange()
                                                total += delta
                                                if (!moved && total.getDistance() > viewConfiguration.touchSlop) {
                                                    moved = true
                                                    if (pageSize.width > 0) {
                                                        started = true
                                                        curlPage = pager.currentPage.coerceIn(0, lastIndex)
                                                        curlActive = true
                                                        curlProgress = 0f
                                                        curlFade = 1f
                                                        val originX = pageSize.width - size.width
                                                        val originY = pageSize.height - size.height
                                                        curlTarget = Offset(
                                                            (originX + down.position.x + total.x).coerceIn(0f, pageSize.width.toFloat()),
                                                            (originY + down.position.y + total.y).coerceIn(0f, pageSize.height.toFloat()),
                                                        )
                                                    }
                                                }
                                                if (started) {
                                                    change.consume()
                                                    val originX = pageSize.width - size.width
                                                    val originY = pageSize.height - size.height
                                                    val w = pageSize.width.toFloat()
                                                    val h = pageSize.height.toFloat()
                                                    curlTarget = Offset(
                                                        (originX + down.position.x + total.x).coerceIn(0f, w),
                                                        (originY + down.position.y + total.y).coerceIn(0f, h),
                                                    )
                                                    val reach = curlReach(w, h)
                                                    val maxDist = Offset(reach * w, .14f * h).getDistance().coerceAtLeast(1f)
                                                    curlProgress = (Offset(w - curlTarget.x, h - curlTarget.y).getDistance() / maxDist)
                                                        .coerceIn(0f, 1f)
                                                }
                                                if (!change.pressed) {
                                                    if (started) {
                                                        val commit = curlProgress > .25f
                                                        val w = pageSize.width.toFloat()
                                                        val h = pageSize.height.toFloat()
                                                        val reach = curlReach(w, h)
                                                        val end = if (commit) {
                                                            Offset(w - reach * w, h - .14f * h)
                                                        } else {
                                                            Offset(w, h)
                                                        }
                                                        val start = curlTarget
                                                        curlScope.launch {
                                                            animate(
                                                                initialValue = 0f,
                                                                targetValue = 1f,
                                                                animationSpec = tween(
                                                                    if (commit) 380 else 240,
                                                                    easing = if (commit) EnergyMotion.EaseEmerge else EnergyMotion.EaseRecede,
                                                                ),
                                                            ) { value, _ ->
                                                                curlTarget = Offset(
                                                                    start.x + (end.x - start.x) * value,
                                                                    start.y + (end.y - start.y) * value,
                                                                )
                                                                curlProgress = value
                                                            }
                                                            if (commit) {
                                                                launch {
                                                                    animate(
                                                                        initialValue = 1f,
                                                                        targetValue = 0f,
                                                                        animationSpec = tween(300, easing = EnergyMotion.EaseRecede),
                                                                    ) { value, _ -> curlFade = value }
                                                                }
                                                                pager.animateScrollToPage(
                                                                    (curlPage + 1).coerceAtMost(lastIndex),
                                                                    animationSpec = tween(300, easing = EnergyMotion.EaseEmerge),
                                                                )
                                                            }
                                                            curlFade = 1f
                                                            curlProgress = 0f
                                                            curlTarget = Offset(w, h)
                                                            curlActive = false
                                                        }
                                                    } else if (!moved) {
                                                        interactionTick++
                                                        if (pager.currentPage < lastIndex) {
                                                            pageIndex = pager.currentPage + 1
                                                        } else if (chapterIndex < book.chapters.lastIndex) {
                                                            chapterIndex++; anchor = 0; pageIndex = 0
                                                        }
                                                    }
                                                    break
                                                }
                                            }
                                        }
                                    },
                            ) {
                                if (!curlActive) {
                                    Canvas(Modifier.align(Alignment.BottomEnd).size(38.dp)) {
                                        val w = size.width
                                        val h = size.height
                                        val fold = Path().apply {
                                            moveTo(w, h * .42f)
                                            quadraticTo(w * .72f, h * .72f, w * .42f, h)
                                            lineTo(w, h)
                                            close()
                                        }
                                        drawPath(
                                            fold,
                                            Brush.linearGradient(
                                                listOf(t.ink.copy(alpha = .10f), t.ink.copy(alpha = .02f)),
                                                start = Offset(w, h * .42f),
                                                end = Offset(w, h),
                                            ),
                                        )
                                        drawLine(
                                            t.ink.copy(alpha = .20f),
                                            Offset(w * .42f, h),
                                            Offset(w, h * .42f),
                                            strokeWidth = 1f,
                                        )
                                    }
                                }
                            }
                        }
                    }
                    LaunchedEffect(pager.currentPage) {
                        pageIndex = pager.currentPage.coerceIn(0, lastIndex)
                    }
                    LaunchedEffect(pageIndex) {
                        val target = pageIndex
                        if (target in pages.indices && pager.currentPage != target) {
                            try {
                                pager.animateScrollToPage(target, animationSpec = tween(520, easing = FastOutSlowInEasing))
                            } finally {
                                if (pageIndex == target && pager.currentPage != target) {
                                    pageIndex = pager.currentPage
                                }
                            }
                        }
                    }
                    LaunchedEffect(ttsOn, pageIndex, chapterIndex, pages) {
                        if (ttsOn) {
                            ttsRange = null
                            val page = pages.getOrNull(pageIndex.coerceIn(0, lastIndex))
                            val text = page?.let { pageSpeechText(it, chapter) }.orEmpty()
                            if (text.isBlank()) {
                                if (pageIndex < pages.lastIndex) pageIndex++ else ttsOn = false
                            } else {
                                tts.speak(text)
                            }
                        } else {
                            tts.stop()
                            ttsRange = null
                        }
                    }
                    LaunchedEffect(ttsDone) {
                        if (ttsDone <= 0 || !ttsOn) return@LaunchedEffect
                        if (curlActive) {
                            ttsPending = true
                        } else if (pageIndex < pages.lastIndex) {
                            pageIndex++
                        } else if (chapterIndex < book.chapters.lastIndex) {
                            chapterIndex++
                            anchor = 0
                            pageIndex = 0
                        } else {
                            ttsOn = false
                        }
                    }
                    LaunchedEffect(curlActive) {
                        if (!curlActive && ttsPending && ttsOn) {
                            ttsPending = false
                            if (pageIndex < pages.lastIndex) {
                                pageIndex++
                            } else if (chapterIndex < book.chapters.lastIndex) {
                                chapterIndex++
                                anchor = 0
                                pageIndex = 0
                            } else {
                                ttsOn = false
                            }
                        }
                    }
                }

                LaunchedEffect(pages, pageIndex, chapterIndex) {
                    val page = pages.getOrNull(pageIndex.coerceIn(0, (pages.size - 1).coerceAtLeast(0)))
                        ?: return@LaunchedEffect
                    anchor = page.offset
                    val finished = chapterIndex == book.chapters.lastIndex && pageIndex == pages.lastIndex
                    vm.setProgress(book, chapterIndex, page.offset, finished)
                }
            }

            if (barsShown) {
                Column(
                    Modifier
                        .align(Alignment.BottomCenter)
                        .zIndex(2f)
                        .fillMaxWidth()
                        .background(Brush.verticalGradient(listOf(Color.Transparent, bg.copy(alpha = .92f), bg)))
                        .graphicsLayer { alpha = barAlpha },
                ) {
                    if (ttsOn) CalmPulse(Modifier.padding(horizontal = 26.dp))
                    if (pageCount > 0) {
                        val bookPages = if (pageChars > 0) ((book.totalChars + pageChars - 1) / pageChars).coerceAtLeast(1) else pageCount
                        val bookPage = if (pageChars > 0) ((before + anchor) / pageChars + 1).coerceIn(1, bookPages) else pageIndex + 1
                        ReaderFooter(
                            page = bookPage,
                            total = bookPages,
                            ink = t.ink3,
                            tint = accent1,
                        )
                    }
                    ReaderBottomBar(
                        alpha = 1f,
                        ink = ink,
                        tint = accent1,
                        onPrev = {
                            interactionTick++
                            if (pageIndex > 0) pageIndex-- else if (chapterIndex > 0) {
                                chapterIndex--; anchor = Int.MAX_VALUE; pageIndex = 0
                            }
                        },
                        onNext = {
                            interactionTick++
                            if (pageIndex < pageCount - 1) pageIndex++
                            else if (chapterIndex < book.chapters.lastIndex) {
                                chapterIndex++; anchor = 0; pageIndex = 0
                            }
                        },
                        onAppearance = { interactionTick++; showAppearance = true },
                        onQuote = {
                            interactionTick++
                            vm.addQuote(book, chapterIndex, anchor, textAt(chapter.blocks, anchor, 280))
                            Toast.makeText(context, s.t("Trecho salvo"), Toast.LENGTH_SHORT).show()
                        },
                        ttsOn = ttsOn,
                        onTts = { interactionTick++; ttsOn = !ttsOn },
                        nextEnabled = pageIndex < pageCount - 1 || chapterIndex < book.chapters.lastIndex,
                        prevEnabled = !(chapterIndex == 0 && pageIndex == 0),
                    )
                }
            }
        }
        if (t.grain) {
            GrainOverlay(strength = .22f)
        }
        val dim = (1f - settings.brightness).coerceIn(0f, .65f)
        if (dim > 0f) {
            Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = dim)))
        }
    }

    if (showAppearance) {
        ModalBottomSheet(
            onDismissRequest = { showAppearance = false },
            containerColor = sheetBackground,
            contentColor = sheetInk,
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        ) {
            AppearanceSheet(
                settings = data.settings,
                focusMode = focusMode,
                onFocusChange = {
                    focusMode = it
                    barsVisible = !it
                    vm.updateSettings { c -> c.copy(focus = it) }
                },
                onScale = { value -> vm.updateSettings { it.copy(fontScale = value) } },
                onMode = { value -> vm.updateSettings { it.copy(mode = value) } },
                onFace = { value -> vm.updateSettings { it.copy(face = value) } },
                onSpacing = { value -> vm.updateSettings { it.copy(spacing = value) } },
                onBrightness = { value -> vm.updateSettings { it.copy(brightness = value) } },
                onClose = { showAppearance = false },
            )
        }
    }

    if (showToc) {
        ModalBottomSheet(
            onDismissRequest = { showToc = false },
            containerColor = t.bg,
            contentColor = t.ink,
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        ) {
            TocSheet(
                book = book,
                data = data,
                tab = tocTab,
                onTab = { tocTab = it },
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

@Composable
internal fun ReaderFooter(page: Int, total: Int, ink: Color, tint: Color) {
    Row(
        Modifier
            .fillMaxWidth()
            .height(24.dp)
            .padding(horizontal = 26.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            Modifier
                .weight(1f)
                .height(1.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(Color.Transparent, tint.copy(alpha = .30f), Color.Transparent),
                    ),
                ),
        )
        Text(
            "$page / $total",
            color = ink.copy(alpha = .72f),
            fontSize = 8.5.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.4.sp,
        )
        Box(
            Modifier
                .weight(1f)
                .height(1.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(Color.Transparent, tint.copy(alpha = .30f), Color.Transparent),
                    ),
                ),
        )
    }
}

@Composable
internal fun ReaderEnergy() {    val t = LocalTints.current
    if (t.enG1.alpha <= 0f && t.enG2.alpha <= 0f) return
    Canvas(Modifier.fillMaxSize()) {
        val radius = size.width * .60f
        val height = size.height * .35f
        drawRect(
            brush = Brush.radialGradient(
                colorStops = arrayOf(0f to t.enG1, .72f to Color.Transparent),
                center = Offset.Zero,
                radius = radius,
            ),
            topLeft = Offset.Zero,
            size = Size(size.width, height),
        )
        drawRect(
            brush = Brush.radialGradient(
                colorStops = arrayOf(0f to t.enG2, .72f to Color.Transparent),
                center = Offset(size.width, 0f),
                radius = radius,
            ),
            topLeft = Offset.Zero,
            size = Size(size.width, height),
        )
    }
}

@Composable
private fun ReaderPage(
    page: Page,
    chapter: Chapter,
    chapterIndex: Int,
    pageIndex: Int,
    theme: String,
    styleFor: (BlockType) -> TextStyle,
    bodySize: Float,
    gapEm: Float,
    highlight: IntRange? = null,
) {
    Box(Modifier.fillMaxSize()) {
        PageAtmosphere(theme, chapterIndex, pageIndex, Modifier.fillMaxSize())
        PageBody(
            page = page,
            chapter = chapter,
            styleFor = styleFor,
            bodySize = bodySize,
            gapEm = gapEm,
            modifier = Modifier.fillMaxSize().padding(horizontal = 26.dp, vertical = 44.dp),
            highlight = highlight,
        )
        PageWear(theme, chapterIndex, pageIndex, Modifier.fillMaxSize())
    }
}

@Composable
internal fun PageBody(
    page: Page,
    chapter: Chapter,
    styleFor: (BlockType) -> TextStyle,
    bodySize: Float,
    gapEm: Float,
    modifier: Modifier = Modifier,
    highlight: IntRange? = null,
) {
    val mark = LocalTints.current.rc1.copy(alpha = .20f)
    var cursor = 0
    Column(modifier) {
        page.slices.forEachIndexed { index, slice ->
            val previous = page.slices.getOrNull(index - 1)
            val gap = if (index > 0 && previous?.block != slice.block) {
                Spacer(Modifier.height((bodySize * gapEm).dp))
                2
            } else {
                0
            }
            val block = chapter.blocks.getOrNull(slice.block) ?: return@forEachIndexed
            var start = slice.start.coerceIn(0, block.text.length)
            val end = slice.end.coerceIn(start, block.text.length)
            if (index == 0) {
                while (start < end && (block.text[start] == ' ' || block.text[start] == '\n')) start++
            }
            val sliceStart = cursor + gap
            val sliceEnd = sliceStart + (end - start)
            cursor = sliceEnd
            if (block.type == BlockType.Image && block.image != null) {
                val image = block.image
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    BookImage(
                        path = image,
                        contentDescription = block.text.ifBlank { null },
                        widthPx = slice.width,
                        heightPx = slice.height,
                    )
                }
                return@forEachIndexed
            }
            var annotated = block.annotated(start, end)
            if (highlight != null && highlight.first < sliceEnd && highlight.last + 1 > sliceStart) {
                val a = (maxOf(highlight.first, sliceStart) - sliceStart).coerceIn(0, annotated.length)
                val b = (minOf(highlight.last + 1, sliceEnd) - sliceStart).coerceIn(a, annotated.length)
                if (b > a) {
                    annotated = androidx.compose.ui.text.buildAnnotatedString {
                        append(annotated)
                        addStyle(androidx.compose.ui.text.SpanStyle(background = mark), a, b)
                    }
                }
            }
            Text(
                text = annotated,
                style = styleFor(block.type),
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun BookImage(
    path: String,
    contentDescription: String?,
    widthPx: Int,
    heightPx: Int,
) {
    val density = LocalDensity.current
    val screenWidth = LocalConfiguration.current.screenWidthDp
    val targetPx = with(density) { screenWidth.dp.toPx() }.toInt().coerceAtLeast(1)
    val key = "$path@$targetPx"
    var bitmap by remember(key) { mutableStateOf(imageCache.get(key)) }
    LaunchedEffect(key) {
        if (bitmap == null) {
            val decoded = withContext(Dispatchers.IO) { decodeSampled(path, targetPx) }
            if (decoded != null) imageCache.put(key, decoded)
            bitmap = decoded
        }
    }
    val widthModifier = if (widthPx > 0) {
        Modifier.width(with(density) { widthPx.toDp() })
    } else {
        Modifier.fillMaxWidth()
    }
    Box(
        widthModifier
            .height(with(density) { heightPx.coerceAtLeast(1).toDp() })
            .clipToBounds(),
        contentAlignment = Alignment.Center,
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap!!,
                contentDescription = contentDescription,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit,
            )
        } else if (!contentDescription.isNullOrBlank()) {
            Text(contentDescription, color = LocalTints.current.ink2, fontSize = 12.sp)
        }
    }
}

private val imageCache = android.util.LruCache<String, androidx.compose.ui.graphics.ImageBitmap>(8)

private fun decodeSampled(path: String, targetWidthPx: Int): androidx.compose.ui.graphics.ImageBitmap? =
    runCatching {
        val bounds = android.graphics.BitmapFactory.Options().apply { inJustDecodeBounds = true }
        android.graphics.BitmapFactory.decodeFile(path, bounds)
        var sample = 1
        while (bounds.outWidth > 0 && bounds.outWidth / (sample * 2) >= targetWidthPx) sample *= 2
        val options = android.graphics.BitmapFactory.Options().apply { inSampleSize = sample }
        android.graphics.BitmapFactory.decodeFile(path, options)?.asImageBitmap()
    }.getOrNull()

@Composable
internal fun ReaderTopBar(
    title: String,
    progress: Float,
    ink: Color,
    ink2: Color,
    colors: List<Color>,
    marked: Boolean,
    sessionSeconds: Int,
    onBack: () -> Unit,
    onBookmark: () -> Unit,
    onToc: () -> Unit,
) {
    val s = LocalStrings.current
    Row(
        Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .height(56.dp)
            .padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.Rounded.ArrowBack, s.t("Voltar para a estante"), tint = ink)
        }
        Column(
            Modifier.weight(1f).pressable { onToc() },
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                title.uppercase(),
                color = ink2,
                fontSize = 8.5.sp,
                letterSpacing = 1.8.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        ProgressRing(
            progress = progress,
            size = 36.dp,
            stroke = 3.dp,
            colors = colors,
            track = ink.copy(alpha = .12f),
        ) {
            Text("${(progress * 100).roundToInt()}%", color = ink, fontSize = 8.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.width(7.dp))
        Row(
            Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(ink.copy(alpha = .06f))
                .border(1.dp, ink.copy(alpha = .12f), RoundedCornerShape(16.dp))
                .padding(horizontal = 9.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            FlickerFire(modifier = Modifier.size(14.dp))
            Text(formatDuration(sessionSeconds), color = ink, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
        }
        IconButton(onClick = onBookmark) {
            Icon(
                if (marked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                s.t("Salvar marcador"),
                tint = if (marked) colors.first() else ink2,
            )
        }
    }
}

@Composable
internal fun ReaderBottomBar(
    alpha: Float,
    ink: Color,
    tint: Color,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onAppearance: () -> Unit,
    onQuote: () -> Unit,
    ttsOn: Boolean = false,
    onTts: () -> Unit = {},
    nextEnabled: Boolean,
    prevEnabled: Boolean,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .graphicsLayer { this.alpha = alpha }
            .navigationBarsPadding()
            .height(84.dp)
            .padding(horizontal = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ReaderBubble(Icons.Rounded.ChevronLeft, LocalStrings.current.t("Página anterior"), ink, enabled = prevEnabled, onClick = onPrev)
        ReaderBubble(Icons.Rounded.TextFields, LocalStrings.current.t("Ajustar aparência do texto"), ink, onClick = onAppearance)
        ReaderBubble(Icons.Rounded.ChevronRight, LocalStrings.current.t("Próxima página"), ink, enabled = nextEnabled, onClick = onNext)
        ReaderBubble(
            if (ttsOn) Icons.Rounded.StopCircle else Icons.Rounded.Headphones,
            LocalStrings.current.t(if (ttsOn) "Parar leitura" else "Ouvir página"),
            ink,
            active = ttsOn,
            onClick = onTts,
        )
        ReaderBubble(Icons.Rounded.FormatQuote, LocalStrings.current.t("Guardar trecho da página"), ink, onClick = onQuote)
    }
}

@Composable
private fun ReaderBubble(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    ink: Color,
    enabled: Boolean = true,
    active: Boolean = false,
    onClick: () -> Unit,
) {
    val t = LocalTints.current
    Box(
        Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(if (active) t.rc1 else ink.copy(alpha = .06f))
            .border(1.dp, if (active) t.rc1 else ink.copy(alpha = .12f), CircleShape)
            .pressable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, label, tint = if (active) t.onPop else ink, modifier = Modifier.size(21.dp))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AppearanceSheet(
    settings: Settings,
    focusMode: Boolean,
    onFocusChange: (Boolean) -> Unit,
    onScale: (Float) -> Unit,
    onMode: (String) -> Unit,
    onFace: (String) -> Unit,
    onSpacing: (String) -> Unit,
    onBrightness: (Float) -> Unit,
    onClose: () -> Unit,
) {
    val s = LocalStrings.current
    val t = LocalTints.current
    var brightness by remember(settings.brightness) { mutableFloatStateOf(settings.brightness) }
    Column(
        Modifier
            .padding(horizontal = 20.dp)
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState()),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                s.t("Aparência"),
                color = sheetInk,
                fontFamily = NewsreaderFamily,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
            )
            IconButton(onClick = onClose) { Icon(Icons.Rounded.Close, s.t("Fechar"), tint = sheetInk.copy(alpha = .7f)) }
        }
        Spacer(Modifier.height(8.dp))
        SheetLabel(s.t("Mudança de página"))
        PageModeSegmented(settings.mode, t.pop) { mode -> onMode(mode) }
        Spacer(Modifier.height(14.dp))
        Row(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(Color.White.copy(alpha = .06f))
                .border(1.dp, Color.White.copy(alpha = .10f), RoundedCornerShape(18.dp))
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(s.t("Modo foco"), color = sheetInk, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Text(
                    s.t("Tela cheia · toque no meio para ver os menus"),
                    color = sheetInk.copy(alpha = .55f),
                    fontSize = 9.5.sp,
                )
            }
            Switch(
                checked = focusMode,
                onCheckedChange = onFocusChange,
                colors = SwitchDefaults.colors(
                    checkedTrackColor = t.rc1,
                    checkedThumbColor = Color.White,
                    uncheckedTrackColor = Color.White.copy(alpha = .08f),
                    uncheckedBorderColor = Color.White.copy(alpha = .16f),
                    uncheckedThumbColor = Color.White.copy(alpha = .65f),
                ),
            )
        }
        Spacer(Modifier.height(18.dp))
        SheetLabel(s.t("Luminosidade"))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("☾", color = sheetInk.copy(alpha = .65f), fontSize = 16.sp)
            Slider(
                value = brightness,
                onValueChange = { brightness = it },
                onValueChangeFinished = { onBrightness(brightness) },
                valueRange = .4f..1f,
                steps = 5,
                modifier = Modifier.weight(1f),
                colors = SliderDefaults.colors(
                    thumbColor = t.rc1,
                    activeTrackColor = t.rc1,
                    inactiveTrackColor = Color.White.copy(alpha = .12f),
                ),
            )
            Text(
                "${(brightness * 100).roundToInt()}%",
                color = sheetInk,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.width(38.dp),
                textAlign = TextAlign.End,
            )
        }
        Spacer(Modifier.height(18.dp))
        SheetLabel(s.t("Tamanho do texto"))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            SheetStepper("A−") { onScale((settings.fontScale - .1f).coerceAtLeast(.85f)) }
            Text(
                "${(settings.fontScale * 100).roundToInt()}%",
                color = sheetInk,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.width(58.dp),
                textAlign = TextAlign.Center,
            )
            SheetStepper("A+") { onScale((settings.fontScale + .1f).coerceAtMost(2f)) }
        }
        Spacer(Modifier.height(18.dp))
        SheetLabel(s.t("Fonte"))
        Row(
            Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            ReadingFace.entries.forEach { face ->
                FontTile(
                    face = face,
                    selected = settings.face == face.id,
                ) { onFace(face.id) }
            }
        }
        Spacer(Modifier.height(18.dp))
        SheetLabel(s.t("Espaçamento"))
        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            Spacings.forEach { option ->
                SpacingTile(
                    label = s.t(option.second),
                    selected = settings.spacing == option.first,
                    modifier = Modifier.weight(1f),
                ) { onSpacing(option.first) }
            }
        }
        Spacer(Modifier.height(26.dp))
    }
}

@Composable
private fun PageModeSegmented(mode: String, colors: List<Color>, onMode: (String) -> Unit) {
    val s = LocalStrings.current
    Row(
        Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(Color.White.copy(alpha = .07f))
            .border(1.dp, Color.White.copy(alpha = .10f), RoundedCornerShape(24.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Segment(s.t("Página"), Icons.Rounded.CropPortrait, mode == "page", Modifier.weight(1f), colors) { onMode("page") }
        Segment(s.t("Rolagem"), Icons.Rounded.SwipeVertical, mode == "scroll", Modifier.weight(1f), colors) { onMode("scroll") }
    }
}

@Composable
private fun androidx.compose.foundation.layout.RowScope.Segment(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    modifier: Modifier,
    colors: List<Color>,
    onClick: () -> Unit,
) {
    val t = LocalTints.current
    Row(
        modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(20.dp))
            .background(if (selected) Brush.linearGradient(colors) else Brush.linearGradient(listOf(Color.Transparent, Color.Transparent)))
            .pressable { onClick() },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Icon(icon, null, tint = if (selected) t.onPop else sheetInk.copy(alpha = .65f), modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Text(
            label,
            color = if (selected) t.onPop else sheetInk.copy(alpha = .65f),
            fontSize = 11.5.sp,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun FontTile(face: ReadingFace, selected: Boolean, onClick: () -> Unit) {
    Column(
        Modifier
            .width(64.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = if (selected) .14f else .07f))
            .border(if (selected) 2.dp else 1.dp, if (selected) Color.White else Color.White.copy(alpha = .12f), RoundedCornerShape(14.dp))
            .pressable { onClick() }
            .padding(vertical = 7.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            face.label,
            color = sheetInk.copy(alpha = .85f),
            fontSize = 8.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
        )
        Spacer(Modifier.height(3.dp))
        Text("Aa", color = sheetInk, fontFamily = face.family, fontSize = 15.sp)
    }
}

@Composable
private fun SpacingTile(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Column(
        modifier
            .height(60.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = if (selected) .14f else .07f))
            .border(if (selected) 2.dp else 1.dp, if (selected) Color.White else Color.White.copy(alpha = .12f), RoundedCornerShape(14.dp))
            .pressable { onClick() }
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            repeat(3) {
                Box(
                    Modifier
                        .width(36.dp)
                        .height(2.dp)
                        .clip(RoundedCornerShape(1.dp))
                        .background(sheetInk.copy(alpha = .75f)),
                )
            }
        }
        Spacer(Modifier.height(5.dp))
        Text(label, color = sheetInk.copy(alpha = .80f), fontSize = 8.5.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun SheetLabel(text: String) {
    Text(
        text.uppercase(),
        color = sheetInk.copy(alpha = .50f),
        fontSize = 8.5.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.6.sp,
        modifier = Modifier.padding(bottom = 8.dp),
    )
}

@Composable
private fun SheetStepper(label: String, onClick: () -> Unit) {
    Box(
        Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = .08f))
            .border(1.dp, Color.White.copy(alpha = .14f), CircleShape)
            .pressable { onClick() },
        contentAlignment = Alignment.Center,
    ) {
        Text(label, color = sheetInk, fontSize = 13.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun TocSheet(
    book: Book,
    data: AppData,
    tab: Int,
    onTab: (Int) -> Unit,
    onChapter: (Int) -> Unit,
    onDeleteMark: (String) -> Unit,
    onClose: () -> Unit,
) {
    val s = LocalStrings.current
    val t = LocalTints.current
    val shape = RoundedCornerShape(20.dp)
    Column(Modifier.padding(horizontal = 20.dp).navigationBarsPadding()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                s.t("Índice"),
                color = t.ink,
                fontFamily = NewsreaderFamily,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
            )
            IconButton(onClick = onClose) { Icon(Icons.Rounded.Close, s.t("Fechar"), tint = t.ink2) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TocChip(s.t("Capítulos"), tab == 0) { onTab(0) }
            TocChip(s.t("Marcadores"), tab == 1) { onTab(1) }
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
                            color = t.ink,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text("${index + 1}", color = t.ink3, fontSize = 10.sp)
                    }
                }
            }
        } else {
            val marks = data.marks.filter { it.bookId == book.id }
            if (marks.isEmpty()) {
                Box(Modifier.fillMaxWidth().height(160.dp), contentAlignment = Alignment.Center) {
                    Text(s.t("Nenhum marcador neste livro"), color = t.ink3, fontSize = 12.sp)
                }
            } else {
                LazyColumn(Modifier.height(420.dp)) {
                    items(marks, key = { it.id }) { mark ->
                        Row(
                            Modifier.fillMaxWidth().padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(mark.text, color = t.ink, fontSize = 12.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                Text(book.chapters.getOrNull(mark.chapter)?.title.orEmpty(), color = t.ink3, fontSize = 9.sp)
                            }
                            IconButton(onClick = { onDeleteMark(mark.id) }) {
                                Icon(Icons.Rounded.Delete, s.t("Remover"), tint = t.ink3, modifier = Modifier.size(18.dp))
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
private fun TocChip(text: String, selected: Boolean, onClick: () -> Unit) {
    val t = LocalTints.current
    Row(
        Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) Brush.linearGradient(t.pop) else Brush.linearGradient(listOf(t.card, t.card)))
            .border(1.dp, if (selected) Color.Transparent else t.line, RoundedCornerShape(16.dp))
            .pressable { onClick() }
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        if (selected) Icon(Icons.Rounded.Check, null, tint = t.onPop, modifier = Modifier.size(13.dp))
        Text(text, color = if (selected) t.onPop else t.ink2, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
    }
}

private fun pageSpeechText(page: Page, chapter: Chapter): String = buildString {
    page.slices.forEachIndexed { index, slice ->
        val previous = page.slices.getOrNull(index - 1)
        if (index > 0 && previous?.block != slice.block) append("\n\n")
        val block = chapter.blocks.getOrNull(slice.block) ?: return@forEachIndexed
        var start = slice.start.coerceIn(0, block.text.length)
        val end = slice.end.coerceIn(start, block.text.length)
        if (index == 0) {
            while (start < end && (block.text[start] == ' ' || block.text[start] == '\n')) start++
        }
        append(block.text, start, end)
    }
}

private fun textAt(blocks: List<app.estante.reader.model.Block>, chapterOffset: Int, max: Int): String {
    var acc = 0
    for (block in blocks) {
        val end = acc + block.text.length
        if (chapterOffset < end && block.type == BlockType.Body) {
            return block.text.substring((chapterOffset - acc).coerceAtLeast(0)).take(max)
        }
        acc = end
    }
    return blocks.firstOrNull { it.type == BlockType.Body }?.text?.take(max) ?: ""
}

private fun formatDuration(seconds: Int): String {
    val m = seconds / 60
    val s = seconds % 60
    return "%d:%02d".format(m, s)
}
