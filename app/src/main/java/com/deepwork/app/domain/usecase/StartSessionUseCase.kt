package com.deepwork.app.domain.usecase

import com.deepwork.app.core.time.Clock
import com.deepwork.app.domain.model.HealthEvent
import com.deepwork.app.domain.model.HealthSnapshot
import com.deepwork.app.domain.model.IntegrityState
import com.deepwork.app.domain.model.Mechanism
import com.deepwork.app.domain.model.OwnerType
import com.deepwork.app.domain.model.ProtectionHealth
import com.deepwork.app.domain.model.ProtectionOwner
import com.deepwork.app.domain.model.Session
import com.deepwork.app.domain.model.SessionStatus
import com.deepwork.app.domain.repository.BlockingController
import com.deepwork.app.domain.repository.HealthEventRepository
import com.deepwork.app.domain.repository.NotificationController
import com.deepwork.app.domain.repository.ProtectionServiceController
import com.deepwork.app.domain.repository.SessionRepository
import kotlinx.coroutines.flow.first
import java.util.UUID
import javax.inject.Inject

class StartSessionUseCase
    @Inject
    constructor(
        private val sessionRepository: SessionRepository,
        private val healthEventRepository: HealthEventRepository,
        private val blockingController: BlockingController,
        private val notificationController: NotificationController,
        private val preconditionEvaluator: ProtectionPreconditionEvaluator,
        private val protectionServiceController: ProtectionServiceController,
        private val clock: Clock,
    ) {
        suspend operator fun invoke(command: StartSessionCommand): StartSessionResult {
            val normalizedGoal = command.goal.trim()
            if (normalizedGoal.isEmpty()) {
                return StartSessionResult.InvalidRequest("A session goal is required.")
            }
            if (command.plannedDurationMs <= 0) {
                return StartSessionResult.InvalidRequest("Session duration must be greater than zero.")
            }
            if (sessionRepository.observeLiveSession().first() != null) {
                return StartSessionResult.SessionAlreadyLive
            }

            val unavailablePreconditions =
                preconditionEvaluator.evaluate(
                    appBlockingRequested = command.blockedApps.isNotEmpty(),
                    notificationProtectionRequested = command.notificationProtectionEnabled,
                )
            if (unavailablePreconditions.isNotEmpty() && !command.allowUnavailableProtection) {
                return StartSessionResult.PreconditionsNotMet(unavailablePreconditions)
            }

            val startedAtEpochMs = clock.currentTimeMillis()
            val startedAtElapsedRealtimeMs = clock.elapsedRealtimeMillis()
            val session =
                Session(
                    id = UUID.randomUUID().toString(),
                    createdAt = startedAtEpochMs,
                    startedAtEpochMs = startedAtEpochMs,
                    startedAtElapsedRealtimeMs = startedAtElapsedRealtimeMs,
                    bootId = command.bootId,
                    zoneId = clock.zoneId().id,
                    plannedDurationMs = command.plannedDurationMs,
                    endedAtEpochMs = null,
                    actualDurationMs = null,
                    status = SessionStatus.ACTIVE,
                    goal = normalizedGoal,
                    goalOutcome = null,
                    distractionBucket = null,
                    distractionCategories = emptyList(),
                    quitReason = null,
                    blockedApps = command.blockedApps.toList().sorted(),
                    notificationProtectionEnabled = command.notificationProtectionEnabled,
                    priorInterruptionFilter = null,
                    blockedAttemptCount = 0,
                    integrityState = IntegrityState.PROTECTION_UNAVAILABLE,
                    protectedDurationMs = 0,
                    clockAnomaly = false,
                )
            val owner = ProtectionOwner(id = session.id, type = OwnerType.SESSION)

            sessionRepository.saveSession(session)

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

            val unavailableMechanisms = unavailablePreconditions.map(ProtectionPrecondition::mechanism).toSet()
            if (Mechanism.APP_BLOCKING !in unavailableMechanisms && command.blockedApps.isNotEmpty()) {
                blockingController.startProtecting(
                    owner = owner,
                    packages = command.blockedApps,
                    endsAtElapsedMs = startedAtElapsedRealtimeMs + command.plannedDurationMs,
                )
                recordControllerHealth(owner, Mechanism.APP_BLOCKING, blockingController.health.first())
            }
            if (Mechanism.NOTIFICATION !in unavailableMechanisms && command.notificationProtectionEnabled) {
                notificationController.enable(owner)
                recordControllerHealth(owner, Mechanism.NOTIFICATION, notificationController.health.first())
            }
            protectionServiceController.startIfLiveProtectionExists()

            return StartSessionResult.Started(
                session = session,
                unavailablePreconditions = unavailablePreconditions,
            )
        }

        private suspend fun recordControllerHealth(
            owner: ProtectionOwner,
            mechanism: Mechanism,
            healthSnapshot: HealthSnapshot,
        ) {
            healthEventRepository.recordEvent(
                HealthEvent(
                    ownerId = owner.id,
                    ownerType = owner.type,
                    mechanism = mechanism,
                    health = healthSnapshot.health,
                    reason = healthSnapshot.reason,
                    timestampEpochMs = clock.currentTimeMillis(),
                    elapsedRealtimeMs = clock.elapsedRealtimeMillis(),
                ),
            )
        }
    }
