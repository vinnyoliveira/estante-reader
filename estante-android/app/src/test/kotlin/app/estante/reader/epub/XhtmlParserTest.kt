package app.estante.reader.epub

import app.estante.reader.model.BlockType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class XhtmlParserTest {
    private fun decode(text: String) = text.replace("&amp;", "&").replace("&nbsp;", " ")

    @Test
    fun keepsParagraphsHeadingsQuotesAndInlineStyles() {
        val html = """
            <html><head><title>x</title><style>p{}</style></head><body>
            <h1>Chapter</h1>
            <p>Hello <b>bold</b> and <i>italic</i>.</p>
            <blockquote><p>Quoted</p></blockquote>
            </body></html>
        """.trimIndent()
        val blocks = XhtmlParser.parse(html, ::decode)
        assertEquals(listOf(BlockType.Heading, BlockType.Body, BlockType.Quote), blocks.map { it.type })
        assertEquals("Hello bold and italic.", blocks[1].text)
        assertEquals(2, blocks[1].styles.size)
        assertTrue(blocks[1].styles[0].bold)
        assertTrue(blocks[1].styles[1].italic)
        assertEquals("Chapter", blocks[0].text)
    }

    @Test
    fun collapsesSourceWhitespaceAndDecodesEntities() {
        val html = "<p>One\n      two &amp; three&nbsp;four</p>"
        val blocks = XhtmlParser.parse(html, ::decode)
        assertEquals("One two & three four", blocks.single().text)
    }

    @Test
    fun brBecomesALineBreakAndDropsScripts() {
        val html = "<p>Line one<br/>Line two</p><script>alert(1)</script><p>After</p>"
        val blocks = XhtmlParser.parse(html, ::decode)
        assertEquals("Line one\nLine two", blocks[0].text)
        assertEquals("After", blocks[1].text)
    }

    @Test
    fun preservesStanzaBreakAndBoldAfterBreak() {
        val blocks = XhtmlParser.parse("<p>a<br/><br/><b>b</b></p>", ::decode)
        assertEquals("a\n\nb", blocks.single().text)
        assertEquals("b", blocks.single().text.substring(3))
        assertTrue(blocks.single().styles.single().bold)
    }

    @Test
    fun filtersPagebreaksHiddenContentAndTocNav() {
        val html = """
            <div class="center"><span epub:type="pagebreak">169</span></div>
            <nav epub:type="toc"><ol><li><a href="#x">Contents</a></li></ol></nav>
            <p hidden>secret</p>
            <p>Text</p>
        """.trimIndent()
        val blocks = XhtmlParser.parse(html, ::decode)
        assertEquals(1, blocks.size)
        assertEquals("Text", blocks.single().text)
    }

    @Test
    fun cssClassesAndStylesBecomeInlineStyles() {
        val html = """<p><span class="italic">x</span> <span style="font-weight: bold">y</span> <cite>Book</cite></p>"""
        val blocks = XhtmlParser.parse(html, ::decode)
        val block = blocks.single()
        assertEquals("x y Book", block.text)
        assertEquals(3, block.styles.size)
        assertTrue(block.styles[0].italic)
        assertTrue(block.styles[1].bold)
        assertTrue(block.styles[2].italic)
    }

    @Test
    fun bareLessThanStaysInText() {
        val blocks = XhtmlParser.parse("<p>2 < 3 dollars.</p>", ::decode)
        assertEquals("2 < 3 dollars.", blocks.single().text)
    }

    @Test
    fun listItemGetsABullet() {
        val blocks = XhtmlParser.parse("<ul><li>Alpha</li><li>Beta</li></ul>", ::decode)
        assertEquals("• Alpha", blocks[0].text)
        assertEquals("• Beta", blocks[1].text)
    }

    @Test
    fun imageBecomesAnImageBlock() {
        val blocks = XhtmlParser.parse(
            "<p>Before</p><img src=\"pic.jpg\" alt=\"Picture\"/>",
            ::decode,
        ) { src -> if (src == "pic.jpg") ImageData("path", 800, 1200) else null }
        assertEquals(2, blocks.size)
        assertEquals(BlockType.Image, blocks[1].type)
        assertEquals("Picture", blocks[1].text)
        assertEquals("path", blocks[1].image)
        assertEquals(800, blocks[1].imageWidth)
        assertEquals(1200, blocks[1].imageHeight)
    }

    @Test
    fun unknownImageFallsBackToAlt() {
        val blocks = XhtmlParser.parse("<img src=\"missing.jpg\" alt=\"Fallback\"/>", ::decode)
        assertEquals(BlockType.Body, blocks.single().type)
        assertEquals("Fallback", blocks.single().text)
    }

    @Test
    fun boldSpanCoversOnlyTheMarkedWord() {
        val blocks = XhtmlParser.parse("<p>a <strong>b</strong> c</p>", ::decode)
        val style = blocks.single().styles.single()
        assertEquals("a b c", blocks.single().text)
        assertEquals("b", blocks.single().text.substring(style.start, style.end))
        assertFalse(style.italic)
    }
}
