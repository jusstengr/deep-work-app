package com.deepwork.app.domain.model

data class Settings(
    val userName: String? = null,
    val themeMode: ThemeMode = ThemeMode.DARK,
    val defaultDurationMinutes: Int = 25,
    val defaultGoalBehavior: DefaultGoalBehavior = DefaultGoalBehavior.ASK_EACH_TIME,
    val notificationProtectionDefault: Boolean = false,
    val quickBlockDefaultDurationMinutes: Int = 30,
    val accessibilityConsentAt: Long? = null,
    val accessibilityDisclosureVersion: Int = 0,
    val oemGuidanceAcknowledged: Boolean = false,
    val onboardingCompleted: Boolean = false,
)
