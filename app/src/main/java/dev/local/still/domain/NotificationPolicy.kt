package dev.local.still.domain

object NotificationPolicy {
    private val neverHoldPackages = setOf("android", "com.android.systemui")
    private val neverHoldCategories = setOf("call", "alarm")

    fun shouldHold(
        packageName: String,
        isOngoing: Boolean,
        category: String?,
        allowlist: Set<String>,
        ownPackage: String,
        enabled: Boolean,
    ): Boolean {
        if (!enabled || isOngoing) return false
        if (category in neverHoldCategories) return false
        if (packageName == ownPackage || packageName in neverHoldPackages) return false
        return packageName !in allowlist
    }
}
