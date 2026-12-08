package app.estante.reader.data

import app.estante.reader.model.AppData
import app.estante.reader.model.Book
import app.estante.reader.model.Habit
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneOffset

class StatsTest {
    private val today = LocalDate.of(2026, 12, 8)

    private fun millis(date: LocalDate): Long =
        date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

    private fun day(date: LocalDate): String = date.toEpochDay().toString()

    @Test
    fun pagesThisYearIgnoresOtherYearsAndMalformedKeys() {
        val data = AppData(
            habit = Habit(
                pagesByDay = mapOf(
                    day(LocalDate.of(2025, 12, 31)) to 10,
                    day(LocalDate.of(2026, 1, 1)) to 5,
                    day(LocalDate.of(2026, 12, 8)) to 7,
                    "not-a-day" to 99,
                ),
            ),
        )

        assertEquals(12, data.pagesThisYear(today))
    }

    @Test
    fun booksDoneInRespectsMonthlyAndAnnualWindows() {
        val data = AppData(
            books = listOf(
                Book(id = "jan", title = "Jan", finishedAt = millis(LocalDate.of(2026, 1, 15))),
                Book(id = "dec", title = "Dec", finishedAt = millis(LocalDate.of(2026, 12, 1))),
                Book(id = "last-year", title = "Old", finishedAt = millis(LocalDate.of(2025, 12, 1))),
                Book(id = "unfinished", title = "Open"),
            ),
        )

        assertEquals(2, data.booksDoneIn("annual", today))
        assertEquals(1, data.booksDoneIn("monthly", today))
    }
}
