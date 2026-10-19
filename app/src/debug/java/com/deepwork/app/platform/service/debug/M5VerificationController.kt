package com.deepwork.app.platform.service.debug

import com.deepwork.app.core.time.Clock
import com.deepwork.app.domain.model.IntegrityState
import com.deepwork.app.domain.model.QuickBlock
import com.deepwork.app.domain.model.Session
import com.deepwork.app.domain.model.SessionStatus
import com.deepwork.app.domain.repository.BlockingController
import com.deepwork.app.domain.repository.BootIdProvider
import com.deepwork.app.domain.repository.NotificationController
import com.deepwork.app.domain.repository.ProtectionServiceController
import com.deepwork.app.domain.repository.QuickBlockRepository
import com.deepwork.app.domain.repository.SessionRepository
import com.deepwork.app.platform.service.ProtectionServiceRuntimeState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import javax.inject.Inject

class M5VerificationController
    @Inject
    constructor(
        private val sessionRepository: SessionRepository,
        private val quickBlockRepository: QuickBlockRepository,
        private val blockingController: BlockingController,
        private val notificationController: NotificationController,
        private val protectionServiceController: ProtectionServiceController,
        private val runtimeState: ProtectionServiceRuntimeState,
        private val bootIdProvider: BootIdProvider,
        private val clock: Clock,
    ) {
        private val refreshes = MutableStateFlow(0)

        private val baseReport: Flow<M5VerificationReport> =
            combine(
                sessionRepository.observeSession(SESSION_ID),
                quickBlockRepository.observeQuickBlock(QUICK_BLOCK_ID),
                runtimeState.isRunning,
                blockingController.health,
                notificationController.health,
            ) { session, quickBlock, serviceRunning, blockingHealth, notificationHealth ->
                M5VerificationReport(
                    serviceRunning = serviceRunning,
                    sessionStatus = session?.status,
                    quickBlockActive =
                        quickBlock != null && quickBlock.finalizedAtEpochMs == null,
                    blockingHealth = blockingHealth,
                    notificationHealth = notificationHealth,
                )
            }

        val report: Flow<M5VerificationReport> =
            combine(baseReport, refreshes) { value, _ -> value }

        suspend fun startSession(targetPackage: String): String {
            val normalizedTargetPackage = targetPackage.trim()
            if (normalizedTargetPackage.isEmpty()) {
                return "Enter a package name first."
            }
            if (sessionRepository.observeLiveSession().first() != null) {
                return "A live Deep Work session already exists."
            }

            val startedAtEpochMs = clock.currentTimeMillis()
            val startedAtElapsedRealtimeMs = clock.elapsedRealtimeMillis()
            sessionRepository.saveSession(
                Session(
                    id = SESSION_ID,
                    createdAt = startedAtEpochMs,
                    startedAtEpochMs = startedAtEpochMs,
                    startedAtElapsedRealtimeMs = startedAtElapsedRealtimeMs,
                    bootId = bootIdProvider.currentBootId(),
                    zoneId = clock.zoneId().id,
                    plannedDurationMs = SESSION_DURATION_MS,
                    endedAtEpochMs = null,
                    actualDurationMs = null,
                    status = SessionStatus.ACTIVE,
                    goal = "M5 lifecycle verification",
                    goalOutcome = null,
                    distractionBucket = null,
                    distractionCategories = emptyList(),
                    quitReason = null,
                    blockedApps = listOf(normalizedTargetPackage),
                    notificationProtectionEnabled = false,
                    priorInterruptionFilter = null,
                    blockedAttemptCount = 0,
                    integrityState = IntegrityState.PROTECTION_UNAVAILABLE,
                    protectedDurationMs = 0,
                    clockAnomaly = false,
                ),
            )
            protectionServiceController.startIfLiveProtectionExists()
            refresh()
            return "15-minute lifecycle session saved."
        }

        suspend fun startQuickBlock(targetPackage: String): String {
            val normalizedTargetPackage = targetPackage.trim()
            if (normalizedTargetPackage.isEmpty()) {
                return "Enter a package name first."
            }

            val startedAtEpochMs = clock.currentTimeMillis()
            quickBlockRepository.saveQuickBlock(
                QuickBlock(
                    id = QUICK_BLOCK_ID,
                    startedAtEpochMs = startedAtEpochMs,
                    startedAtElapsedRealtimeMs = clock.elapsedRealtimeMillis(),
                    bootId = bootIdProvider.currentBootId(),
                    durationMs = QUICK_BLOCK_DURATION_MS,
                    endsAtEpochMs = startedAtEpochMs + QUICK_BLOCK_DURATION_MS,
                    blockedApps = listOf(normalizedTargetPackage),
                    finalizedAtEpochMs = null,
                ),
            )
            protectionServiceController.startIfLiveProtectionExists()
            refresh()
            return "2-minute Quick Block saved."
        }

        fun reconcile() {
            protectionServiceController.requestReconciliation()
            refresh()
        }

        fun refresh() {
            refreshes.update { value -> value + 1 }
        }

        private companion object {
            const val QUICK_BLOCK_DURATION_MS = 2 * 60 * 1_000L
            const val QUICK_BLOCK_ID = "m5-verification-quick-block"
            const val SESSION_DURATION_MS = 15 * 60 * 1_000L
            const val SESSION_ID = "m5-verification-session"
        }
    }
