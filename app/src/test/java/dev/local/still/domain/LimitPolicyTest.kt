package dev.local.still.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class LimitPolicyTest {
    private val min = 60_000L

    @Test fun noLimit_allows() =
        assertEquals(LimitDecision.Allow, LimitPolicy.decide(null, 999 * min, 0, 1000))

    @Test fun zeroLimit_treatedAsNoLimit() =
        assertEquals(LimitDecision.Allow, LimitPolicy.decide(0, 5 * min, 0, 1000))

    @Test fun underLimit_pausesWithUsage() =
        assertEquals(LimitDecision.Pause(usedMinutes = 10, limitMinutes = 30),
            LimitPolicy.decide(30, 10 * min + 59_000, 0, 1000))

    @Test fun atOrOverLimit_blocks() {
        assertEquals(LimitDecision.Blocked(30, 30), LimitPolicy.decide(30, 30 * min, 0, 1000))
        assertEquals(LimitDecision.Blocked(45, 30), LimitPolicy.decide(30, 45 * min, 0, 1000))
    }

    @Test fun graceWindow_allowsEvenWhenOver() =
        assertEquals(LimitDecision.Allow, LimitPolicy.decide(30, 45 * min, graceUntil = 2000, now = 1000))

    @Test fun expiredGrace_blocksAgain() =
        assertEquals(LimitDecision.Blocked(45, 30), LimitPolicy.decide(30, 45 * min, graceUntil = 1000, now = 1000))

    @Test fun unknownUsage_pausesWithNullUsage() =
        assertEquals(LimitDecision.Pause(usedMinutes = null, limitMinutes = 30),
            LimitPolicy.decide(30, null, 0, 1000))
}
