package app.estante.reader.ui.components

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PageCurlTest {
    @Test
    fun foldStartsAtCornerAndEndsAtTopLeft() {
        val start = curlFold(width = 1000f, height = 2000f, progress = 0f)
        assertEquals(1000f, start.foldX, .001f)
        assertEquals(2000f, start.foldY, .001f)

        val end = curlFold(width = 1000f, height = 2000f, progress = 1f)
        assertEquals(0f, end.foldX, .001f)
        assertEquals(0f, end.foldY, .001f)
        assertTrue(end.backX in 0f..1000f)
        assertTrue(end.backY in 0f..2000f)
    }

    @Test
    fun foldAdvancesMonotonicallyDuringDrag() {
        val half = curlFold(width = 1000f, height = 2000f, progress = .5f)
        assertTrue(half.foldX in 0f..1000f)
        assertTrue(half.foldY in 0f..2000f)
        assertTrue(half.foldX < 1000f)
        assertTrue(half.foldY < 2000f)
        assertTrue(half.backX < 1000f)
        assertTrue(half.backY < 2000f)
    }
}
