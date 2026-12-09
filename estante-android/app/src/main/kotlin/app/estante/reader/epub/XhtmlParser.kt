package app.estante.reader.epub

import app.estante.reader.model.Block
import app.estante.reader.model.BlockType
import app.estante.reader.model.InlineStyle

internal data class ImageData(val path: String, val width: Int, val height: Int)

/**
 * XHTML -> paragrafos. Mantem a estrutura do Shelfish: tags de bloco quebram
 * paragrafo, titulos e citacoes preservam o tipo, e b/i/strong/em viram ranges
 * de estilo. O conteudo de head/script/style/title/math e descartado.
 * `decodeText` resolve entidades HTML; `image` extrai o arquivo da imagem.
 */
internal object XhtmlParser {

    private val blockTags = setOf(
        "p", "div", "h1", "h2", "h3", "h4", "h5", "h6", "li", "blockquote",
        "tr", "section", "article", "header", "footer", "figure", "figcaption",
        "dd", "dt", "pre", "hr", "aside",
    )
    private val headingTags = setOf("h1", "h2", "h3", "h4", "h5", "h6")
    private val boldTags = setOf("b", "strong")
    private val italicTags = setOf("i", "em", "cite")
    private val dropTags = setOf("head", "script", "style", "title", "math")

    private data class InlineFlags(val bold: Boolean, val italic: Boolean)

    fun parse(
        raw: String,
        decodeText: (String) -> String = { it },
        image: (String) -> ImageData? = { null },
    ): List<Block> {
        val blocks = mutableListOf<Block>()
        val buffer = StringBuilder()
        val styles = mutableListOf<InlineStyle>()
        var headingDepth = 0
        var quoteDepth = 0
        var preDepth = 0
        var boldDepth = 0
        var italicDepth = 0
        var skipTag: String? = null
        var skipDepth = 0
        var listItem = false
        val spanStack = ArrayDeque<InlineFlags>()

        fun append(text: String) {
            if (text.isEmpty()) return
            val value = if (preDepth > 0) {
                text.replace('\u00A0', ' ').replace("\r\n", "\n").replace('\r', '\n')
            } else {
                text.replace('\u00A0', ' ')
                    .replace(Regex("[ \\t\\r\\n\\f]+"), " ")
            }
            if (value.isEmpty()) return
            val text = if (preDepth == 0 && buffer.isNotEmpty() && buffer.last() == '\n') {
                value.trimStart(' ')
            } else {
                value
            }
            if (text.isEmpty()) return
            if (listItem && buffer.isEmpty()) {
                buffer.append("• ")
                listItem = false
            }
            val start = buffer.length
            buffer.append(text)
            if (boldDepth > 0 || italicDepth > 0) {
                styles.add(InlineStyle(start, buffer.length, boldDepth > 0, italicDepth > 0))
            }
        }

        fun flush() {
            if (buffer.isBlank()) {
                buffer.clear()
                styles.clear()
                return
            }
            val rawText = buffer.toString()
            val leading = rawText.indexOfFirst { !it.isWhitespace() }.let { if (it < 0) rawText.length else it }
            val text = rawText.trim()
            val adjusted = styles.mapNotNull { style ->
                val start = (style.start - leading).coerceAtLeast(0)
                val end = (style.end - leading).coerceAtMost(text.length)
                if (end <= start) null else style.copy(start = start, end = end)
            }
            if (text.isNotEmpty()) {
                val type = when {
                    headingDepth > 0 -> BlockType.Heading
                    quoteDepth > 0 -> BlockType.Quote
                    else -> BlockType.Body
                }
                blocks.add(Block(type = type, text = text, styles = merge(adjusted)))
            }
            buffer.clear()
            styles.clear()
        }

        fun lineBreak() {
            while (buffer.isNotEmpty() && buffer.last() == ' ') {
                buffer.deleteCharAt(buffer.length - 1)
            }
            buffer.append('\n')
        }

        fun textNode(value: String) {
            if (value.isEmpty()) return
            if (value.isBlank()) append(" ") else append(decodeText(value))
        }

        var i = 0
        while (i < raw.length) {
            val lt = raw.indexOf('<', i)
            if (lt < 0) {
                if (skipTag == null) textNode(raw.substring(i))
                break
            }
            if (lt > i && skipTag == null) textNode(raw.substring(i, lt))
            if (raw.startsWith("<!--", lt)) {
                val end = raw.indexOf("-->", lt + 4)
                i = if (end < 0) raw.length else end + 3
                continue
            }
            if (raw.startsWith("<![CDATA[", lt)) {
                val end = raw.indexOf("]]>", lt + 9)
                if (skipTag == null && end > 0) append(decodeText(raw.substring(lt + 9, end)))
                i = if (end < 0) raw.length else end + 3
                continue
            }
            val gt = tagEnd(raw, lt + 1)
            if (gt < 0) break
            val tag = raw.substring(lt + 1, gt).trim()
            i = gt + 1
            if (tag.isEmpty() || tag.startsWith("!") || tag.startsWith("?")) continue
            var closing = false
            var body = tag
            if (body.startsWith("/")) {
                closing = true
                body = body.substring(1).trim()
            }
            val selfClosing = body.endsWith("/")
            if (selfClosing) body = body.dropLast(1).trim()
            val name = tagName(body)
            if (name.isEmpty()) continue
            if (name.firstOrNull()?.isLetter() != true) {
                if (skipTag == null) append("<")
                i = lt + 1
                continue
            }

            if (skipTag != null) {
                if (name == skipTag && !selfClosing) {
                    if (closing) {
                        skipDepth--
                        if (skipDepth <= 0) skipTag = null
                    } else {
                        skipDepth++
                    }
                }
                continue
            }
            if (!closing && shouldSkip(body)) {
                if (!selfClosing) {
                    skipTag = name
                    skipDepth = 1
                }
                continue
            }
            if (name in dropTags && !closing) {
                if (!selfClosing) {
                    skipTag = name
                    skipDepth = 1
                }
                continue
            }

            when {
                name == "br" -> if (!closing) lineBreak()
                name == "hr" -> if (!closing) flush()
                name == "img" || name == "image" -> if (!closing) {
                    flush()
                    val src = attr(body, "src") ?: attr(body, "xlink:href") ?: attr(body, "href")
                    val alt = attr(body, "alt") ?: attr(body, "title") ?: ""
                    if (!src.isNullOrBlank() && !src.startsWith("data:")) {
                        val data = image(src)
                        if (data != null) {
                            blocks.add(
                                Block(
                                    type = BlockType.Image,
                                    text = alt,
                                    image = data.path,
                                    imageWidth = data.width,
                                    imageHeight = data.height,
                                ),
                            )
                        } else if (alt.isNotBlank()) {
                            blocks.add(Block(type = BlockType.Body, text = alt))
                        }
                    } else if (alt.isNotBlank()) {
                        blocks.add(Block(type = BlockType.Body, text = alt))
                    }
                }
                name in boldTags -> if (!selfClosing) {
                    if (closing) boldDepth = (boldDepth - 1).coerceAtLeast(0) else boldDepth++
                }
                name in italicTags -> if (!selfClosing) {
                    if (closing) italicDepth = (italicDepth - 1).coerceAtLeast(0) else italicDepth++
                }
                name == "span" -> if (!selfClosing) {
                    if (closing) {
                        spanStack.removeLastOrNull()?.let { flags ->
                            if (flags.bold) boldDepth = (boldDepth - 1).coerceAtLeast(0)
                            if (flags.italic) italicDepth = (italicDepth - 1).coerceAtLeast(0)
                        }
                    } else {
                        val flags = inlineFlags(body)
                        spanStack.addLast(flags)
                        if (flags.bold) boldDepth++
                        if (flags.italic) italicDepth++
                    }
                }
                name in headingTags -> if (!selfClosing) {
                    if (closing) {
                        flush()
                        headingDepth = (headingDepth - 1).coerceAtLeast(0)
                    } else {
                        flush()
                        headingDepth++
                    }
                }
                name == "blockquote" -> if (!selfClosing) {
                    if (closing) {
                        flush()
                        quoteDepth = (quoteDepth - 1).coerceAtLeast(0)
                    } else {
                        flush()
                        quoteDepth++
                    }
                }
                name == "pre" -> if (!selfClosing) {
                    if (closing) {
                        flush()
                        preDepth = (preDepth - 1).coerceAtLeast(0)
                    } else {
                        flush()
                        preDepth++
                    }
                }
                name == "li" -> if (!selfClosing) {
                    flush()
                    listItem = !closing
                }
                name == "td" || name == "th" -> if (!closing) {
                    if (buffer.isNotEmpty()) append(" · ")
                }
                name in blockTags -> if (!selfClosing) {
                    flush()
                }
            }
        }
        flush()
        return blocks
    }

    private fun shouldSkip(body: String): Boolean {
        val type = attr(body, "epub:type")?.lowercase().orEmpty()
        val role = attr(body, "role")?.lowercase().orEmpty()
        val cls = attr(body, "class")?.lowercase().orEmpty()
        val style = attr(body, "style")?.lowercase()?.replace(" ", "").orEmpty()
        return type.split(Regex("\\s+")).any { it in setOf("pagebreak", "page-list", "toc", "landmarks") } ||
            role == "doc-pagebreak" ||
            cls.split(Regex("\\s+")).any {
                it.contains("pagebreak") || it == "pagenum" || it == "page-number" || it == "page-num"
            } ||
            Regex("""(?:^|\s)hidden(?:\s|=|/|$)""", RegexOption.IGNORE_CASE).containsMatchIn(body) ||
            attr(body, "aria-hidden")?.equals("true", ignoreCase = true) == true ||
            style.contains("display:none") ||
            style.contains("visibility:hidden")
    }

    private fun inlineFlags(body: String): InlineFlags {
        val cls = attr(body, "class")?.lowercase().orEmpty().split(Regex("\\s+"))
        val style = attr(body, "style")?.lowercase()?.replace(" ", "").orEmpty()
        val bold = cls.any { it in setOf("bold", "strong", "b") } ||
            style.contains("font-weight:bold") ||
            style.contains("font-weight:600") ||
            style.contains("font-weight:700") ||
            style.contains("font-weight:800") ||
            style.contains("font-weight:900")
        val italic = cls.any { it in setOf("italic", "em", "emphasis", "i") } ||
            style.contains("font-style:italic") ||
            style.contains("font-style:oblique")
        return InlineFlags(bold, italic)
    }

    private fun merge(styles: List<InlineStyle>): List<InlineStyle> {
        if (styles.size < 2) return styles
        val sorted = styles.filter { it.end > it.start }.sortedBy { it.start }
        val out = mutableListOf<InlineStyle>()
        for (style in sorted) {
            val last = out.lastOrNull()
            if (last != null && last.bold == style.bold && last.italic == style.italic && style.start <= last.end) {
                out[out.lastIndex] = last.copy(end = maxOf(last.end, style.end))
            } else {
                out.add(style)
            }
        }
        return out
    }

    private fun tagEnd(raw: String, from: Int): Int {
        var quote = 0.toChar()
        var i = from
        while (i < raw.length) {
            val c = raw[i]
            if (quote != 0.toChar()) {
                if (c == quote) quote = 0.toChar()
            } else if (c == '"' || c == '\'') {
                quote = c
            } else if (c == '>') {
                return i
            }
            i++
        }
        return -1
    }

    private fun tagName(tag: String): String {
        val end = tag.indexOfFirst { it.isWhitespace() || it == '/' }
        val name = if (end < 0) tag else tag.substring(0, end)
        return name.lowercase()
    }

    internal fun attr(tag: String, name: String): String? {
        val re = Regex(
            """(?:^|\s)${Regex.escape(name)}\s*=\s*(?:"([^"]*)"|'([^']*)'|([^\s>]+))""",
            RegexOption.IGNORE_CASE,
        )
        val match = re.find(tag) ?: return null
        return match.groupValues[1].ifEmpty {
            match.groupValues[2].ifEmpty { match.groupValues[3] }
        }.ifEmpty { null }
    }
}
