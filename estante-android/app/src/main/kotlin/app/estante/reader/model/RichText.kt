package app.estante.reader.model

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight

/**
 * Fatia do bloco como AnnotatedString, com os estilos inline recortados para o
 * trecho da pagina. Usado tanto na medicao (Paginator) quanto no desenho.
 */
fun Block.annotated(start: Int = 0, end: Int = text.length): AnnotatedString {
    val from = start.coerceIn(0, text.length)
    val to = end.coerceIn(from, text.length)
    return buildAnnotatedString {
        append(text.substring(from, to))
        styles.forEach { style ->
            val a = maxOf(style.start, from)
            val b = minOf(style.end, to)
            if (b > a) {
                addStyle(
                    SpanStyle(
                        fontWeight = if (style.bold) FontWeight.Bold else null,
                        fontStyle = if (style.italic) FontStyle.Italic else null,
                    ),
                    a - from,
                    b - from,
                )
            }
        }
    }
}
