package app.estante.reader.model

import kotlinx.serialization.Serializable

@Serializable
enum class BlockType { Heading, Body, Quote, Image }

@Serializable
data class InlineStyle(
    val start: Int,
    val end: Int,
    val bold: Boolean = false,
    val italic: Boolean = false,
)

@Serializable
data class Block(
    val type: BlockType = BlockType.Body,
    val text: String = "",
    val styles: List<InlineStyle> = emptyList(),
    val image: String? = null,
    val imageWidth: Int = 0,
    val imageHeight: Int = 0,
)

@Serializable
data class Chapter(
    val title: String = "",
    val blocks: List<Block> = emptyList(),
) {
    val charCount: Int get() = blocks.sumOf { it.text.length }
}

@Serializable
data class Book(
    val id: String,
    val title: String,
    val author: String = "",
    val description: String = "",
    val chapters: List<Chapter> = emptyList(),
    val coverPath: String? = null,
    val c1: Long = 0xFF2A2050,
    val c2: Long = 0xFF5B3F8E,
    val source: String = "seed",
    val lang: String = "pt-BR",
    val public: Boolean = false,
    val addedAt: Long = 0L,
    val lastOpenedAt: Long = 0L,
    val pageCount: Int = 0,
    val finished: Boolean = false,
    val finishedAt: Long = 0L,
) {
    val totalChars: Int get() = chapters.sumOf { it.charCount }
    val chapterStarts: IntArray
        get() {
            val starts = IntArray(chapters.size)
            var acc = 0
            chapters.forEachIndexed { i, c -> starts[i] = acc; acc += c.charCount }
            return starts
        }
}

@Serializable
data class BookProgress(
    val chapter: Int = 0,
    val offset: Int = 0,
    val fraction: Float = 0f,
    val finished: Boolean = false,
)

@Serializable
data class Mark(
    val id: String,
    val bookId: String,
    val chapter: Int,
    val offset: Int,
    val text: String,
    val createdAt: Long,
)

@Serializable
data class Quote(
    val id: String,
    val bookId: String,
    val text: String,
    val chapter: Int = 0,
    val offset: Int = 0,
    val chapterTitle: String = "",
    val kind: String = "Highlight",
    val createdAt: Long = 0L,
    val box: Int = 0,
    val dueAt: Long = 0L,
    val reviews: Int = 0,
)

@Serializable
data class Habit(
    val dailyGoalMinutes: Int = 20,
    val secondsByDay: Map<String, Long> = emptyMap(),
    val pagesByDay: Map<String, Int> = emptyMap(),
    val celebratedDay: Int = -1,
)

@Serializable
data class Settings(
    val theme: String = "prisma",
    val fontScale: Float = 1f,
    val face: String = "literata",
    val style: String = "app",
    val spacing: String = "comfortable",
    val lang: String = "pt-BR",
    val mode: String = "page",
    val focus: Boolean = false,
    val goal: Int = 20,
    val booksGoal: Int = 12,
    val booksGoalPeriod: String = "annual",
    val brightness: Float = 1f,
)

@Serializable
data class AppData(
    val version: Int = 1,
    val books: List<Book> = emptyList(),
    val quotes: List<Quote> = emptyList(),
    val marks: List<Mark> = emptyList(),
    val habit: Habit = Habit(),
    val settings: Settings = Settings(),
    val progress: Map<String, BookProgress> = emptyMap(),
    val lastId: String? = null,
    val seeded: Boolean = false,
)

@Serializable
data class SeedBook(
    val id: String,
    val source: String = "seed",
    val lang: String = "pt-BR",
    val public: Boolean = true,
    val title: String,
    val author: String = "",
    val c1: String = "#2A2050",
    val c2: String = "#5B3F8E",
    val desc: String = "",
    val chapters: List<SeedChapter> = emptyList(),
)

@Serializable
data class SeedChapter(
    val title: String = "",
    val text: List<String> = emptyList(),
)
