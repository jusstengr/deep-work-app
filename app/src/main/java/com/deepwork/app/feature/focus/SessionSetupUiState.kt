package com.deepwork.app.feature.focus

import com.deepwork.app.domain.model.InstalledApp
import com.deepwork.app.domain.model.Settings
import com.deepwork.app.domain.usecase.ProtectionPrecondition

data class SessionSetupUiState(
    val goal: String = "",
    val durationPresetMinutes: List<Int> = Settings.DEFAULT_DEEP_WORK_PRESET_MINUTES,
    val selectedDurationPresetIndex: Int = 0,
    val customDurationMinutes: Int? = null,
    val savedBlockApps: List<InstalledApp> = emptyList(),
    val savedBlockPackageNames: Set<String> = emptySet(),
    val selectedBlockedPackages: Set<String> = emptySet(),
    val appBlockingEnabled: Boolean = false,
    val notificationProtectionEnabled: Boolean = false,
    val unavailablePreconditions: List<ProtectionPrecondition> = emptyList(),
    val startError: String? = null,
    val isStarting: Boolean = false,
    val hasAppliedDefaults: Boolean = false,
    val hasLoadedSavedApps: Boolean = false,
) {
    val plannedDurationMinutes: Int?
        get() = customDurationMinutes ?: durationPresetMinutes.getOrNull(selectedDurationPresetIndex)

    val isCustomDurationSelected: Boolean
        get() = customDurationMinutes != null
}
