package com.deepwork.app.domain.usecase

data class StartSessionCommand(
    val goal: String,
    val plannedDurationMs: Long,
    val blockedApps: Set<String>,
    val notificationProtectionEnabled: Boolean,
    val bootId: Int?,
    val allowUnavailableProtection: Boolean = false,
)
