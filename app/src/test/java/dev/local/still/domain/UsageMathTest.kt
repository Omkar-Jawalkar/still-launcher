package dev.local.still.domain

import dev.local.still.domain.UsageMath.Event
import dev.local.still.domain.UsageMath.Kind.FG
import dev.local.still.domain.UsageMath.Kind.BG
import org.junit.Assert.assertEquals
import org.junit.Test

class UsageMathTest {
    @Test fun sumsForegroundIntervals() =
        assertEquals(30L, UsageMath.foregroundMs(listOf(Event(100, FG), Event(110, BG), Event(200, FG), Event(220, BG)), start = 0, now = 1000))

    @Test fun stillOpen_countsUntilNow() =
        assertEquals(50L, UsageMath.foregroundMs(listOf(Event(950, FG)), start = 0, now = 1000))

    @Test fun openedBeforeStart_countsFromStart() =
        assertEquals(40L, UsageMath.foregroundMs(listOf(Event(40, BG)), start = 0, now = 1000))

    @Test fun activitySwitchInsideApp_notDoubleCounted() =
        // FG(A) FG(B) BG(A) BG(B): app visible 100..300
        assertEquals(200L, UsageMath.foregroundMs(listOf(Event(100, FG), Event(150, FG), Event(160, BG), Event(300, BG)), start = 0, now = 1000))

    @Test fun noEvents_zero() = assertEquals(0L, UsageMath.foregroundMs(emptyList(), 0, 1000))
}
