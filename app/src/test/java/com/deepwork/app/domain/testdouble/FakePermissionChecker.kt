package com.deepwork.app.domain.testdouble

import com.deepwork.app.domain.repository.PermissionChecker

class FakePermissionChecker(
    var accessibilityEnabled: Boolean = true,
    var accessibilityConnected: Boolean = true,
    var dndAccess: Boolean = true,
    var postNotifications: Boolean = true,
    var advancedProtection: Boolean = false,
    var ignoringBatteryOptimizations: Boolean = false,
) : PermissionChecker {
    override fun accessibilityEnabledInSettings(): Boolean = accessibilityEnabled

    override fun accessibilityConnected(): Boolean = accessibilityConnected

    override fun dndAccessGranted(): Boolean = dndAccess

    override fun postNotificationsGranted(): Boolean = postNotifications

    override fun advancedProtectionEnabled(): Boolean = advancedProtection

    override fun ignoringBatteryOptimizations(): Boolean = ignoringBatteryOptimizations
}
