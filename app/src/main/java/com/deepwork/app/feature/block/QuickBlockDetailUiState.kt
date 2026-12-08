package com.deepwork.app.feature.block

data class QuickBlockDetailUiState(
    val isLoading: Boolean = true,
    val isAvailable: Boolean = false,
    val isActive: Boolean = false,
    val remainingTime: String = "",
    val endsAtLabel: String = "",
    val apps: List<QuickBlockDetailAppUiModel> = emptyList(),
)
