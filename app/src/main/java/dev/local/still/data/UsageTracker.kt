package dev.local.still.data

import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import dev.local.still.domain.UsageMath
import java.util.Calendar

class UsageTracker(private val context: Context) {
    private val usm = context.getSystemService(UsageStatsManager::class.java)

    /** Foreground time for [pkg] since local midnight, or null without usage access. */
    fun usedTodayMs(pkg: String, now: Long = System.currentTimeMillis()): Long? {
        if (!Permissions.hasUsageAccess(context)) return null
        val start = Calendar.getInstance().apply {
            timeInMillis = now
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val events = usm.queryEvents(start, now)
        val e = UsageEvents.Event()
        val out = mutableListOf<UsageMath.Event>()
        while (events.hasNextEvent()) {
            events.getNextEvent(e)
            if (e.packageName != pkg) continue
            when (e.eventType) {
                UsageEvents.Event.ACTIVITY_RESUMED -> out += UsageMath.Event(e.timeStamp, UsageMath.Kind.FG)
                UsageEvents.Event.ACTIVITY_PAUSED -> out += UsageMath.Event(e.timeStamp, UsageMath.Kind.BG)
            }
        }
        return UsageMath.foregroundMs(out, start, now)
    }
}
