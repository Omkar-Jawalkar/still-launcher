package dev.local.still.data

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.LauncherApps
import android.net.Uri
import android.os.Process
import android.os.UserHandle
import android.provider.Settings
import dev.local.still.domain.AppEntry
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class AppRepository(private val context: Context) {
    private val launcherApps = context.getSystemService(LauncherApps::class.java)

    fun load(): List<AppEntry> =
        launcherApps.getActivityList(null, Process.myUserHandle())
            .filter { it.applicationInfo.packageName != context.packageName }
            .map { AppEntry(it.label.toString(), it.applicationInfo.packageName) }
            .distinctBy { it.packageName }

    /** Emits the app list now and again whenever an app is installed, removed or updated. */
    fun apps(): Flow<List<AppEntry>> = callbackFlow {
        trySend(load())
        val cb = object : LauncherApps.Callback() {
            override fun onPackageRemoved(p: String?, u: UserHandle?) { trySend(load()) }
            override fun onPackageAdded(p: String?, u: UserHandle?) { trySend(load()) }
            override fun onPackageChanged(p: String?, u: UserHandle?) { trySend(load()) }
            override fun onPackagesAvailable(p: Array<out String>?, u: UserHandle?, r: Boolean) { trySend(load()) }
            override fun onPackagesUnavailable(p: Array<out String>?, u: UserHandle?, r: Boolean) { trySend(load()) }
        }
        launcherApps.registerCallback(cb)
        awaitClose { launcherApps.unregisterCallback(cb) }
    }

    fun launch(pkg: String): Boolean {
        val activity = launcherApps.getActivityList(pkg, Process.myUserHandle()).firstOrNull() ?: return false
        launcherApps.startMainActivity(ComponentName(pkg, activity.name), Process.myUserHandle(), null, null)
        return true
    }

    fun openAppInfo(pkg: String) = context.startActivity(
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$pkg"))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    )
}
