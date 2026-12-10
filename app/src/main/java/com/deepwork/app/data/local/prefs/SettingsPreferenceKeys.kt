package com.deepwork.app.data.local.prefs

import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey

object SettingsPreferenceKeys {
    val userName = stringPreferencesKey("user_name")
    val themeMode = stringPreferencesKey("theme_mode")
    val legacyDefaultDurationMinutes = intPreferencesKey("default_duration_min")
    val deepWorkPresetOneMinutes = intPreferencesKey("deep_work_preset_one_min")
    val deepWorkPresetTwoMinutes = intPreferencesKey("deep_work_preset_two_min")
    val deepWorkPresetThreeMinutes = intPreferencesKey("deep_work_preset_three_min")
    val defaultGoalBehavior = stringPreferencesKey("default_goal_behavior")
    val appBlockingDefault = booleanPreferencesKey("app_blocking_default")
    val notificationProtectionDefault = booleanPreferencesKey("notification_protection_default")
    val legacyQuickBlockDefaultDurationMinutes = intPreferencesKey("quick_block_default_duration_min")
    val quickBlockPresetOneMinutes = intPreferencesKey("quick_block_preset_one_min")
    val quickBlockPresetTwoMinutes = intPreferencesKey("quick_block_preset_two_min")
    val quickBlockPresetThreeMinutes = intPreferencesKey("quick_block_preset_three_min")
    val accessibilityConsentAt = longPreferencesKey("accessibility_consent_at")
    val accessibilityDisclosureVersion = intPreferencesKey("accessibility_disclosure_version")
    val oemGuidanceAcknowledged = booleanPreferencesKey("oem_guidance_acknowledged")
    val onboardingCompleted = booleanPreferencesKey("onboarding_completed")
}
