package com.deepwork.app.data.local.prefs

import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import com.deepwork.app.domain.model.DefaultGoalBehavior
import com.deepwork.app.domain.model.Settings
import com.deepwork.app.domain.model.ThemeMode

fun Preferences.toSettings(): Settings =
    Settings(
        userName = this[SettingsPreferenceKeys.userName],
        themeMode = this[SettingsPreferenceKeys.themeMode].toThemeMode(),
        defaultDurationMinutes = this[SettingsPreferenceKeys.defaultDurationMinutes] ?: 50,
        defaultGoalBehavior = this[SettingsPreferenceKeys.defaultGoalBehavior].toDefaultGoalBehavior(),
        dailyTargetMinutes = this[SettingsPreferenceKeys.dailyTargetMinutes],
        notificationProtectionDefault =
            this[SettingsPreferenceKeys.notificationProtectionDefault] ?: false,
        quickBlockDefaultDurationMinutes =
            this[SettingsPreferenceKeys.quickBlockDefaultDurationMinutes] ?: 60,
        accessibilityConsentAt = this[SettingsPreferenceKeys.accessibilityConsentAt],
        accessibilityDisclosureVersion =
            this[SettingsPreferenceKeys.accessibilityDisclosureVersion] ?: 0,
        oemGuidanceAcknowledged = this[SettingsPreferenceKeys.oemGuidanceAcknowledged] ?: false,
        onboardingCompleted = this[SettingsPreferenceKeys.onboardingCompleted] ?: false,
    )

fun MutablePreferences.write(settings: Settings) {
    writeNullable(SettingsPreferenceKeys.userName, settings.userName)
    this[SettingsPreferenceKeys.themeMode] = settings.themeMode.name
    this[SettingsPreferenceKeys.defaultDurationMinutes] = settings.defaultDurationMinutes
    this[SettingsPreferenceKeys.defaultGoalBehavior] = settings.defaultGoalBehavior.name
    writeNullable(SettingsPreferenceKeys.dailyTargetMinutes, settings.dailyTargetMinutes)
    this[SettingsPreferenceKeys.notificationProtectionDefault] = settings.notificationProtectionDefault
    this[SettingsPreferenceKeys.quickBlockDefaultDurationMinutes] =
        settings.quickBlockDefaultDurationMinutes
    writeNullable(SettingsPreferenceKeys.accessibilityConsentAt, settings.accessibilityConsentAt)
    this[SettingsPreferenceKeys.accessibilityDisclosureVersion] = settings.accessibilityDisclosureVersion
    this[SettingsPreferenceKeys.oemGuidanceAcknowledged] = settings.oemGuidanceAcknowledged
    this[SettingsPreferenceKeys.onboardingCompleted] = settings.onboardingCompleted
}

private fun String?.toThemeMode(): ThemeMode =
    runCatching { ThemeMode.valueOf(this.orEmpty()) }.getOrDefault(ThemeMode.DARK)

private fun String?.toDefaultGoalBehavior(): DefaultGoalBehavior =
    runCatching { DefaultGoalBehavior.valueOf(this.orEmpty()) }
        .getOrDefault(DefaultGoalBehavior.ASK_EACH_TIME)

private fun <T> MutablePreferences.writeNullable(
    key: Preferences.Key<T>,
    value: T?,
) {
    if (value == null) {
        remove(key)
    } else {
        this[key] = value
    }
}
