package dev.local.still.domain

/** Folds one app's activity resume/pause events into foreground time. */
object UsageMath {
    enum class Kind { FG, BG }
    data class Event(val time: Long, val kind: Kind)

    fun foregroundMs(events: List<Event>, start: Long, now: Long): Long {
        var total = 0L
        var depth = 0
        var since = 0L
        var seenAny = false
        for (e in events.sortedBy { it.time }) {
            when (e.kind) {
                Kind.FG -> { if (depth == 0) since = e.time; depth++ }
                Kind.BG -> when {
                    depth > 1 -> depth--
                    depth == 1 -> { total += e.time - since; depth = 0 }
                    !seenAny -> total += e.time - start // was open before the window began
                }
            }
            seenAny = true
        }
        if (depth > 0) total += now - since
        return total
    }
}
