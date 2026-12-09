package app.estante.reader.epub

import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Constraints
import app.estante.reader.model.Block
import app.estante.reader.model.BlockType
import app.estante.reader.model.Chapter
import app.estante.reader.model.annotated

/** Trecho de um bloco que cabe numa página. */
data class Slice(val block: Int, val start: Int, val end: Int, val height: Int = 0, val width: Int = 0)

/** Página = fatias de blocos do mesmo capítulo. offset é o caractere inicial no capítulo. */
data class Page(
    val chapter: Int,
    val slices: List<Slice>,
    val offset: Int,
)

/**
 * Paginação por linha (não por parágrafo inteiro): cada página é preenchida até a última
 * linha que cabe. Evita os vãos de 30% do Estante. Capítulo novo sempre começa em página nova.
 * shortcut: corte em fronteira de linha; re-render do trecho com a mesma largura/estilo
 * reproduz as mesmas quebras (texto alinhado à esquerda). Revisar se entrar justificação.
 */
object Paginator {

    fun paginate(
        chapterIndex: Int,
        chapter: Chapter,
        measurer: TextMeasurer,
        width: Int,
        height: Int,
        body: TextStyle,
        heading: TextStyle,
        quote: TextStyle,
        blockGapPx: Float,
        bodyLinePx: Float,
    ): List<Page> {
        if (width <= 0 || height <= 0 || chapter.blocks.isEmpty()) return emptyList()
        val pages = mutableListOf<Page>()
        var slices = mutableListOf<Slice>()
        var offsets = mutableListOf<Int>()
        var used = 0f
        var pageStart = 0

        fun flush() {
            if (slices.isNotEmpty()) {
                pages.add(Page(chapterIndex, slices.toList(), pageStart))
                slices = mutableListOf()
                offsets = mutableListOf()
                used = 0f
            }
        }

        var beforeChars = 0
        for (bi in chapter.blocks.indices) {
            val block = chapter.blocks[bi]
            if (block.type == BlockType.Image && block.image != null) {
                val gap = if (slices.isEmpty()) 0f else blockGapPx
                val naturalWidth = if (block.imageWidth > 0) {
                    minOf(
                        width.toFloat(),
                        maxOf(block.imageWidth * 1.5f, width * .18f),
                    )
                } else {
                    width.toFloat()
                }
                val naturalHeight = if (block.imageWidth > 0) {
                    naturalWidth * block.imageHeight / block.imageWidth
                } else {
                    naturalWidth
                }
                val display = minOf(naturalHeight, height * .92f).coerceAtLeast(1f)
                if (slices.isNotEmpty() && used + gap + display > height) flush()
                if (slices.isEmpty()) pageStart = beforeChars
                val gapNow = if (slices.isEmpty()) 0f else blockGapPx
                slices.add(Slice(bi, 0, 0, display.toInt(), naturalWidth.toInt()))
                offsets.add(beforeChars)
                used += gapNow + display
                beforeChars += block.text.length
                continue
            }
            val style = when (block.type) {
                BlockType.Heading -> heading
                BlockType.Quote -> quote
                else -> body
            }
            val layout = measurer.measure(
                text = block.annotated(),
                style = style,
                constraints = Constraints(maxWidth = width),
                maxLines = Int.MAX_VALUE,
            )
            val lineCount = layout.lineCount
            if (lineCount == 0) { beforeChars += block.text.length; continue }

            var line = 0
            while (line < lineCount) {
                val isHeading = block.type == BlockType.Heading
                val startOffset = beforeChars + layout.getLineStart(line)
                if (slices.isEmpty()) pageStart = startOffset

                // Título órfão no pé da página: exige título + 2 linhas de corpo na mesma página.
                if (isHeading && slices.isNotEmpty() && used + blockGapPx + lineHeight(layout, line) + 2 * bodyLinePx > height) {
                    flush()
                    pageStart = startOffset
                    continue
                }

                val gap = if (slices.isEmpty()) 0f else blockGapPx
                var fit = 0
                var cursor = used + gap
                while (line + fit < lineCount) {
                    val lh = lineHeight(layout, line + fit)
                    if (cursor + lh > height) break
                    cursor += lh
                    fit++
                }
                if (fit == 0) {
                    if (slices.isEmpty()) {
                        // Página menor que uma linha (ex.: altura transitória): evita loop infinito.
                        fit = 1
                        cursor = used + gap + lineHeight(layout, line)
                    } else {
                        flush()
                        pageStart = startOffset
                        continue
                    }
                }

                // Viúva: não deixa 1 linha sozinha na página seguinte.
                val remaining = lineCount - (line + fit)
                if (remaining == 1 && fit > 1) fit--

                val start = layout.getLineStart(line)
                val end = layout.getLineEnd(line + fit - 1).coerceAtMost(block.text.length)
                if (end > start) {
                    slices.add(Slice(bi, start, end))
                    offsets.add(startOffset)
                    used = cursor
                }
                line += fit
                if (line < lineCount) flush()
            }
            beforeChars += block.text.length
        }
        flush()
        return pages
    }

    private fun lineHeight(layout: androidx.compose.ui.text.TextLayoutResult, line: Int): Float =
        (layout.getLineBottom(line) - layout.getLineTop(line)).coerceAtLeast(1f)
}
