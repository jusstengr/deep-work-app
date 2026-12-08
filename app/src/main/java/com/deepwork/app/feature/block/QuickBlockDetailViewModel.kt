package com.deepwork.app.feature.block

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.deepwork.app.core.time.Clock
import com.deepwork.app.domain.model.InstalledApp
import com.deepwork.app.domain.model.QuickBlock
import com.deepwork.app.domain.repository.BootIdProvider
import com.deepwork.app.domain.repository.InstalledAppRepository
import com.deepwork.app.domain.repository.QuickBlockRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class QuickBlockDetailViewModel
    @Inject
    constructor(
        private val bootIdProvider: BootIdProvider,
        private val clock: Clock,
        private val installedAppRepository: InstalledAppRepository,
        private val quickBlockRepository: QuickBlockRepository,
    ) : ViewModel() {
        private val state = MutableStateFlow(QuickBlockDetailUiState())
        private var loadedQuickBlockId: String? = null
        private var quickBlock: QuickBlock? = null
        private var installedAppsByPackage: Map<String, InstalledApp> = emptyMap()
        private var quickBlockJob: Job? = null
        private var tickerJob: Job? = null

        val uiState: StateFlow<QuickBlockDetailUiState> = state.asStateFlow()

        fun loadQuickBlock(quickBlockId: String) {
            if (loadedQuickBlockId == quickBlockId) {
                return
            }

            loadedQuickBlockId = quickBlockId
            quickBlock = null
            state.value = QuickBlockDetailUiState()
            quickBlockJob?.cancel()
            tickerJob?.cancel()
            viewModelScope.launch {
                installedAppsByPackage =
                    installedAppRepository
                        .getInstalledApps()
                        .associateBy(InstalledApp::packageName)
                publishState()
            }
            quickBlockJob =
                viewModelScope.launch {
                    quickBlockRepository.observeQuickBlock(quickBlockId).collect { observedQuickBlock ->
                        quickBlock = observedQuickBlock
                        publishState()
                    }
                }
            tickerJob =
                viewModelScope.launch {
                    while (isActive) {
                        publishState()
                        delay(TICK_INTERVAL_MS)
                    }
                }
        }

        private fun publishState() {
            val currentQuickBlock = quickBlock
            if (currentQuickBlock == null) {
                state.value = QuickBlockDetailUiState(isLoading = false)
                return
            }

            val remainingDurationMs = currentQuickBlock.remainingDurationMs()
            state.value =
                QuickBlockDetailUiState(
                    isLoading = false,
                    isAvailable = true,
                    isActive = currentQuickBlock.finalizedAtEpochMs == null && remainingDurationMs > 0,
                    remainingTime = QuickBlockTimeFormatter.formatRemaining(remainingDurationMs),
                    endsAtLabel =
                        QuickBlockTimeFormatter.formatEndsAt(
                            epochMs = currentQuickBlock.endsAtEpochMs,
                            zoneId = clock.zoneId(),
                        ),
                    apps =
                        currentQuickBlock.blockedApps.map { packageName ->
                            QuickBlockDetailAppUiModel(
                                packageName = packageName,
                                label = installedAppsByPackage[packageName]?.label ?: "Unavailable app",
                            )
                        },
                )
        }

        private fun QuickBlock.remainingDurationMs(): Long {
            val isCurrentBoot = bootId != null && bootId == bootIdProvider.currentBootId()
            return if (isCurrentBoot) {
                val elapsedDurationMs = clock.elapsedRealtimeMillis() - startedAtElapsedRealtimeMs
                (durationMs - elapsedDurationMs).coerceAtLeast(0)
            } else {
                (endsAtEpochMs - clock.currentTimeMillis()).coerceAtLeast(0)
            }
        }

        private companion object {
            const val TICK_INTERVAL_MS = 1_000L
        }
    }
