package app.estante.reader.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.estante.reader.epub.Page
import app.estante.reader.epub.Slice
import app.estante.reader.i18n.I18nData
import app.estante.reader.i18n.LocalStrings
import app.estante.reader.i18n.Strings
import app.estante.reader.model.Block
import app.estante.reader.model.BlockType
import app.estante.reader.model.Chapter
import app.estante.reader.model.Settings
import app.estante.reader.ui.components.PageAtmosphere
import app.estante.reader.ui.components.PageCurl
import app.estante.reader.ui.components.PageWear
import app.estante.reader.ui.theme.EstanteTheme
import app.estante.reader.ui.theme.LiterataFamily
import app.estante.reader.ui.theme.LocalTints

private val sampleChapter = Chapter(
    "Chapter I",
    listOf(
        Block(BlockType.Body, "“My dear Mr. Bennet,” said his lady to him one day, “have you heard that Netherfield Park is let at last?”"),
        Block(BlockType.Body, "Mr. Bennet replied that he had not."),
        Block(BlockType.Body, "“But it is,” returned she; “for Mrs. Long has just been here, and she told me all about it.”"),
        Block(BlockType.Body, "Mr. Bennet made no answer."),
        Block(BlockType.Body, "“Do you not want to know who has taken it?” cried his wife impatiently."),
        Block(BlockType.Body, "“You want to tell me, and I have no objection to hearing it.”"),
        Block(BlockType.Body, "This was invitation enough."),
        Block(BlockType.Body, "“Why, my dear, you must know, Mrs. Long says that Netherfield is taken by a young man of large fortune from the north of England.”"),
    ),
)

private val samplePage = Page(
    chapter = 0,
    slices = sampleChapter.blocks.mapIndexed { index, block -> Slice(index, 0, block.text.length) },
    offset = 0,
)

private val samplePageNext = Page(
    chapter = 0,
    slices = sampleChapter.blocks.drop(4).mapIndexed { index, block ->
        Slice(index + 4, 0, block.text.length)
    },
    offset = sampleChapter.blocks.take(4).sumOf { it.text.length },
)

@Composable
private fun PreviewFrame(theme: String, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalStrings provides Strings(I18nData(), "pt-BR")) {
        EstanteTheme(theme) {
            val t = LocalTints.current
            Box(Modifier.fillMaxSize().background(t.bg)) {
                ReaderEnergy()
                content()
            }
        }
    }
}

@Preview(name = "Leitor · topo", widthDp = 390, heightDp = 130, showBackground = true)
@Composable
private fun ReaderTopPreview() {
    PreviewFrame("afterglow") {
        val t = LocalTints.current
        Column {
            ReaderTopBar(
                title = "Chapter I",
                progress = .67f,
                ink = t.ink,
                ink2 = t.ink2,
                colors = t.pop,
                marked = false,
                sessionSeconds = 37 * 60 + 23,
                onBack = {},
                onBookmark = {},
                onToc = {},
            )
            Box(Modifier.fillMaxWidth().height(3.dp).background(t.ink.copy(alpha = .06f))) {
                Box(Modifier.fillMaxWidth(.67f).height(3.dp).background(androidx.compose.ui.graphics.Brush.horizontalGradient(t.pop)))
            }
        }
    }
}

@Composable
private fun ReaderPageFrame(theme: String, page: Int = 0, curl: Float? = null) {
    PreviewFrame(theme) {
        val t = LocalTints.current
        val body = TextStyle(
            fontFamily = LiterataFamily,
            fontSize = 18.sp,
            lineHeight = 31.sp,
            color = t.ink,
            letterSpacing = .1.sp,
        )
        val heading = body.copy(fontSize = 30.sp, lineHeight = 33.sp, fontWeight = FontWeight.SemiBold)
        val quote = body.copy(color = t.ink2, fontStyle = FontStyle.Italic)
        val styleFor: (BlockType) -> TextStyle = { type ->
            when (type) {
                BlockType.Heading -> heading
                BlockType.Quote -> quote
                else -> body
            }
        }
        Column(Modifier.fillMaxSize()) {
            ReaderTopBar(
                title = "Chapter I",
                progress = .67f,
                ink = t.ink,
                ink2 = t.ink2,
                colors = t.pop,
                marked = false,
                sessionSeconds = 37 * 60 + 23,
                onBack = {},
                onBookmark = {},
                onToc = {},
            )
            Box(Modifier.fillMaxWidth().height(3.dp).background(t.ink.copy(alpha = .06f))) {
                Box(Modifier.fillMaxWidth(.67f).height(3.dp).background(androidx.compose.ui.graphics.Brush.horizontalGradient(t.pop)))
            }
            Box(Modifier.weight(1f)) {
                if (curl == null) {
                    PageContent(theme, samplePage, page, styleFor)
                } else {
                    Box(Modifier.fillMaxSize()) {
                        PageContent(theme, samplePage, 0, styleFor)
                        PageCurl(
                            progress = { curl },
                            modifier = Modifier.fillMaxSize(),
                            current = { PageContent(theme, samplePage, 0, styleFor) },
                            next = { PageContent(theme, samplePageNext, 1, styleFor, topSpace = 220) },
                        )
                    }
                }
            }
            ReaderFooter(page = 3, total = 12, ink = t.ink3, tint = t.rc1)
            ReaderBottomBar(
                alpha = 1f,
                ink = t.ink,
                tint = t.rc1,
                onPrev = {},
                onNext = {},
                onAppearance = {},
                onQuote = {},
                nextEnabled = true,
                prevEnabled = true,
            )
        }
    }
}

@Composable
private fun PageContent(
    theme: String,
    page: Page,
    index: Int,
    styleFor: (BlockType) -> TextStyle,
    topSpace: Int = 0,
) {
    Box(Modifier.fillMaxSize()) {
        PageAtmosphere(theme, 0, index, Modifier.fillMaxSize())
        Box(
            Modifier
                .fillMaxSize()
                .padding(horizontal = 26.dp, vertical = 8.dp)
                .padding(top = topSpace.dp),
        ) {
            PageBody(page, sampleChapter, styleFor, 18f, 1.25f, Modifier.fillMaxSize())
        }
        PageWear(theme, 0, index, Modifier.fillMaxSize())
    }
}

@Preview(name = "Leitor · página", widthDp = 390, heightDp = 860, showBackground = true)
@Composable
private fun ReaderPagePreview() {
    ReaderPageFrame("afterglow")
}

@Preview(name = "Leitor · Pergaminho", widthDp = 390, heightDp = 860, showBackground = true)
@Composable
private fun ReaderPergaminhoPreview() {
    ReaderPageFrame("pergaminho", page = 3)
}

@Preview(name = "Leitor · Pergaminho manchado", widthDp = 390, heightDp = 860, showBackground = true)
@Composable
private fun ReaderPergaminhoStainPreview() {
    ReaderPageFrame("pergaminho", page = 4)
}

@Preview(name = "Leitor · foleado", widthDp = 390, heightDp = 860, showBackground = true)
@Composable
private fun ReaderCurlPreview() {
    ReaderPageFrame("pergaminho", curl = .55f)
}

@Preview(name = "Leitor · OLED", widthDp = 390, heightDp = 860, showBackground = true)
@Composable
private fun ReaderOledPreview() {
    ReaderPageFrame("oled")
}

@Preview(name = "Leitor · Revista", widthDp = 390, heightDp = 860, showBackground = true)
@Composable
private fun ReaderRevistaPreview() {
    ReaderPageFrame("revista")
}

@Preview(name = "Leitor · Prisma", widthDp = 390, heightDp = 860, showBackground = true)
@Composable
private fun ReaderPrismaPreview() {
    ReaderPageFrame("prisma")
}

@Preview(name = "Leitor · Aurora", widthDp = 390, heightDp = 860, showBackground = true)
@Composable
private fun ReaderAuroraPreview() {
    ReaderPageFrame("aurora")
}

@Preview(name = "Leitor · menu", widthDp = 390, heightDp = 760, showBackground = true)
@Composable
private fun AppearancePreview() {
    CompositionLocalProvider(LocalStrings provides Strings(I18nData(), "pt-BR")) {
        EstanteTheme("afterglow") {
            Box(Modifier.fillMaxSize().background(Color(0xFF08070C))) {
                AppearanceSheet(
                    settings = Settings(),
                    focusMode = false,
                    onFocusChange = {},
                    onScale = {},
                    onMode = {},
                    onFace = {},
                    onSpacing = {},
                    onBrightness = {},
                    onClose = {},
                )
            }
        }
    }
}
