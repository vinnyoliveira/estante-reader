package app.estante.reader.data

import app.estante.reader.model.AppData
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

fun AppData.pagesThisYear(today: LocalDate = LocalDate.now(ZoneOffset.UTC)): Int =
    habit.pagesByDay.entries.sumOf { (key, count) ->
        val epochDay = key.toLongOrNull() ?: return@sumOf 0
        if (LocalDate.ofEpochDay(epochDay).year == today.year) count else 0
    }

fun AppData.booksDoneIn(period: String, today: LocalDate = LocalDate.now(ZoneOffset.UTC)): Int =
    books.count { book ->
        if (book.finishedAt <= 0L) return@count false
        val finished = Instant.ofEpochMilli(book.finishedAt).atZone(ZoneOffset.UTC).toLocalDate()
        if (period == "monthly") {
            finished.year == today.year && finished.month == today.month
        } else {
            finished.year == today.year
        }
    }
