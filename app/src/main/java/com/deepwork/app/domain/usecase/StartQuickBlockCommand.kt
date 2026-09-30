package com.deepwork.app.domain.usecase

data class StartQuickBlockCommand(
    val durationMs: Long,
    val blockedApps: Set<String>,
    val bootId: Int?,
    val allowUnavailableProtection: Boolean = false,
)
