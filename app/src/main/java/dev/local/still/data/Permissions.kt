package dev.local.still.data

import android.app.AppOpsManager
import android.app.role.RoleManager
import android.content.Context
import android.os.Process
import androidx.core.app.NotificationManagerCompat

object Permissions {
    fun hasUsageAccess(ctx: Context): Boolean {
        val ops = ctx.getSystemService(AppOpsManager::class.java)
        return ops.unsafeCheckOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), ctx.packageName) ==
            AppOpsManager.MODE_ALLOWED
    }

    fun hasNotificationAccess(ctx: Context) =
        ctx.packageName in NotificationManagerCompat.getEnabledListenerPackages(ctx)

    fun isDefaultLauncher(ctx: Context) =
        ctx.getSystemService(RoleManager::class.java).isRoleHeld(RoleManager.ROLE_HOME)
}
