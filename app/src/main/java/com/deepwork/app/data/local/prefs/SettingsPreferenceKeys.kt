package com.deepwork.app.data.local.prefs

import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey

object SettingsPreferenceKeys {
    val userName = stringPreferencesKey("user_name")
    val themeMode = stringPreferencesKey("theme_mode")
    val defaultDurationMinutes = intPreferencesKey("default_duration_min")
    val defaultGoalBehavior = stringPreferencesKey("default_goal_behavior")
    val dailyTargetMinutes = intPreferencesKey("daily_target_min")
    val notificationProtectionDefault = booleanPreferencesKey("notification_protection_default")
    val quickBlockDefaultDurationMinutes = intPreferencesKey("quick_block_default_duration_min")
    val accessibilityConsentAt = longPreferencesKey("accessibility_consent_at")
    val accessibilityDisclosureVersion = intPreferencesKey("accessibility_disclosure_version")
    val oemGuidanceAcknowledged = booleanPreferencesKey("oem_guidance_acknowledged")
    val onboardingCompleted = booleanPreferencesKey("onboarding_completed")
}
