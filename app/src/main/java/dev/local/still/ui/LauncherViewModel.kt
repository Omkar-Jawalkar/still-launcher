package dev.local.still.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import dev.local.still.data.AppRepository
import dev.local.still.data.HeldNotification
import dev.local.still.data.HeldStore
import dev.local.still.data.Prefs
import dev.local.still.data.Settings
import dev.local.still.data.UsageTracker
import dev.local.still.domain.AppEntry
import dev.local.still.domain.LimitDecision
import dev.local.still.domain.LimitPolicy
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed interface Screen {
    data object Home : Screen
    data object Apps : Screen
    data object Settings : Screen
    data object Held : Screen
    data class Gate(val pkg: String, val label: String, val decision: LimitDecision) : Screen
}

class LauncherViewModel(app: Application) : AndroidViewModel(app) {
    val prefs = Prefs(app)
    private val heldStore = HeldStore(app)
    private val repo = AppRepository(app)
    private val usage = UsageTracker(app)

    val apps: StateFlow<List<AppEntry>> =
        repo.apps().flowOn(Dispatchers.IO).stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val settings: StateFlow<Settings> = prefs.settings.stateIn(viewModelScope, SharingStarted.Eagerly, Settings())
    val held: StateFlow<List<HeldNotification>> =
        heldStore.items.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    // Label lookup derived from the *current* app list, so it can never lag behind it.
    private var labelCache: Pair<List<AppEntry>, Map<String, String>>? = null

    var screen by mutableStateOf<Screen>(Screen.Home)

    fun label(pkg: String): String {
        val list = apps.value
        val cache = labelCache?.takeIf { it.first === list }
            ?: (list to list.associate { it.packageName to it.label }).also { labelCache = it }
        return cache.second[pkg] ?: pkg
    }

    /** Entry point for every app open: applies the daily limit before launching. */
    fun requestOpen(pkg: String) {
        val s = settings.value
        // Fast path: no limit means no usage query, launch immediately on this frame.
        if ((s.limits[pkg] ?: 0) <= 0) return launchNow(pkg)
        viewModelScope.launch { gate(pkg, s) }
    }

    private suspend fun gate(pkg: String, s: Settings) {
        val used = withContext(Dispatchers.IO) { usage.usedTodayMs(pkg) }
        when (val d = LimitPolicy.decide(s.limits[pkg], used, s.grace[pkg] ?: 0, System.currentTimeMillis())) {
            LimitDecision.Allow -> launchNow(pkg)
            else -> screen = Screen.Gate(pkg, label(pkg), d)
        }
    }

    fun launchNow(pkg: String) {
        repo.launch(pkg)
        screen = Screen.Home
    }

    fun openOneMoreMinute(pkg: String) = viewModelScope.launch {
        prefs.grantGrace(pkg, System.currentTimeMillis() + 60_000)
        launchNow(pkg)
    }

    fun openAppInfo(pkg: String) = repo.openAppInfo(pkg)
    fun clearHeld() = viewModelScope.launch { heldStore.clear() }
    fun edit(block: suspend Prefs.() -> Unit) = viewModelScope.launch { prefs.block() }
}
