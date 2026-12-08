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
    ),
)

private val samplePage = Page(
    chapter = 0,
    slices = listOf(
        Slice(0, 0, sampleChapter.blocks[0].text.length),
        Slice(1, 0, sampleChapter.blocks[1].text.length),
        Slice(2, 0, sampleChapter.blocks[2].text.length),
        Slice(3, 0, sampleChapter.blocks[3].text.length),
    ),
    offset = 0,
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

@Preview(name = "Leitor · página", widthDp = 390, heightDp = 860, showBackground = true)
@Composable
private fun ReaderPagePreview() {
    PreviewFrame("afterglow") {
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
            Box(Modifier.weight(1f).padding(horizontal = 26.dp, vertical = 8.dp)) {
                PageBody(samplePage, sampleChapter, styleFor, 18f, 1.25f)
            }
            ReaderBottomBar(
                alpha = 1f,
                ink = t.ink,
                tint = t.rc1,
                onPrev = {},
                onNext = {},
                onAppearance = {},
                onExit = {},
                nextEnabled = true,
                prevEnabled = true,
            )
        }
    }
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
                    onClose = {},
                )
            }
        }
    }
}
