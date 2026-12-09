package app.estante.reader.data

import android.content.Context
import app.estante.reader.model.AppData
import app.estante.reader.model.Block
import app.estante.reader.model.BlockType
import app.estante.reader.model.Book
import app.estante.reader.model.BookProgress
import app.estante.reader.model.Chapter
import app.estante.reader.model.Mark
import app.estante.reader.model.Quote
import app.estante.reader.model.SeedBook
import app.estante.reader.model.Settings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.updateAndGet
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import java.io.File
import java.util.UUID

class Store(private val context: Context) {
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
    private val file = File(context.filesDir, "state.json")
    private val _state = MutableStateFlow(AppData())
    val state: StateFlow<AppData> = _state.asStateFlow()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val writeLock = Mutex()

    suspend fun load() = withContext(Dispatchers.IO) {
        val loaded = runCatching { json.decodeFromString<AppData>(file.readText()) }.getOrNull() ?: AppData()
        val next = if (!loaded.seeded) {
            loaded.copy(books = seedBooks() + loaded.books, seeded = true)
        } else loaded
        _state.value = next
        if (!loaded.seeded) persist(next)
    }

    fun update(transform: (AppData) -> AppData) {
        val next = _state.updateAndGet(transform)
        scope.launch { writeLock.withLock { persist(next) } }
    }

    fun snapshot(): AppData = _state.value

    private fun persist(data: AppData) {
        runCatching {
            val tmp = File(context.filesDir, "state.json.tmp")
            tmp.writeText(json.encodeToString(AppData.serializer(), data))
            if (file.exists()) file.delete()
            tmp.renameTo(file)
        }
    }

    private fun seedBooks(): List<Book> {
        val text = context.assets.open("data/seed_books.json").bufferedReader().use { it.readText() }
        val seeds = Json { ignoreUnknownKeys = true }.decodeFromString<List<SeedBook>>(text)
        return seeds.map { s ->
            Book(
                id = s.id,
                title = s.title,
                author = s.author,
                description = s.desc,
                chapters = s.chapters.map { ch ->
                    Chapter(ch.title, ch.text.map { Block(BlockType.Body, it) })
                },
                c1 = hex(s.c1),
                c2 = hex(s.c2),
                source = s.source,
                lang = s.lang,
                public = s.public,
                addedAt = 0L,
                pageCount = maxOf(s.chapters.sumOf { c -> c.text.sumOf { it.length } } / 1800, 40),
            )
        }
    }

    private fun hex(value: String): Long =
        0xFF000000L or value.removePrefix("#").toLong(16)

    fun addBooks(books: List<Book>) = update { data ->
        data.copy(books = books + data.books)
    }

    fun removeBook(id: String) {
        runCatching { File(context.filesDir, "books/$id.epub").delete() }
        runCatching { File(context.filesDir, "covers/$id.jpg").delete() }
        runCatching { File(context.filesDir, "images/$id").deleteRecursively() }
        update { data ->
            data.copy(
                books = data.books.filterNot { it.id == id },
                progress = data.progress - id,
                marks = data.marks.filterNot { it.bookId == id },
                quotes = data.quotes.filterNot { it.bookId == id },
                lastId = if (data.lastId == id) null else data.lastId,
            )
        }
    }

    fun openBook(id: String) = update { data ->
        data.copy(
            lastId = id,
            books = data.books.map { if (it.id == id) it.copy(lastOpenedAt = System.currentTimeMillis()) else it },
        )
    }

    fun setProgress(bookId: String, progress: BookProgress) = update { data ->
        val book = data.books.firstOrNull { it.id == bookId }
        val wasFinished = book?.finished == true || (book?.finishedAt ?: 0L) > 0L
        val finished = wasFinished || progress.finished
        data.copy(
            progress = data.progress + (bookId to progress.copy(finished = finished)),
            books = data.books.map {
                when {
                    it.id != bookId -> it
                    finished && it.finishedAt == 0L -> it.copy(finished = true, finishedAt = System.currentTimeMillis())
                    else -> it.copy(finished = finished)
                }
            },
        )
    }

    fun updateSettings(transform: (Settings) -> Settings) = update { data ->
        data.copy(settings = transform(data.settings))
    }

    fun addSeconds(seconds: Long) = update { data ->
        val day = java.time.LocalDate.now(java.time.ZoneOffset.UTC).toEpochDay().toString()
        val habit = data.habit
        val next = habit.copy(secondsByDay = habit.secondsByDay + (day to ((habit.secondsByDay[day] ?: 0L) + seconds)))
        data.copy(habit = next)
    }

    fun addPagesRead(count: Int = 1) = update { data ->
        val day = java.time.LocalDate.now(java.time.ZoneOffset.UTC).toEpochDay().toString()
        val habit = data.habit
        data.copy(
            habit = habit.copy(
                pagesByDay = habit.pagesByDay + (day to ((habit.pagesByDay[day] ?: 0) + count)),
            ),
        )
    }

    fun toggleMark(book: Book, chapter: Int, offset: Int, text: String): Boolean {
        val existing = _state.value.marks.firstOrNull {
            it.bookId == book.id && it.chapter == chapter && kotlin.math.abs(it.offset - offset) < 120
        }
        return if (existing != null) {
            update { it.copy(marks = it.marks - existing) }
            false
        } else {
            update {
                it.copy(
                    marks = it.marks + Mark(
                        id = UUID.randomUUID().toString(),
                        bookId = book.id,
                        chapter = chapter,
                        offset = offset,
                        text = text.take(180),
                        createdAt = System.currentTimeMillis(),
                    ),
                )
            }
            true
        }
    }

    fun addQuote(book: Book, chapter: Int, offset: Int, text: String) {
        val trimmed = text.trim()
        if (trimmed.length < 8) return
        update { data ->
            if (data.quotes.any { it.bookId == book.id && it.text == trimmed }) return@update data
            data.copy(
                quotes = data.quotes + Quote(
                    id = UUID.randomUUID().toString(),
                    bookId = book.id,
                    text = trimmed,
                    chapter = chapter,
                    offset = offset,
                    chapterTitle = book.chapters.getOrNull(chapter)?.title.orEmpty(),
                    createdAt = System.currentTimeMillis(),
                    dueAt = System.currentTimeMillis() + 86_400_000L,
                ),
            )
        }
    }

    fun removeQuote(id: String) = update { data -> data.copy(quotes = data.quotes.filterNot { it.id == id }) }
}

fun AppData.fractionOf(bookId: String): Float {
    val book = books.firstOrNull { it.id == bookId } ?: return 0f
    val progress = progress[bookId] ?: return 0f
    if (progress.finished) return 1f
    val total = book.totalChars.coerceAtLeast(1)
    if (progress.fraction > 0f) return progress.fraction.coerceIn(0f, 1f)
    val chapters = book.chapters
    if (chapters.isEmpty()) return 0f
    val ch = progress.chapter.coerceIn(0, chapters.lastIndex)
    val before = chapters.take(ch).sumOf { it.charCount }
    return ((before + progress.offset).toFloat() / total).coerceIn(0f, 1f)
}
