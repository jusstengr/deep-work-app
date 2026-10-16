package com.deepwork.app.domain.usecase

import com.deepwork.app.core.time.Clock
import com.deepwork.app.domain.model.HealthEvent
import com.deepwork.app.domain.model.Mechanism
import com.deepwork.app.domain.model.OwnerType
import com.deepwork.app.domain.model.ProtectionHealth
import com.deepwork.app.domain.model.ProtectionOwner
import com.deepwork.app.domain.model.QuickBlock
import com.deepwork.app.domain.repository.BlockingController
import com.deepwork.app.domain.repository.HealthEventRepository
import com.deepwork.app.domain.repository.ProtectionServiceController
import com.deepwork.app.domain.repository.QuickBlockRepository
import kotlinx.coroutines.flow.first
import java.util.UUID

class StartQuickBlockUseCase(
    private val quickBlockRepository: QuickBlockRepository,
    private val healthEventRepository: HealthEventRepository,
    private val blockingController: BlockingController,
    private val preconditionEvaluator: ProtectionPreconditionEvaluator,
    private val protectionServiceController: ProtectionServiceController,
    private val clock: Clock,
) {
    suspend operator fun invoke(command: StartQuickBlockCommand): StartQuickBlockResult {
        if (command.blockedApps.isEmpty()) {
            return StartQuickBlockResult.InvalidRequest("Select at least one app to block.")
        }
        if (command.durationMs <= 0) {
            return StartQuickBlockResult.InvalidRequest("Quick Block duration must be greater than zero.")
        }
        if (command.durationMs > MAX_QUICK_BLOCK_DURATION_MS) {
            return StartQuickBlockResult.InvalidRequest("Quick Block duration cannot exceed 24 hours.")
        }

        val unavailablePreconditions =
            preconditionEvaluator.evaluate(
                appBlockingRequested = true,
                notificationProtectionRequested = false,
            )
        if (unavailablePreconditions.isNotEmpty() && !command.allowUnavailableProtection) {
            return StartQuickBlockResult.PreconditionsNotMet(unavailablePreconditions)
        }

        val startedAtEpochMs = clock.currentTimeMillis()
        val startedAtElapsedRealtimeMs = clock.elapsedRealtimeMillis()
        val quickBlock =
            QuickBlock(
                id = UUID.randomUUID().toString(),
                startedAtEpochMs = startedAtEpochMs,
                startedAtElapsedRealtimeMs = startedAtElapsedRealtimeMs,
                bootId = command.bootId,
                durationMs = command.durationMs,
                endsAtEpochMs = startedAtEpochMs + command.durationMs,
                blockedApps = command.blockedApps.toList().sorted(),
                finalizedAtEpochMs = null,
            )
        val owner = ProtectionOwner(id = quickBlock.id, type = OwnerType.QUICK_BLOCK)

        quickBlockRepository.saveQuickBlock(quickBlock)

        unavailablePreconditions.forEach { precondition ->
            healthEventRepository.recordEvent(
                HealthEvent(
                    ownerId = owner.id,
                    ownerType = owner.type,
                    mechanism = precondition.mechanism,
                    health = ProtectionHealth.UNAVAILABLE,
                    reason = precondition.reason,
                    timestampEpochMs = startedAtEpochMs,
                    elapsedRealtimeMs = startedAtElapsedRealtimeMs,
                ),
            )
        }

        if (unavailablePreconditions.isEmpty()) {
            blockingController.startProtecting(
                owner = owner,
                packages = command.blockedApps,
                endsAtElapsedMs = startedAtElapsedRealtimeMs + command.durationMs,
            )
            val healthSnapshot = blockingController.health.first()
            healthEventRepository.recordEvent(
                HealthEvent(
                    ownerId = owner.id,
                    ownerType = owner.type,
                    mechanism = Mechanism.APP_BLOCKING,
                    health = healthSnapshot.health,
                    reason = healthSnapshot.reason,
                    timestampEpochMs = clock.currentTimeMillis(),
                    elapsedRealtimeMs = clock.elapsedRealtimeMillis(),
                ),
            )
        }
        protectionServiceController.startIfLiveProtectionExists()

        return StartQuickBlockResult.Started(
            quickBlock = quickBlock,
            unavailablePreconditions = unavailablePreconditions,
        )
    }

    private companion object {
        const val MAX_QUICK_BLOCK_DURATION_MS = 24 * 60 * 60 * 1_000L
    }
}
