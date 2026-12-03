package dev.local.still.domain

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NotificationPolicyTest {
    private fun hold(
        pkg: String = "com.insta",
        ongoing: Boolean = false,
        category: String? = null,
        allow: Set<String> = setOf("com.whatsapp"),
        enabled: Boolean = true,
    ) = NotificationPolicy.shouldHold(pkg, ongoing, category, allow, "dev.local.still", enabled)

    @Test fun nonAllowedApp_isHeld() = assertTrue(hold())
    @Test fun allowedApp_passes() = assertFalse(hold(pkg = "com.whatsapp"))
    @Test fun filterDisabled_passesAll() = assertFalse(hold(enabled = false))
    @Test fun ongoing_neverHeld() = assertFalse(hold(ongoing = true))
    @Test fun calls_and_alarms_neverHeld() {
        assertFalse(hold(category = "call"))
        assertFalse(hold(category = "alarm"))
    }
    @Test fun ownAndSystem_neverHeld() {
        assertFalse(hold(pkg = "dev.local.still"))
        assertFalse(hold(pkg = "android"))
        assertFalse(hold(pkg = "com.android.systemui"))
    }
}
