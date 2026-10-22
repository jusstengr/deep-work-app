package com.deepwork.app.feature.focus

data class ActiveSessionUiState(
    val isLoading: Boolean = true,
    val hasLiveSession: Boolean = false,
    val sessionId: String? = null,
    val completedSessionId: String? = null,
    val goal: String = "",
    val remainingTime: String = "",
    val plannedDurationLabel: String = "",
    val protectionStatus: SessionProtectionStatus? = null,
)
