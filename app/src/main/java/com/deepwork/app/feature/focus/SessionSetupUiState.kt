package com.deepwork.app.feature.focus

import com.deepwork.app.domain.model.HealthSnapshot
import com.deepwork.app.domain.model.SavedBlockApp
import com.deepwork.app.domain.usecase.ProtectionPrecondition

data class SessionSetupUiState(
    val goal: String = "",
    val durationSelection: SessionDurationSelection = SessionDurationSelection.FIFTY,
    val customDurationMinutes: String = "",
    val savedBlockApps: List<SavedBlockApp> = emptyList(),
    val selectedBlockedPackages: Set<String> = emptySet(),
    val notificationProtectionEnabled: Boolean = false,
    val appBlockingHealth: HealthSnapshot? = null,
    val unavailablePreconditions: List<ProtectionPrecondition> = emptyList(),
    val startError: String? = null,
    val isStarting: Boolean = false,
    val hasAppliedDefaults: Boolean = false,
    val hasLoadedSavedApps: Boolean = false,
) {
    val plannedDurationMinutes: Int?
        get() =
            when (durationSelection) {
                SessionDurationSelection.CUSTOM -> customDurationMinutes.toIntOrNull()
                else -> durationSelection.minutes
            }
}
