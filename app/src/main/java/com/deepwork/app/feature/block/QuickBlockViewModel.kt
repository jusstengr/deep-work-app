package com.deepwork.app.feature.block

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.deepwork.app.core.time.Clock
import com.deepwork.app.domain.model.InstalledApp
import com.deepwork.app.domain.model.QuickBlock
import com.deepwork.app.domain.repository.BlocklistRepository
import com.deepwork.app.domain.repository.BootIdProvider
import com.deepwork.app.domain.repository.InstalledAppRepository
import com.deepwork.app.domain.repository.PermissionStateObserver
import com.deepwork.app.domain.repository.QuickBlockRepository
import com.deepwork.app.domain.repository.SettingsRepository
import com.deepwork.app.domain.usecase.StartQuickBlockCommand
import com.deepwork.app.domain.usecase.StartQuickBlockResult
import com.deepwork.app.domain.usecase.StartQuickBlockUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class QuickBlockViewModel
    @Inject
    constructor(
        private val blocklistRepository: BlocklistRepository,
        private val bootIdProvider: BootIdProvider,
        private val clock: Clock,
        private val installedAppRepository: InstalledAppRepository,
        private val permissionStateObserver: PermissionStateObserver,
        private val quickBlockRepository: QuickBlockRepository,
        private val settingsRepository: SettingsRepository,
        private val startQuickBlockUseCase: StartQuickBlockUseCase,
    ) : ViewModel() {
        private val navigation = MutableSharedFlow<QuickBlockNavigation>()
        private val state = MutableStateFlow(QuickBlockUiState())
        private var installedAppsByPackage: Map<String, InstalledApp> = emptyMap()
        private var liveQuickBlocks: List<QuickBlock> = emptyList()

        val navigationEvents: SharedFlow<QuickBlockNavigation> = navigation.asSharedFlow()
        val uiState: StateFlow<QuickBlockUiState> = state.asStateFlow()

        init {
            viewModelScope.launch {
                settingsRepository.settings.collect(::applyDefaultsIfNeeded)
            }
            viewModelScope.launch {
                blocklistRepository.observeSavedBlockApps().collect { savedApps ->
                    state.update { current ->
                        val savedPackageNames = savedApps.mapTo(linkedSetOf()) { it.packageName }
                        current.copy(
                            savedApps = savedPackageNames.mapNotNull(installedAppsByPackage::get),
                            savedPackageNames = savedPackageNames,
                            selectedPackageNames =
                                if (current.hasLoadedSavedApps) {
                                    current.selectedPackageNames.intersect(savedPackageNames)
                                } else {
                                    savedPackageNames
                                },
                            hasLoadedSavedApps = true,
                        )
                    }
                }
            }
            viewModelScope.launch {
                quickBlockRepository.observeUnfinalizedQuickBlocks().collect { quickBlocks ->
                    liveQuickBlocks = quickBlocks
                    state.update { current ->
                        current.withActiveQuickBlocks(quickBlocks)
                    }
                }
            }
            viewModelScope.launch {
                while (isActive) {
                    state.update { current -> current.withActiveQuickBlocks(liveQuickBlocks) }
                    delay(TICK_INTERVAL_MS)
                }
            }
            viewModelScope.launch {
                permissionStateObserver.appBlockingHealth.collect { health ->
                    state.update { current -> current.copy(appBlockingHealth = health) }
                }
            }
            loadInstalledApps()
            refreshProtectionState()
        }

        fun toggleApp(packageName: String) {
            state.update { current ->
                val selectedPackageNames = current.selectedPackageNames.toMutableSet()
                if (!selectedPackageNames.add(packageName)) {
                    selectedPackageNames.remove(packageName)
                }
                current.copy(selectedPackageNames = selectedPackageNames, startError = null)
            }
        }

        fun selectDuration(selection: QuickBlockDurationSelection) {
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
                    durationSelection = QuickBlockDurationSelection.CUSTOM,
                    customDurationMinutes = minutes.coerceIn(MIN_DURATION_MINUTES, MAX_DURATION_MINUTES).toString(),
                    startError = null,
                )
            }
        }

        fun startQuickBlock() {
            val current = state.value
            val durationMinutes = current.durationMinutes
            if (durationMinutes == null || durationMinutes <= 0) {
                state.update { it.copy(startError = "Choose a Quick Block duration.") }
                return
            }
            if (durationMinutes > MAX_DURATION_MINUTES) {
                state.update { it.copy(startError = "Quick Block duration cannot exceed 24 hours.") }
                return
            }
            if (current.selectedPackageNames.isEmpty()) {
                state.update { it.copy(startError = "Select at least one app to block.") }
                return
            }

            viewModelScope.launch {
                state.update {
                    it.copy(
                        isStarting = true,
                        startError = null,
                    )
                }
                permissionStateObserver.refresh()
                when (
                    val result =
                        startQuickBlockUseCase(
                            StartQuickBlockCommand(
                                durationMs = durationMinutes * MILLIS_PER_MINUTE,
                                blockedApps = current.selectedPackageNames,
                                bootId = bootIdProvider.currentBootId(),
                            ),
                        )
                ) {
                    is StartQuickBlockResult.Started ->
                        state.update {
                            it.copy(
                                isStarting = false,
                                selectedPackageNames = emptySet(),
                            )
                        }

                    is StartQuickBlockResult.PreconditionsNotMet -> {
                        state.update {
                            it.copy(
                                isStarting = false,
                            )
                        }
                        navigation.emit(QuickBlockNavigation.ACCESSIBILITY_CONSENT)
                    }

                    is StartQuickBlockResult.InvalidRequest ->
                        state.update { it.copy(isStarting = false, startError = result.message) }
                }
            }
        }

        private fun loadInstalledApps() {
            viewModelScope.launch {
                try {
                    val apps = installedAppRepository.getInstalledApps()
                    installedAppsByPackage = apps.associateBy(InstalledApp::packageName)
                    val stalePackageNames =
                        state.value.savedPackageNames - installedAppsByPackage.keys
                    stalePackageNames.forEach { packageName ->
                        blocklistRepository.removeBlockApp(packageName)
                    }
                    state.update { current ->
                        current.copy(
                            savedApps =
                                current.savedPackageNames
                                    .mapNotNull(installedAppsByPackage::get),
                        )
                    }
                } catch (_: Exception) {
                    state.update { current -> current.copy(startError = "Apps could not be loaded.") }
                }
            }
        }

        private fun refreshProtectionState() {
            viewModelScope.launch {
                permissionStateObserver.refresh()
            }
        }

        private fun applyDefaultsIfNeeded(settings: com.deepwork.app.domain.model.Settings) {
            state.update { current ->
                if (current.hasAppliedDefaults) {
                    current
                } else {
                    current.copy(
                        durationSelection = defaultDurationSelection(settings.quickBlockDefaultDurationMinutes),
                        customDurationMinutes =
                            if (settings.quickBlockDefaultDurationMinutes in PRESET_DURATION_MINUTES) {
                                ""
                            } else {
                                settings.quickBlockDefaultDurationMinutes.toString()
                            },
                        hasAppliedDefaults = true,
                    )
                }
            }
        }

        private fun defaultDurationSelection(minutes: Int): QuickBlockDurationSelection =
            QuickBlockDurationSelection.entries.firstOrNull { it.minutes == minutes }
                ?: QuickBlockDurationSelection.CUSTOM

        private fun QuickBlock.remainingDurationMs(): Long {
            val isCurrentBoot = bootId != null && bootId == bootIdProvider.currentBootId()
            return if (isCurrentBoot) {
                val elapsedDurationMs = clock.elapsedRealtimeMillis() - startedAtElapsedRealtimeMs
                (durationMs - elapsedDurationMs).coerceAtLeast(0)
            } else {
                (endsAtEpochMs - clock.currentTimeMillis()).coerceAtLeast(0)
            }
        }

        private fun QuickBlockUiState.withActiveQuickBlocks(quickBlocks: List<QuickBlock>): QuickBlockUiState {
            val activeQuickBlocks =
                quickBlocks
                    .mapNotNull { quickBlock ->
                        val remainingDurationMs = quickBlock.remainingDurationMs()
                        quickBlock
                            .takeIf { remainingDurationMs > 0 }
                            ?.let { activeQuickBlock ->
                                ActiveQuickBlockUiModel(
                                    id = activeQuickBlock.id,
                                    appCount = activeQuickBlock.blockedApps.size,
                                    remainingTime = QuickBlockTimeFormatter.formatRemaining(remainingDurationMs),
                                    endsAtLabel =
                                        QuickBlockTimeFormatter.formatEndsAt(
                                            epochMs = activeQuickBlock.endsAtEpochMs,
                                            zoneId = clock.zoneId(),
                                        ),
                                    endsAtEpochMs = activeQuickBlock.endsAtEpochMs,
                                )
                            }
                    }.sortedBy(ActiveQuickBlockUiModel::endsAtEpochMs)
            return copy(
                activeQuickBlocks = activeQuickBlocks,
            )
        }

        private companion object {
            const val MIN_DURATION_MINUTES = 1
            const val MAX_DURATION_MINUTES = 24 * 60
            const val MILLIS_PER_MINUTE = 60_000L
            const val TICK_INTERVAL_MS = 1_000L
            val PRESET_DURATION_MINUTES =
                QuickBlockDurationSelection.entries.mapNotNull(QuickBlockDurationSelection::minutes).toSet()
        }
    }
