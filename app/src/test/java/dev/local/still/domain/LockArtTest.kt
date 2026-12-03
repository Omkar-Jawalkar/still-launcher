package dev.local.still.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LockArtTest {
    private val w = 1080; private val h = 2400

    @Test fun sun_isInsideScreen_andBelowClockArea() {
        val s = LockArt.sun(w, h)
        assertTrue(s.cx - s.r >= 0 && s.cx + s.r <= w)
        assertTrue(s.cy + s.r <= h)
        assertTrue("top 60% stays clear for the lock clock", s.cy - s.r >= h * 0.60f)
    }

    @Test fun gridRows_increasingWithGrowingGaps_withinBounds() {
        val horizon = h * 0.6f
        val rows = LockArt.gridRows(horizon, h.toFloat(), count = 10)
        assertEquals(10, rows.size)
        assertTrue(rows.first() >= horizon && rows.last() <= h)
        val gaps = rows.zipWithNext { a, b -> b - a }
        assertTrue(gaps.all { it > 0 })
        assertTrue("perspective: gaps grow toward the viewer", gaps.zipWithNext().all { (a, b) -> b >= a })
    }

    @Test fun rainColumns_coverWidth() {
        val cols = LockArt.rainColumns(w, cell = 40)
        assertEquals(27, cols.size)
        assertTrue(cols.all { it in 0 until w })
    }

    @Test fun rainDrops_neverEnterClockArea() {
        val drops = LockArt.rainDrops(columns = 27, rows = 60, seed = 42)
        assertTrue(drops.isNotEmpty())
        assertTrue(drops.all { it.row >= LockArt.CLEAR_TOP_ROWS_FRACTION * 60 && it.row < 60 })
        assertTrue(drops.all { it.alpha in 0f..1f })
    }
}
