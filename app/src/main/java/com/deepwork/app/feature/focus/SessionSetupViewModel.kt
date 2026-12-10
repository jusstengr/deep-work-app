package com.deepwork.app.feature.focus

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.deepwork.app.domain.model.InstalledApp
import com.deepwork.app.domain.repository.BlocklistRepository
import com.deepwork.app.domain.repository.BootIdProvider
import com.deepwork.app.domain.repository.InstalledAppRepository
import com.deepwork.app.domain.repository.PermissionStateObserver
import com.deepwork.app.domain.repository.SessionReflectionPromptTracker
import com.deepwork.app.domain.repository.SettingsRepository
import com.deepwork.app.domain.usecase.StartSessionCommand
import com.deepwork.app.domain.usecase.StartSessionResult
import com.deepwork.app.domain.usecase.StartSessionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SessionSetupViewModel
    @Inject
    constructor(
        private val blocklistRepository: BlocklistRepository,
        private val bootIdProvider: BootIdProvider,
        private val installedAppRepository: InstalledAppRepository,
        private val permissionStateObserver: PermissionStateObserver,
        private val settingsRepository: SettingsRepository,
        private val sessionReflectionPromptTracker: SessionReflectionPromptTracker,
        private val startSessionUseCase: StartSessionUseCase,
    ) : ViewModel() {
        private val state = MutableStateFlow(SessionSetupUiState())
        private val navigationEvents = MutableSharedFlow<SessionSetupNavigation>(extraBufferCapacity = 1)
        private var installedAppsByPackage: Map<String, InstalledApp> = emptyMap()

        val uiState: StateFlow<SessionSetupUiState> = state.asStateFlow()
        val navigation: SharedFlow<SessionSetupNavigation> = navigationEvents.asSharedFlow()

        init {
            viewModelScope.launch {
                settingsRepository.settings.collect(::applyDefaultsIfNeeded)
            }
            viewModelScope.launch {
                blocklistRepository.observeSavedBlockApps().collect(::updateSavedBlockApps)
            }
            loadInstalledApps()
        }

        fun updateGoal(value: String) {
            state.update { current -> current.copy(goal = value, startError = null) }
        }

        fun selectDuration(selection: SessionDurationSelection) {
            state.update { current ->
                current.copy(
                    durationSelection = selection,
                    startError = null,
                )
            }
        }

        fun setCustomDuration(minutes: Int) {
            state.update { current ->
                current.copy(
                    durationSelection = SessionDurationSelection.CUSTOM,
                    customDurationMinutes = minutes.coerceIn(MIN_DURATION_MINUTES, MAX_DURATION_MINUTES).toString(),
                    startError = null,
                )
            }
        }

        fun setSelectedBlockedPackages(
            packageNames: Set<String>,
            enableAppBlocking: Boolean = false,
        ) {
            state.update { current ->
                val selectedPackages = packageNames.intersect(current.savedBlockPackageNames)
                current.copy(
                    selectedBlockedPackages = selectedPackages,
                    appBlockingEnabled =
                        if (enableAppBlocking) {
                            selectedPackages.isNotEmpty()
                        } else {
                            current.appBlockingEnabled && selectedPackages.isNotEmpty()
                        },
                )
            }
        }

        fun setAppBlockingEnabled(enabled: Boolean) {
            state.update { current ->
                current.copy(
                    appBlockingEnabled = enabled && current.selectedBlockedPackages.isNotEmpty(),
                )
            }
        }

        fun setNotificationProtectionEnabled(enabled: Boolean) {
            state.update { current -> current.copy(notificationProtectionEnabled = enabled) }
        }

        fun startSession(allowUnavailableProtection: Boolean = false) {
            val current = state.value
            val plannedDurationMinutes = current.plannedDurationMinutes
            if (plannedDurationMinutes == null || plannedDurationMinutes <= 0) {
                state.update { value -> value.copy(startError = "Choose a session duration.") }
                return
            }

            viewModelScope.launch {
                state.update {
                    it.copy(
                        isStarting = true,
                        startError = null,
                        unavailablePreconditions = emptyList(),
                    )
                }
                permissionStateObserver.refresh()

                when (
                    val result =
                        startSessionUseCase(
                            StartSessionCommand(
                                goal = current.goal,
                                plannedDurationMs = plannedDurationMinutes * MILLIS_PER_MINUTE,
                                blockedApps =
                                    if (current.appBlockingEnabled) {
                                        current.selectedBlockedPackages
                                    } else {
                                        emptySet()
                                    },
                                notificationProtectionEnabled = current.notificationProtectionEnabled,
                                bootId = bootIdProvider.currentBootId(),
                                allowUnavailableProtection = allowUnavailableProtection,
                            ),
                        )
                ) {
                    is StartSessionResult.Started -> {
                        sessionReflectionPromptTracker.trackSession(result.session.id)
                        state.update { it.copy(isStarting = false) }
                        navigationEvents.tryEmit(SessionSetupNavigation.ActiveSession)
                    }

                    is StartSessionResult.PreconditionsNotMet -> {
                        state.update {
                            it.copy(
                                isStarting = false,
                                unavailablePreconditions = result.preconditions,
                            )
                        }
                    }

                    is StartSessionResult.InvalidRequest -> {
                        state.update { it.copy(isStarting = false, startError = result.message) }
                    }

                    StartSessionResult.SessionAlreadyLive -> {
                        state.update { it.copy(isStarting = false) }
                        navigationEvents.tryEmit(SessionSetupNavigation.ActiveSession)
                    }
                }
            }
        }

        fun continueWithoutUnavailableProtection() {
            state.update { current -> current.copy(unavailablePreconditions = emptyList()) }
            startSession(allowUnavailableProtection = true)
        }

        fun dismissUnavailableProtection() {
            state.update { current -> current.copy(unavailablePreconditions = emptyList()) }
        }

        private fun applyDefaultsIfNeeded(settings: com.deepwork.app.domain.model.Settings) {
            state.update { current ->
                if (current.hasAppliedDefaults) {
                    current
                } else {
                    current.copy(
                        durationSelection = defaultDurationSelection(settings.defaultDurationMinutes),
                        customDurationMinutes =
                            if (settings.defaultDurationMinutes in PRESET_DURATION_MINUTES) {
                                ""
                            } else {
                                settings.defaultDurationMinutes.toString()
                            },
                        notificationProtectionEnabled = settings.notificationProtectionDefault,
                        hasAppliedDefaults = true,
                    )
                }
            }
        }

        private fun updateSavedBlockApps(savedBlockApps: List<com.deepwork.app.domain.model.SavedBlockApp>) {
            state.update { current ->
                val availablePackages = savedBlockApps.mapTo(linkedSetOf()) { it.packageName }
                current.copy(
                    savedBlockApps = availablePackages.mapNotNull(installedAppsByPackage::get),
                    savedBlockPackageNames = availablePackages,
                    selectedBlockedPackages =
                        if (current.hasLoadedSavedApps) {
                            current.selectedBlockedPackages.intersect(availablePackages)
                        } else {
                            availablePackages
                        },
                    appBlockingEnabled =
                        current.appBlockingEnabled &&
                            (
                                if (current.hasLoadedSavedApps) {
                                    current.selectedBlockedPackages.intersect(availablePackages)
                                } else {
                                    availablePackages
                                }
                            ).isNotEmpty(),
                    hasLoadedSavedApps = true,
                )
            }
        }

        private fun loadInstalledApps() {
            viewModelScope.launch {
                try {
                    val installedApps = installedAppRepository.getInstalledApps()
                    installedAppsByPackage = installedApps.associateBy(InstalledApp::packageName)
                    state.update { current ->
                        val availablePackages = current.savedBlockPackageNames.intersect(installedAppsByPackage.keys)
                        current.copy(
                            savedBlockApps = availablePackages.mapNotNull(installedAppsByPackage::get),
                            selectedBlockedPackages = current.selectedBlockedPackages.intersect(availablePackages),
                            appBlockingEnabled =
                                current.appBlockingEnabled &&
                                    current.selectedBlockedPackages.intersect(availablePackages).isNotEmpty(),
                        )
                    }
                } catch (_: Exception) {
                    state.update { current -> current.copy(startError = "Apps could not be loaded.") }
                }
            }
        }

        private fun defaultDurationSelection(minutes: Int): SessionDurationSelection =
            SessionDurationSelection.entries.firstOrNull { it.minutes == minutes }
                ?: SessionDurationSelection.CUSTOM

        private companion object {
            const val MIN_DURATION_MINUTES = 1
            const val MAX_DURATION_MINUTES = 24 * 60
            const val MILLIS_PER_MINUTE = 60_000L
            val PRESET_DURATION_MINUTES =
                SessionDurationSelection.entries.mapNotNull(SessionDurationSelection::minutes).toSet()
        }
    }
