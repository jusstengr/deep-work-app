package com.deepwork.app.feature.profile

import com.deepwork.app.domain.model.Settings

data class ProfileUiState(
    val settings: Settings = Settings(),
    val accessibilityAccessGranted: Boolean = false,
    val dndAccessGranted: Boolean = false,
    val isDeletingData: Boolean = false,
)
