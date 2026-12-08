package app.estante.reader.i18n

import android.content.Context
import androidx.compose.runtime.staticCompositionLocalOf
import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json

@Serializable
data class LangInfo(val id: String, val name: String, val bcp: String = id, val gut: String = id)

@Serializable
data class I18nData(
    val langs: List<LangInfo> = emptyList(),
    val dict: Map<String, Map<String, String>> = emptyMap(),
)

class Strings(private val data: I18nData, val lang: String) {
    fun t(key: String, vararg args: Any?): String {
        if (lang == "pt-BR") return format(key, args)
        val value = data.dict[lang]?.get(key) ?: data.dict["en"]?.get(key) ?: key
        return format(value, args)
    }

    private fun format(value: String, args: Array<out Any?>): String {
        if (args.isEmpty()) return value
        var out = value
        args.forEachIndexed { i, a -> out = out.replace("{$i}", a?.toString() ?: "") }
        return out
    }

    companion object {
        val json = Json { ignoreUnknownKeys = true }
        fun load(context: Context, lang: String): Strings {
            val text = context.assets.open("data/i18n.json").bufferedReader().use { it.readText() }
            return Strings(json.decodeFromString<I18nData>(text), lang)
        }
        fun langList(context: Context): List<LangInfo> {
            val text = context.assets.open("data/i18n.json").bufferedReader().use { it.readText() }
            return json.decodeFromString<I18nData>(text).langs
        }
    }
}

val LocalStrings = staticCompositionLocalOf { Strings(I18nData(), "pt-BR") }
