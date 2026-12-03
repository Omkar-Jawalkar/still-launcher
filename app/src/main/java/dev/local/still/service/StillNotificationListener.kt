package dev.local.still.service

import android.app.Notification
import android.content.ComponentName
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import dev.local.still.data.HeldNotification
import dev.local.still.data.HeldStore
import dev.local.still.data.Prefs
import dev.local.still.data.Settings
import dev.local.still.domain.NotificationPolicy
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/** Dismisses notifications from apps not on the allowlist and keeps a copy for the "held" screen. */
class StillNotificationListener : NotificationListenerService() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    @Volatile private var settings = Settings()
    private lateinit var held: HeldStore

    override fun onCreate() {
        super.onCreate()
        held = HeldStore(this)
        scope.launch { Prefs(this@StillNotificationListener).settings.collect { settings = it } }
    }

    override fun onDestroy() { scope.cancel(); super.onDestroy() }

    /** Aggressive OEM battery managers can unbind us; ask the system to bind again. */
    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        requestRebind(ComponentName(this, StillNotificationListener::class.java))
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        val n = sbn.notification
        val s = settings
        if (!NotificationPolicy.shouldHold(sbn.packageName, sbn.isOngoing, n.category, s.allowlist, packageName, s.filterEnabled)) return
        cancelNotification(sbn.key)
        if (n.flags and Notification.FLAG_GROUP_SUMMARY != 0) return
        val title = n.extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
        val text = n.extras.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty()
        if (title.isBlank() && text.isBlank()) return
        scope.launch { held.add(HeldNotification(sbn.key, sbn.packageName, title, text, sbn.postTime)) }
    }
}
