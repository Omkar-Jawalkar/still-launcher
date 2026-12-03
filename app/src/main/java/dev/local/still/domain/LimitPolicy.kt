package dev.local.still.domain

sealed interface LimitDecision {
    data object Allow : LimitDecision
    /** Show a short pause screen. usedMinutes is null when usage access isn't granted. */
    data class Pause(val usedMinutes: Int?, val limitMinutes: Int) : LimitDecision
    data class Blocked(val usedMinutes: Int, val limitMinutes: Int) : LimitDecision
}

object LimitPolicy {
    fun decide(limitMinutes: Int?, usedMs: Long?, graceUntil: Long, now: Long): LimitDecision {
        if (limitMinutes == null || limitMinutes <= 0) return LimitDecision.Allow
        if (now < graceUntil) return LimitDecision.Allow
        if (usedMs == null) return LimitDecision.Pause(null, limitMinutes)
        val used = (usedMs / 60_000L).toInt()
        return if (used >= limitMinutes) LimitDecision.Blocked(used, limitMinutes)
        else LimitDecision.Pause(used, limitMinutes)
    }
}
