package com.deepwork.app.platform.accessibility

import com.deepwork.app.core.time.Clock
import com.deepwork.app.domain.repository.BootIdProvider
import com.deepwork.app.domain.repository.QuickBlockRepository
import com.deepwork.app.domain.repository.SessionRepository
import com.deepwork.app.platform.apps.SystemPackageExclusions
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class EnforcementSnapshotUpdater
    @Inject
    constructor(
        private val sessionRepository: SessionRepository,
        private val quickBlockRepository: QuickBlockRepository,
        private val enforcementSnapshotFactory: EnforcementSnapshotFactory,
        private val enforcementSnapshotStore: EnforcementSnapshotStore,
        private val systemPackageExclusions: SystemPackageExclusions,
        private val bootIdProvider: BootIdProvider,
        private val clock: Clock,
        private val accessibilityServiceConnectionState: AccessibilityServiceConnectionState,
        private val accessibilityHealthReporter: AccessibilityHealthReporter,
    ) {
        private val updaterScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
        private val updaterLock = Any()

        @Volatile
        private var updateJob: Job? = null

        fun start() {
            synchronized(updaterLock) {
                if (updateJob?.isActive == true) {
                    return
                }

                updateJob =
                    updaterScope.launch {
                        combine(
                            sessionRepository.observeLiveSession(),
                            quickBlockRepository.observeUnfinalizedQuickBlocks(),
                        ) { liveSession, quickBlocks ->
                            val snapshot =
                                enforcementSnapshotFactory.create(
                                    liveSession = liveSession,
                                    liveQuickBlocks = quickBlocks,
                                    excludedPackages = systemPackageExclusions.refresh(),
                                    nowElapsedRealtimeMs = clock.elapsedRealtimeMillis(),
                                    nowEpochMs = clock.currentTimeMillis(),
                                    currentBootId = bootIdProvider.currentBootId(),
                                )
                            enforcementSnapshotStore.replace(snapshot)
                            accessibilityHealthReporter.report(
                                snapshot = snapshot,
                                isConnected = accessibilityServiceConnectionState.isConnected.value,
                            )
                        }.collect {}
                    }
            }
        }
    }
