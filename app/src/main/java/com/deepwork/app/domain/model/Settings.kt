package com.deepwork.app.domain.model

data class Settings(
    val userName: String? = null,
    val themeMode: ThemeMode = ThemeMode.DARK,
    val deepWorkPresetMinutes: List<Int> = DEFAULT_DEEP_WORK_PRESET_MINUTES,
    val defaultGoalBehavior: DefaultGoalBehavior = DefaultGoalBehavior.ASK_EACH_TIME,
    val appBlockingDefault: Boolean = false,
    val notificationProtectionDefault: Boolean = false,
    val quickBlockPresetMinutes: List<Int> = DEFAULT_QUICK_BLOCK_PRESET_MINUTES,
    val accessibilityConsentAt: Long? = null,
    val accessibilityDisclosureVersion: Int = 0,
    val oemGuidanceAcknowledged: Boolean = false,
    val onboardingCompleted: Boolean = false,
) {
    companion object {
        val DEFAULT_DEEP_WORK_PRESET_MINUTES = listOf(25, 50, 90)
        val DEFAULT_QUICK_BLOCK_PRESET_MINUTES = listOf(30, 60, 120)
    }
}
