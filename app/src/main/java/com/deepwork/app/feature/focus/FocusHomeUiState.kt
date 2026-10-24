package com.deepwork.app.feature.focus

data class FocusHomeUiState(
    val hasLiveSession: Boolean = false,
    val pendingReflectionSessionId: String? = null,
)
