package app.estante.reader.ui.components

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PageCurlTest {
    @Test
    fun idleFoldSitsOnTheCorner() {
        val fold = curlFold(width = 1000f, height = 2000f, progress = 0f)
        assertFalse(fold.active)
        assertEquals(1000f, fold.targetX, .001f)
        assertEquals(2000f, fold.targetY, .001f)
    }

    @Test
    fun creaseAlwaysMeetsRightEdgeAndBottom() {
        for (i in 1..20) {
            val p = i / 20f
            listOf(400f to 800f, 1000f to 800f, 800f to 1280f).forEach { (w, h) ->
                val fold = curlFold(width = w, height = h, progress = p)
                assertEquals(w, fold.edgeAX, .001f)
                assertEquals(h, fold.edgeBY, .001f)
                assertTrue(fold.edgeAY in 0f..h)
                assertTrue(fold.edgeBX in 0f..w)
            }
        }
    }

    @Test
    fun creaseFollowsThePerpendicularBisectorOnLandscape() {
        val w = 1000f
        val h = 800f
        val p = 1f
        val fold = curlFold(w, h, p)
        val reach = curlReach(w, h)
        val tx = w - p * w * reach
        val ty = h - p * h * .14f
        val nx = w - tx
        val ny = h - ty
        val mx = (w + tx) / 2f
        val my = (h + ty) / 2f
        assertEquals(my - nx * nx / (2f * ny), fold.edgeAY, .01f)
        assertEquals(mx - ny * ny / (2f * nx), fold.edgeBX, .01f)
        assertTrue(fold.edgeAY > 0f)
        assertTrue(fold.edgeBX < w)
    }

    @Test
    fun targetFoldLimitsTheCornerAndKeepsTheCreaseValid() {
        val fold = curlFoldAt(width = 400f, height = 800f, targetX = 100f, targetY = 700f)
        assertTrue(fold.targetX in 0f..400f)
        assertTrue(fold.targetY in 0f..800f)
        assertTrue(fold.edgeAY in 0f..800f)
        assertTrue(fold.edgeBX in 0f..400f)
        assertTrue(fold.creaseControlX.isFinite())
        assertTrue(fold.creaseControlY.isFinite())
        assertFalse(curlFoldAt(400f, 800f, 400f, 800f).active)
    }

    @Test
    fun draggedCornerStaysInsideThePage() {
        val fold = curlFold(width = 400f, height = 800f, progress = .8f)
        assertTrue(fold.targetX in 0f..400f)
        assertTrue(fold.targetY in 0f..800f)
        assertTrue(fold.active)
        assertTrue(fold.angleDeg.isFinite())
        assertTrue(fold.creaseMidX in 0f..400f)
        assertTrue(fold.creaseMidY in 0f..800f)
    }
}
