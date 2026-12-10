package com.deepwork.app.feature.block

import com.deepwork.app.domain.model.HealthSnapshot
import com.deepwork.app.domain.model.InstalledApp
import com.deepwork.app.domain.model.Settings

data class QuickBlockUiState(
    val savedApps: List<InstalledApp> = emptyList(),
    val savedPackageNames: Set<String> = emptySet(),
    val selectedPackageNames: Set<String> = emptySet(),
    val durationPresetMinutes: List<Int> = Settings.DEFAULT_QUICK_BLOCK_PRESET_MINUTES,
    val selectedDurationPresetIndex: Int = 0,
    val customDurationMinutes: Int? = null,
    val appBlockingHealth: HealthSnapshot? = null,
    val activeQuickBlocks: List<ActiveQuickBlockUiModel> = emptyList(),
    val startError: String? = null,
    val hasAppliedDefaults: Boolean = false,
    val isStarting: Boolean = false,
    val hasLoadedSavedApps: Boolean = false,
) {
    val durationMinutes: Int?
        get() = customDurationMinutes ?: durationPresetMinutes.getOrNull(selectedDurationPresetIndex)

    val isCustomDurationSelected: Boolean
        get() = customDurationMinutes != null
}
