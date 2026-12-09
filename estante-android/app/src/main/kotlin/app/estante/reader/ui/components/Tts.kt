package app.estante.reader.ui.components

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import java.util.Locale

/**
 * TTS do sistema para a pagina atual. Emite o intervalo de caracteres falado
 * para o leitor destacar a frase, e avisa quando termina para virar a pagina.
 */
class TtsController(private val context: Context) {
    private data class Chunk(val text: String, val base: Int, val id: String)

    private var engine: TextToSpeech? = null
    private var ready = false
    private var languageTag = Locale.getDefault().toLanguageTag()
    private var pending: String? = null
    private var active = false
    private var base = 0
    private var chunkSeq = 0
    private var generation = 0
    private var currentId: String? = null
    private val chunks = java.util.ArrayDeque<Chunk>()
    private val main = Handler(Looper.getMainLooper())

    var onRange: (IntRange) -> Unit = {}
    var onDone: () -> Unit = {}
    var onError: () -> Unit = {}

    fun start() {
        if (engine != null) return
        engine = TextToSpeech(context) { status ->
            ready = status == TextToSpeech.SUCCESS
            if (ready) {
                configure()
                pending?.let { text ->
                    pending = null
                    speak(text)
                }
            } else {
                main.post { onError() }
            }
        }
        engine?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) = Unit

            override fun onDone(utteranceId: String?) {
                main.post {
                    if (!active || utteranceId != currentId) return@post
                    if (chunks.isEmpty()) {
                        active = false
                        currentId = null
                        onDone()
                    } else {
                        playNext()
                    }
                }
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                main.post {
                    if (!active || utteranceId != currentId) return@post
                    active = false
                    currentId = null
                    chunks.clear()
                    onError()
                }
            }

            override fun onRangeStart(utteranceId: String?, start: Int, end: Int, frame: Int) {
                main.post {
                    if (utteranceId != currentId) return@post
                    onRange((base + start) until (base + end))
                }
            }
        })
    }

    fun setLanguage(tag: String) {
        languageTag = tag.ifBlank { Locale.getDefault().toLanguageTag() }
        if (ready) configure()
    }

    fun speak(text: String) {
        val tts = engine ?: return
        if (!ready) {
            pending = text
            return
        }
        if (text.isBlank()) return
        chunks.clear()
        active = true
        chunkSeq = 0
        generation++
        val gen = generation
        var start = 0
        while (start < text.length) {
            var end = minOf(text.length, start + MAX_CHUNK)
            if (end < text.length) {
                val breakAt = text.lastIndexOfAny(charArrayOf('\n', '.', '?', '!', ' '), startIndex = end)
                if (breakAt > start + MAX_CHUNK / 2) end = breakAt + 1
            }
            chunks.addLast(Chunk(text.substring(start, end), start, "$UTTERANCE-$gen-${chunkSeq++}"))
            start = end
        }
        playNext()
    }

    fun stop() {
        active = false
        pending = null
        chunks.clear()
        currentId = null
        engine?.stop()
    }

    fun shutdown() {
        active = false
        pending = null
        chunks.clear()
        currentId = null
        main.removeCallbacksAndMessages(null)
        engine?.stop()
        engine?.shutdown()
        engine = null
        ready = false
    }

    private fun playNext() {
        val chunk = chunks.pollFirst() ?: run {
            active = false
            currentId = null
            return
        }
        val tts = engine ?: run {
            active = false
            currentId = null
            return
        }
        base = chunk.base
        currentId = chunk.id
        val result = tts.speak(chunk.text, TextToSpeech.QUEUE_FLUSH, null, chunk.id)
        if (result == TextToSpeech.ERROR) {
            active = false
            currentId = null
            chunks.clear()
            onError()
        }
    }

    private fun configure() {
        val locale = runCatching { Locale.forLanguageTag(languageTag) }.getOrDefault(Locale.getDefault())
        val result = engine?.setLanguage(locale)
        if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
            engine?.setLanguage(Locale.getDefault())
        }
    }

    private companion object {
        const val UTTERANCE = "estante-page"
        const val MAX_CHUNK = 3500
    }
}

@Composable
fun rememberTtsController(
    language: String,
    onRange: (IntRange) -> Unit,
    onDone: () -> Unit,
    onError: () -> Unit,
): TtsController {
    val context = LocalContext.current.applicationContext
    val range by rememberUpdatedState(onRange)
    val done by rememberUpdatedState(onDone)
    val error by rememberUpdatedState(onError)
    val controller = remember(context) { TtsController(context) }
    DisposableEffect(controller) {
        controller.onRange = { range(it) }
        controller.onDone = { done() }
        controller.onError = { error() }
        controller.start()
        onDispose { controller.shutdown() }
    }
    LaunchedEffect(language) { controller.setLanguage(language) }
    return controller
}
