package app.estante.reader.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import app.estante.reader.data.Store
import app.estante.reader.data.fractionOf
import app.estante.reader.epub.DrmException
import app.estante.reader.epub.EpubParser
import app.estante.reader.model.AppData
import app.estante.reader.model.Book
import app.estante.reader.model.BookProgress
import app.estante.reader.model.Mark
import app.estante.reader.model.Settings
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File
import java.time.LocalDate
import java.time.ZoneOffset

class AppViewModel(app: Application) : AndroidViewModel(app) {
    private val store = Store(app)
    val data: StateFlow<AppData> = store.state
    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val messages = _messages.asSharedFlow()
    private val _importing = MutableStateFlow(false)
    val importing: StateFlow<Boolean> = _importing

    private var timerJob: Job? = null
    private var pendingSeconds = 0L

    init {
        viewModelScope.launch { store.load() }
    }

    fun importEpub(uri: Uri) {
        if (_importing.value) return
        _importing.value = true
        viewModelScope.launch {
            try {
                val result = EpubParser.import(getApplication(), uri)
                store.addBooks(listOf(result.book))
                _messages.emit("Livro importado: ${result.book.title}")
            } catch (d: DrmException) {
                _messages.emit(d.message ?: "Este livro tem DRM")
            } catch (t: Throwable) {
                _messages.emit(t.message ?: "Não consegui ler este EPUB")
            } finally {
                _importing.value = false
            }
        }
    }

    fun importFile(file: File, deleteAfter: Boolean = false) {
        if (_importing.value) return
        _importing.value = true
        viewModelScope.launch {
            try {
                val result = EpubParser.importFile(getApplication(), file)
                store.addBooks(listOf(result.book))
                _messages.emit("Livro importado: ${result.book.title}")
            } catch (d: DrmException) {
                _messages.emit(d.message ?: "Este livro tem DRM")
            } catch (t: Throwable) {
                _messages.emit(t.message ?: "Não consegui ler este EPUB")
            } finally {
                _importing.value = false
                if (deleteAfter) file.delete()
            }
        }
    }

    fun openBook(id: String) {
        store.openBook(id)
        startTimer()
    }

    fun closeReader() {
        stopTimer()
    }

    fun setProgress(book: Book, chapter: Int, offset: Int, finished: Boolean = false) {
        val before = book.chapters.take(chapter).sumOf { it.charCount }
        val fraction = ((before + offset).toFloat() / book.totalChars.coerceAtLeast(1)).coerceIn(0f, 1f)
        store.setProgress(book.id, BookProgress(chapter, offset, fraction, finished))
    }

    fun updateSettings(transform: (Settings) -> Settings) = store.updateSettings(transform)

    fun addPagesRead() = store.addPagesRead()

    fun removeBook(id: String) = store.removeBook(id)

    fun toggleMark(book: Book, chapter: Int, offset: Int, text: String): Boolean =
        store.toggleMark(book, chapter, offset, text)

    fun addQuote(book: Book, chapter: Int, offset: Int, text: String) =
        store.addQuote(book, chapter, offset, text)

    fun removeQuote(id: String) = store.removeQuote(id)

    fun markFor(bookId: String, chapter: Int, offset: Int): Mark? =
        data.value.marks.firstOrNull {
            it.bookId == bookId && it.chapter == chapter && kotlin.math.abs(it.offset - offset) < 150
        }

    fun fraction(bookId: String): Float = data.value.fractionOf(bookId)

    fun todaySeconds(): Long {
        val day = LocalDate.now(ZoneOffset.UTC).toEpochDay().toString()
        return data.value.habit.secondsByDay[day] ?: 0L
    }

    fun streak(): Int {
        val secs = data.value.habit.secondsByDay
        val goal = data.value.settings.goal * 60L
        var day = LocalDate.now(ZoneOffset.UTC)
        var count = 0
        if ((secs[day.toEpochDay().toString()] ?: 0L) < goal) day = day.minusDays(1)
        while ((secs[day.toEpochDay().toString()] ?: 0L) >= goal) {
            count++
            day = day.minusDays(1)
        }
        return count
    }

    private fun startTimer() {
        if (timerJob?.isActive == true) return
        timerJob = viewModelScope.launch {
            while (isActive) {
                delay(1000)
                pendingSeconds++
                if (pendingSeconds >= 20) flushSeconds()
            }
        }
    }

    private fun stopTimer() {
        timerJob?.cancel()
        timerJob = null
        flushSeconds()
    }

    private fun flushSeconds() {
        if (pendingSeconds > 0) {
            val seconds = pendingSeconds
            pendingSeconds = 0
            store.addSeconds(seconds)
        }
    }

    override fun onCleared() {
        stopTimer()
        super.onCleared()
    }
}
