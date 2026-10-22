package com.deepwork.app.feature.block

import com.deepwork.app.domain.model.InstalledApp

data class BlocklistUiState(
    val installedApps: List<InstalledApp> = emptyList(),
    val savedPackageNames: Set<String> = emptySet(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
)
