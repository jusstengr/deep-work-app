package com.deepwork.app.feature.profile

import com.deepwork.app.domain.model.HealthSnapshot
import com.deepwork.app.domain.model.Settings

data class ProfileUiState(
    val settings: Settings = Settings(),
    val appBlockingHealth: HealthSnapshot? = null,
    val dndAccessGranted: Boolean = false,
    val isDeletingData: Boolean = false,
)
