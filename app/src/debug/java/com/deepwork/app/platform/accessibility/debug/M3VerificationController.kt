package com.deepwork.app.platform.accessibility.debug

import com.deepwork.app.core.time.Clock
import com.deepwork.app.domain.model.OwnerType
import com.deepwork.app.domain.model.ProtectionOwner
import com.deepwork.app.domain.model.QuickBlock
import com.deepwork.app.domain.repository.BlockAttemptRepository
import com.deepwork.app.domain.repository.BlockingController
import com.deepwork.app.domain.repository.HealthEventRepository
import com.deepwork.app.domain.repository.QuickBlockRepository
import com.deepwork.app.platform.accessibility.DeviceBootIdProvider
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

class M3VerificationController
    @Inject
    constructor(
        private val quickBlockRepository: QuickBlockRepository,
        private val blockAttemptRepository: BlockAttemptRepository,
        private val healthEventRepository: HealthEventRepository,
        private val blockingController: BlockingController,
        private val deviceBootIdProvider: DeviceBootIdProvider,
        private val clock: Clock,
    ) {
        val report: Flow<M3VerificationReport> =
            combine(
                quickBlockRepository.observeQuickBlock(OWNER.id),
                blockAttemptRepository.observeAttempts(OWNER),
                healthEventRepository.observeEvents(OWNER),
            ) { quickBlock, attempts, healthEvents ->
                M3VerificationReport(
                    isConfigured = quickBlock?.finalizedAtEpochMs == null,
                    targetPackage = quickBlock?.blockedApps?.singleOrNull(),
                    attemptCount = attempts.size,
                    latestRedirectSucceeded = attempts.lastOrNull()?.redirectSucceeded,
                    latestHealthEvent = healthEvents.lastOrNull(),
                )
            }

        suspend fun start(targetPackage: String): String {
            val normalizedPackage = targetPackage.trim()
            if (normalizedPackage.isEmpty()) {
                return "Enter a package name."
            }

            val startedAtEpochMs = clock.currentTimeMillis()
            val startedAtElapsedRealtimeMs = clock.elapsedRealtimeMillis()
            quickBlockRepository.saveQuickBlock(
                QuickBlock(
                    id = OWNER.id,
                    startedAtEpochMs = startedAtEpochMs,
                    startedAtElapsedRealtimeMs = startedAtElapsedRealtimeMs,
                    bootId = deviceBootIdProvider.currentBootId(),
                    durationMs = VERIFICATION_DURATION_MS,
                    endsAtEpochMs = startedAtEpochMs + VERIFICATION_DURATION_MS,
                    blockedApps = listOf(normalizedPackage),
                    finalizedAtEpochMs = null,
                ),
            )
            blockingController.startProtecting(
                owner = OWNER,
                packages = setOf(normalizedPackage),
                endsAtElapsedMs = startedAtElapsedRealtimeMs + VERIFICATION_DURATION_MS,
            )
            return "Temporary verification rule saved for 15 minutes."
        }

        suspend fun stop(): String {
            quickBlockRepository.finalizeQuickBlock(OWNER.id, clock.currentTimeMillis())
            blockingController.stopProtecting(OWNER)
            return "Verification rule cleared."
        }

        private companion object {
            val OWNER = ProtectionOwner(id = "m3-verification", type = OwnerType.QUICK_BLOCK)
            const val VERIFICATION_DURATION_MS = 15 * 60 * 1_000L
        }
    }
