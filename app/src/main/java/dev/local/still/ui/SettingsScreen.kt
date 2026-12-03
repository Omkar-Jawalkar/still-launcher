package dev.local.still.ui

import android.app.role.RoleManager
import android.content.Intent
import android.provider.Settings as AndroidSettings
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.local.still.data.Permissions
import dev.local.still.domain.AppEntry
import dev.local.still.domain.AppFilter
import dev.local.still.domain.ThemeId

@Composable
fun SettingsScreen(vm: LauncherViewModel, resumeTick: Int) {
    val ctx = LocalContext.current
    val s by vm.settings.collectAsState()
    val apps by vm.apps.collectAsState()
    var limitFor by remember { mutableStateOf<AppEntry?>(null) }
    var lockStatus by remember(s.theme) { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    // Re-read permission state each time the activity resumes (user may have just granted one).
    val isHome = remember(resumeTick) { Permissions.isDefaultLauncher(ctx) }
    val usage = remember(resumeTick) { Permissions.hasUsageAccess(ctx) }
    val notif = remember(resumeTick) { Permissions.hasNotificationAccess(ctx) }
    fun open(action: String) = ctx.startActivity(Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    fun mark(on: Boolean) = if (on) "✓" else "✗"
    val sorted = remember(apps) { AppFilter.filter(apps, "", emptySet()) }

    LazyColumn(Modifier.fillMaxSize().systemBarsPadding().padding(horizontal = 32.dp)) {
        item { Text("Settings", fontSize = 32.sp, fontWeight = LocalLook.current.clockWeight, modifier = Modifier.padding(top = 24.dp)) }

        item { Header("Theme") }
        items(ThemeId.entries, key = { "theme${it.id}" }) { t ->
            val on = t == s.theme
            TextItem("${if (on) "●" else "○"}  ${t.title}", color = if (on) Ink else Dim) { vm.edit { setTheme(t) } }
        }
        item {
            val look = LocalLook.current
            TextItem(lockStatus ?: "Match lock screen to theme", size = 16.sp, color = Accent) {
                lockStatus = "Setting lock screen…"
                scope.launch {
                    lockStatus = runCatching { withContext(Dispatchers.Default) { LockWallpaper.apply(ctx, look) } }
                        .fold({ "✓ Lock screen set to ${look.id.title}" }, { "Couldn't set lock screen: ${it.message}" })
                }
            }
        }

        item { Header("Permissions") }
        item {
            TextItem("${mark(isHome)}  Default home app", color = if (isHome) Dim else Ink) {
                val rm = ctx.getSystemService(RoleManager::class.java)
                runCatching { (ctx as android.app.Activity).startActivityForResult(rm.createRequestRoleIntent(RoleManager.ROLE_HOME), 1) }
                    .onFailure { open(AndroidSettings.ACTION_HOME_SETTINGS) }
            }
        }
        item { TextItem("${mark(usage)}  Usage access (for time limits)", color = if (usage) Dim else Ink) { open(AndroidSettings.ACTION_USAGE_ACCESS_SETTINGS) } }
        item { TextItem("${mark(notif)}  Notification access (for filter)", color = if (notif) Dim else Ink) { open(AndroidSettings.ACTION_NOTIFICATION_LISTENER_SETTINGS) } }

        item { Header("Home apps") }
        if (s.favorites.isEmpty()) item { Text("None yet. Long-press an app in the list → Add to home.", color = Faint) }
        items(s.favorites, key = { "fav$it" }) { pkg ->
            Row {
                TextItem(vm.label(pkg), modifier = Modifier.weight(1f))
                TextItem("↑", size = 20.sp, color = Dim, modifier = Modifier.weight(0.15f)) {
                    val l = s.favorites.toMutableList(); val i = l.indexOf(pkg)
                    if (i > 0) { l.removeAt(i); l.add(i - 1, pkg); vm.edit { setFavorites(l) } }
                }
                TextItem("×", size = 20.sp, color = Dim, modifier = Modifier.weight(0.15f)) { vm.edit { toggleFavorite(pkg) } }
            }
        }

        item { Header("Daily limits") }
        if (s.limits.isEmpty()) item { Text("None. Long-press an app → Set daily limit.", color = Faint) }
        items(s.limits.entries.toList(), key = { "lim${it.key}" }) { (pkg, m) ->
            TextItem("${vm.label(pkg)}  ·  $m min", color = Dim) { limitFor = apps.firstOrNull { it.packageName == pkg } }
        }

        item { Header("Hidden apps") }
        if (s.hidden.isEmpty()) item { Text("None.", color = Faint) }
        items(s.hidden.toList(), key = { "hid$it" }) { pkg ->
            TextItem("${vm.label(pkg)}  ·  tap to unhide", color = Dim) { vm.edit { toggleHidden(pkg) } }
        }

        item { Header("Notification filter") }
        item {
            TextItem(if (s.filterEnabled) "On — only allowed apps notify" else "Off — all apps notify") {
                vm.edit { setFilterEnabled(!s.filterEnabled) }
            }
        }
        if (s.filterEnabled && !notif) item { Text("Grant notification access above or the filter does nothing.", color = Dim) }
        item { Text("Allowed apps (tap to toggle):", color = Faint, modifier = Modifier.padding(top = 8.dp)) }
        items(sorted, key = { "allow${it.packageName}" }) { app ->
            val on = app.packageName in s.allowlist
            TextItem("${if (on) "✓" else "  "}  ${app.label}", size = 18.sp, color = if (on) Ink else Faint) {
                vm.edit { toggleAllowed(app.packageName) }
            }
        }
        item { Text(" ", modifier = Modifier.padding(bottom = 48.dp)) }
    }

    limitFor?.let { app -> LimitDialog(app.label, s.limits[app.packageName], { limitFor = null }) { m ->
        vm.edit { setLimit(app.packageName, m) }; limitFor = null
    } }
}
