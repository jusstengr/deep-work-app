package com.deepwork.app.domain.model

data class AccessibilityProtectionState(
    val consentAccepted: Boolean,
    val accessibilityEnabledInSettings: Boolean,
    val accessibilityConnected: Boolean,
    val postNotificationsGranted: Boolean,
    val advancedProtectionEnabled: Boolean,
)
