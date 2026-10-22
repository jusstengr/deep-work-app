package com.deepwork.app.feature.block

import com.deepwork.app.domain.model.HealthSnapshot
import com.deepwork.app.domain.model.InstalledApp
import com.deepwork.app.domain.model.QuickBlock

data class QuickBlockUiState(
    val savedApps: List<InstalledApp> = emptyList(),
    val savedPackageNames: Set<String> = emptySet(),
    val selectedPackageNames: Set<String> = emptySet(),
    val durationSelection: QuickBlockDurationSelection = QuickBlockDurationSelection.SIXTY,
    val customDurationMinutes: String = "",
    val appBlockingHealth: HealthSnapshot? = null,
    val activeQuickBlocks: List<QuickBlock> = emptyList(),
    val activeQuickBlockRemainingTime: String? = null,
    val activeQuickBlockAppCount: Int = 0,
    val startError: String? = null,
    val isStarting: Boolean = false,
    val hasLoadedSavedApps: Boolean = false,
) {
    val durationMinutes: Int?
        get() =
            when (durationSelection) {
                QuickBlockDurationSelection.CUSTOM -> customDurationMinutes.toIntOrNull()
                else -> durationSelection.minutes
            }
}
