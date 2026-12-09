package app.estante.reader.epub

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.text.Html
import app.estante.reader.model.Block
import app.estante.reader.model.BlockType
import app.estante.reader.model.Book
import app.estante.reader.model.Chapter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.File
import java.io.IOException
import java.io.StringReader
import java.util.UUID
import java.util.zip.ZipFile

class DrmException(val kind: String, message: String) : IOException(message)

data class ImportResult(val book: Book)

object EpubParser {

    suspend fun import(context: Context, uri: Uri): ImportResult = withContext(Dispatchers.IO) {
        val id = UUID.randomUUID().toString()
        val booksDir = File(context.filesDir, "books").apply { mkdirs() }
        val target = File(booksDir, "$id.epub")
        val input = context.contentResolver.openInputStream(uri)
            ?: throw IOException("Não foi possível abrir o arquivo")
        input.use { source -> target.outputStream().use { source.copyTo(it) } }
        try {
            parse(context, target, id)
        } catch (t: Throwable) {
            target.delete()
            cleanup(context, id)
            throw t
        }
    }

    suspend fun importFile(context: Context, source: File): ImportResult = withContext(Dispatchers.IO) {
        val id = UUID.randomUUID().toString()
        val booksDir = File(context.filesDir, "books").apply { mkdirs() }
        val target = File(booksDir, "$id.epub")
        source.copyTo(target, overwrite = true)
        try {
            parse(context, target, id)
        } catch (t: Throwable) {
            target.delete()
            cleanup(context, id)
            throw t
        }
    }

    private fun cleanup(context: Context, id: String) {
        runCatching { File(context.filesDir, "covers/$id.jpg").delete() }
        runCatching { File(context.filesDir, "images/$id").deleteRecursively() }
    }

    private fun parse(context: Context, file: File, id: String): ImportResult {
        ZipFile(file).use { zip ->
            val container = zip.getEntry("META-INF/container.xml")
                ?: throw IOException("Not an EPUB: missing container.xml")
            val containerXml = readText(zip, container)
            val rootPath = Regex("""full-path\s*=\s*"([^"]+)"""").find(containerXml)?.groupValues?.get(1)
                ?: throw IOException("Not an EPUB: no rootfile")
            checkDrm(zip)
            val opfEntry = zip.getEntry(rootPath) ?: throw IOException("EPUB sem pacote OPF")
            val opf = readText(zip, opfEntry)
            val opfDir = rootPath.substringBeforeLast('/', "")

            val title = firstTag(opf, "dc:title").ifBlank { file.nameWithoutExtension }
            val author = firstTag(opf, "dc:creator")
            val description = firstTag(opf, "dc:description")
            val language = firstTag(opf, "dc:language").ifBlank { "pt-BR" }

            val manifest = runCatching { parseManifest(opf) }.getOrElse { parseManifestFallback(opf) }
                .ifEmpty { parseManifestFallback(opf) }
            val spine = runCatching { parseSpine(opf) }.getOrElse { parseSpineFallback(opf) }
                .ifEmpty { parseSpineFallback(opf) }
            val toc = parseToc(zip, opf, manifest, opfDir)
            val coverHref = parseCoverHref(opf, manifest)

            val chapters = mutableListOf<Chapter>()
            var index = 0
            // shortcut: entradas de TOC com #fragmento não dividem um XHTML grande em capítulos;
            // subir para split por âncora quando um livro real precisar disso.
            for (itemId in spine) {
                val item = manifest[itemId] ?: continue
                if (item.mediaType != null && !item.mediaType.contains("html")) continue
                if (item.properties?.contains("nav") == true) continue
                val path = resolve(opfDir, item.href)
                val entry = zip.getEntry(path) ?: zip.getEntry(Uri.decode(path)) ?: continue
                val raw = readText(zip, entry)
                val blocks = htmlToBlocks(context, zip, raw, id, path.substringBeforeLast('/', ""))
                if (blocks.isEmpty()) continue
                index++
                val tocTitle = toc[normalizeKey(path)]
                val heading = blocks.firstOrNull { it.type == BlockType.Heading }?.text
                val chapterTitle = tocTitle ?: heading ?: "Part $index"
                chapters.add(Chapter(chapterTitle, blocks))
            }
            val merged = mergeShortChapters(chapters)
            if (merged.isEmpty()) throw IOException("This EPUB has no readable text")

            val coverPath = coverHref?.let { extractCover(context, zip, resolve(opfDir, it), id) }
            val totalChars = merged.sumOf { ch -> ch.blocks.sumOf { it.text.length } }
            val book = Book(
                id = id,
                title = clean(title),
                author = clean(author),
                description = clean(description),
                chapters = merged,
                coverPath = coverPath,
                c1 = 0xFF2A2050,
                c2 = 0xFF5B3F8E,
                source = "epub",
                lang = language,
                public = false,
                addedAt = System.currentTimeMillis(),
                pageCount = maxOf(totalChars / 1800, 40),
            )
            return ImportResult(book)
        }
    }

    private fun checkDrm(zip: ZipFile) {
        val entry = zip.getEntry("META-INF/encryption.xml") ?: return
        val xml = readText(zip, entry)
        val algorithms = Regex("""Algorithm\s*=\s*"([^"]+)"""").findAll(xml).map { it.groupValues[1] }.toList()
        val real = algorithms.filterNot {
            it.contains("idpf.org/2008/embedding") || it.contains("ns.adobe.com/pdf/enc#RC")
        }
        if (real.isEmpty()) return
        val lcp = real.any { it.contains("lcp") || it.contains("aes256") } ||
            xml.contains("lcp", ignoreCase = true)
        if (lcp) throw DrmException("lcp", "Este EPUB tem DRM LCP (Readium). O suporte a LCP ainda não está nesta versão.")
        throw DrmException("adept", "Este EPUB tem DRM Adobe ADEPT, que não pode ser aberto sem a ativação Adobe.")
    }

    private data class ManifestItem(val id: String, val href: String, val mediaType: String?, val properties: String?)

    private fun parseManifest(opf: String): Map<String, ManifestItem> {
        val result = mutableMapOf<String, ManifestItem>()
        val parser = xml(opf)
        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            if (event == XmlPullParser.START_TAG && parser.name == "item") {
                val id = parser.getAttributeValue(null, "id") ?: ""
                val href = parser.getAttributeValue(null, "href") ?: ""
                if (id.isNotEmpty()) {
                    result[id] = ManifestItem(
                        id,
                        href,
                        parser.getAttributeValue(null, "media-type"),
                        parser.getAttributeValue(null, "properties"),
                    )
                }
            }
            event = parser.next()
        }
        return result
    }

    private fun parseSpine(opf: String): List<String> {
        val result = mutableListOf<String>()
        val parser = xml(opf)
        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            if (event == XmlPullParser.START_TAG && parser.name == "itemref") {
                parser.getAttributeValue(null, "idref")?.let(result::add)
            }
            event = parser.next()
        }
        return result
    }

    private fun parseManifestFallback(opf: String): Map<String, ManifestItem> {
        val result = mutableMapOf<String, ManifestItem>()
        Regex("""<item\b[^>]*>""", RegexOption.IGNORE_CASE).findAll(opf).forEach { match ->
            val tag = match.value
            val id = XhtmlParser.attr(tag, "id") ?: return@forEach
            val href = XhtmlParser.attr(tag, "href") ?: return@forEach
            result[id] = ManifestItem(
                id,
                href,
                XhtmlParser.attr(tag, "media-type"),
                XhtmlParser.attr(tag, "properties"),
            )
        }
        return result
    }

    private fun parseSpineFallback(opf: String): List<String> =
        Regex("""<itemref\b[^>]*>""", RegexOption.IGNORE_CASE).findAll(opf)
            .mapNotNull { XhtmlParser.attr(it.value, "idref") }
            .toList()

    private fun parseToc(
        zip: ZipFile,
        opf: String,
        manifest: Map<String, ManifestItem>,
        opfDir: String,
    ): Map<String, String> {
        val result = mutableMapOf<String, String>()
        val nav = manifest.values.firstOrNull { it.properties?.contains("nav") == true }
        if (nav != null) {
            val path = resolve(opfDir, nav.href)
            val entry = zip.getEntry(path) ?: zip.getEntry(Uri.decode(path))
            if (entry != null) {
                val html = readText(zip, entry)
                Regex("""<a\s+[^>]*href\s*=\s*"([^"]+)"[^>]*>(.*?)</a>""", RegexOption.DOT_MATCHES_ALL)
                    .findAll(html).forEach { m ->
                        val href = m.groupValues[1].substringBefore('#')
                        val label = clean(m.groupValues[2])
                        if (href.isNotBlank() && label.isNotBlank()) {
                            result[normalizeKey(resolve(opfDir, href))] = label
                        }
                    }
            }
        }
        if (result.isEmpty()) {
            val ncxId = Regex("""<spine[^>]*toc\s*=\s*"([^"]+)"""").find(opf)?.groupValues?.get(1)
            val ncx = ncxId?.let { manifest[it] } ?: manifest.values.firstOrNull { it.mediaType == "application/x-dtbncx+xml" }
            if (ncx != null) {
                val path = resolve(opfDir, ncx.href)
                val entry = zip.getEntry(path) ?: zip.getEntry(Uri.decode(path))
                if (entry != null) {
                    val xml = readText(zip, entry)
                    Regex("""<navPoint[\s\S]*?<text[^>]*>(.*?)</text>[\s\S]*?<content[^>]*src\s*=\s*"([^"]+)"""")
                        .findAll(xml).forEach { m ->
                            val label = clean(m.groupValues[1])
                            val href = m.groupValues[2].substringBefore('#')
                            if (label.isNotBlank() && href.isNotBlank()) {
                                result[normalizeKey(resolve(opfDir, href))] = label
                            }
                        }
                }
            }
        }
        return result
    }

    private fun parseCoverHref(opf: String, manifest: Map<String, ManifestItem>): String? {
        manifest.values.firstOrNull { it.properties?.contains("cover-image") == true }?.let { return it.href }
        val metaCover = Regex("""<meta[^>]*name\s*=\s*"cover"[^>]*content\s*=\s*"([^"]+)"""")
            .find(opf)?.groupValues?.get(1)
        if (metaCover != null) manifest[metaCover]?.let { return it.href }
        return manifest.values.firstOrNull {
            it.mediaType?.startsWith("image/") == true && it.href.contains("cover", ignoreCase = true)
        }?.href
    }

    private fun extractCover(context: Context, zip: ZipFile, path: String, id: String): String? {
        val entry = zip.getEntry(path) ?: zip.getEntry(Uri.decode(path)) ?: return null
        val bytes = zip.getInputStream(entry).use { it.readBytes() }
        val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return null
        val scaled = if (bitmap.width > 900) {
            val h = (bitmap.height * (900f / bitmap.width)).toInt().coerceAtLeast(1)
            Bitmap.createScaledBitmap(bitmap, 900, h, true)
        } else bitmap
        val dir = File(context.filesDir, "covers").apply { mkdirs() }
        val out = File(dir, "$id.jpg")
        out.outputStream().use { scaled.compress(Bitmap.CompressFormat.JPEG, 88, it) }
        return out.absolutePath
    }

    private fun htmlToBlocks(
        context: Context,
        zip: ZipFile,
        raw: String,
        bookId: String,
        chapterDir: String,
    ): List<Block> = XhtmlParser.parse(
        raw = raw,
        decodeText = { Html.fromHtml(it, Html.FROM_HTML_MODE_LEGACY).toString() },
        image = { src ->
            if (src.startsWith("data:") || src.startsWith("http")) null
            else extractImage(context, zip, resolve(chapterDir, src), bookId)
        },
    )

    /** Capítulo curto entra no próximo, como no Shelfish (não no anterior). */
    private fun mergeShortChapters(input: List<Chapter>): List<Chapter> {
        val out = mutableListOf<Chapter>()
        var i = 0
        while (i < input.size) {
            val current = input[i]
            val size = current.blocks.sumOf { it.text.length + if (it.type == BlockType.Image) 400 else 0 }
            if (size < 600 && i < input.lastIndex) {
                val next = input[i + 1]
                out.add(next.copy(blocks = current.blocks + next.blocks))
                i += 2
            } else {
                out.add(current)
                i++
            }
        }
        return out
    }

    private fun extractImage(context: Context, zip: ZipFile, path: String, bookId: String): ImageData? {
        val entry = zip.getEntry(path) ?: zip.getEntry(Uri.decode(path)) ?: return null
        val bytes = zip.getInputStream(entry).use { it.readBytes() }
        val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)
        if (options.outWidth <= 0 || options.outHeight <= 0) return null
        val dir = File(context.filesDir, "images/$bookId").apply { mkdirs() }
        val name = UUID.nameUUIDFromBytes("$path:${bytes.size}".toByteArray()).toString() + ".img"
        val out = File(dir, name)
        if (!out.exists()) out.writeBytes(bytes)
        return ImageData(out.absolutePath, options.outWidth, options.outHeight)
    }

    private fun clean(value: String): String {
        val text = Html.fromHtml(value, Html.FROM_HTML_MODE_LEGACY).toString()
        return text.replace('\u00A0', ' ')
            .replace(Regex("[ \\t]+"), " ")
            .replace(Regex(" *\n *"), "\n")
            .replace(Regex("\n{3,}"), "\n\n")
            .trim()
    }

    private fun firstTag(xml: String, tag: String): String =
        Regex("(?is)<$tag[^>]*>(.*?)</$tag>").find(xml)?.groupValues?.get(1)?.let(::clean).orEmpty()

    private fun xml(text: String): XmlPullParser {
        val factory = XmlPullParserFactory.newInstance()
        factory.isNamespaceAware = false
        val parser = factory.newPullParser()
        parser.setInput(StringReader(text))
        return parser
    }

    private fun readText(zip: ZipFile, entry: java.util.zip.ZipEntry): String {
        val bytes = zip.getInputStream(entry).use { it.readBytes() }
        val head = String(bytes.copyOf(minOf(bytes.size, 256)), Charsets.ISO_8859_1)
        val declared = Regex("""encoding\s*=\s*["']([A-Za-z0-9_\-]+)""", RegexOption.IGNORE_CASE)
            .find(head)?.groupValues?.get(1)
        val charset = declared?.let { runCatching { java.nio.charset.Charset.forName(it) }.getOrNull() }
            ?: Charsets.UTF_8
        val text = String(bytes, charset)
        return if (charset == Charsets.UTF_8 && text.contains('\uFFFD')) {
            String(bytes, Charsets.ISO_8859_1)
        } else {
            text
        }
    }

    private fun resolve(baseDir: String, href: String): String {
        val decoded = Uri.decode(href.substringBefore('#'))
        val combined = if (baseDir.isBlank()) decoded else "$baseDir/$decoded"
        val parts = ArrayDeque<String>()
        combined.replace('\\', '/').split('/').forEach { part ->
            when (part) {
                "", "." -> Unit
                ".." -> if (parts.isNotEmpty()) parts.removeLast()
                else -> parts.addLast(part)
            }
        }
        return parts.joinToString("/")
    }

    private fun normalizeKey(path: String): String = Uri.decode(path).lowercase()
}
