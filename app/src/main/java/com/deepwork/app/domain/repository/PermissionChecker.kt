package com.deepwork.app.domain.repository

interface PermissionChecker {
    fun accessibilityEnabledInSettings(): Boolean

    fun accessibilityConnected(): Boolean

    fun dndAccessGranted(): Boolean

    fun postNotificationsGranted(): Boolean

    fun advancedProtectionEnabled(): Boolean

    fun ignoringBatteryOptimizations(): Boolean
}
