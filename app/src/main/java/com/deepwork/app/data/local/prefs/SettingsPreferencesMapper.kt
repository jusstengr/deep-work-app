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
        deepWorkPresetMinutes =
            listOf(
                this[SettingsPreferenceKeys.deepWorkPresetOneMinutes]
                    ?: this[SettingsPreferenceKeys.legacyDefaultDurationMinutes]
                    ?: Settings.DEFAULT_DEEP_WORK_PRESET_MINUTES[0],
                this[SettingsPreferenceKeys.deepWorkPresetTwoMinutes]
                    ?: Settings.DEFAULT_DEEP_WORK_PRESET_MINUTES[1],
                this[SettingsPreferenceKeys.deepWorkPresetThreeMinutes]
                    ?: Settings.DEFAULT_DEEP_WORK_PRESET_MINUTES[2],
            ),
        defaultGoalBehavior = this[SettingsPreferenceKeys.defaultGoalBehavior].toDefaultGoalBehavior(),
        appBlockingDefault = this[SettingsPreferenceKeys.appBlockingDefault] ?: false,
        notificationProtectionDefault =
            this[SettingsPreferenceKeys.notificationProtectionDefault] ?: false,
        quickBlockPresetMinutes =
            listOf(
                this[SettingsPreferenceKeys.quickBlockPresetOneMinutes]
                    ?: this[SettingsPreferenceKeys.legacyQuickBlockDefaultDurationMinutes]
                    ?: Settings.DEFAULT_QUICK_BLOCK_PRESET_MINUTES[0],
                this[SettingsPreferenceKeys.quickBlockPresetTwoMinutes]
                    ?: Settings.DEFAULT_QUICK_BLOCK_PRESET_MINUTES[1],
                this[SettingsPreferenceKeys.quickBlockPresetThreeMinutes]
                    ?: Settings.DEFAULT_QUICK_BLOCK_PRESET_MINUTES[2],
            ),
        accessibilityConsentAt = this[SettingsPreferenceKeys.accessibilityConsentAt],
        accessibilityDisclosureVersion =
            this[SettingsPreferenceKeys.accessibilityDisclosureVersion] ?: 0,
        oemGuidanceAcknowledged = this[SettingsPreferenceKeys.oemGuidanceAcknowledged] ?: false,
        onboardingCompleted = this[SettingsPreferenceKeys.onboardingCompleted] ?: false,
    )

fun MutablePreferences.write(settings: Settings) {
    writeNullable(SettingsPreferenceKeys.userName, settings.userName)
    this[SettingsPreferenceKeys.themeMode] = settings.themeMode.name
    this[SettingsPreferenceKeys.deepWorkPresetOneMinutes] = settings.deepWorkPresetMinutes[0]
    this[SettingsPreferenceKeys.deepWorkPresetTwoMinutes] = settings.deepWorkPresetMinutes[1]
    this[SettingsPreferenceKeys.deepWorkPresetThreeMinutes] = settings.deepWorkPresetMinutes[2]
    remove(SettingsPreferenceKeys.legacyDefaultDurationMinutes)
    this[SettingsPreferenceKeys.defaultGoalBehavior] = settings.defaultGoalBehavior.name
    this[SettingsPreferenceKeys.appBlockingDefault] = settings.appBlockingDefault
    this[SettingsPreferenceKeys.notificationProtectionDefault] = settings.notificationProtectionDefault
    this[SettingsPreferenceKeys.quickBlockPresetOneMinutes] = settings.quickBlockPresetMinutes[0]
    this[SettingsPreferenceKeys.quickBlockPresetTwoMinutes] = settings.quickBlockPresetMinutes[1]
    this[SettingsPreferenceKeys.quickBlockPresetThreeMinutes] = settings.quickBlockPresetMinutes[2]
    remove(SettingsPreferenceKeys.legacyQuickBlockDefaultDurationMinutes)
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
