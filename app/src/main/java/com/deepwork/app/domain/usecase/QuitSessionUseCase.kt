package com.deepwork.app.domain.usecase

import com.deepwork.app.core.time.Clock
import com.deepwork.app.domain.model.OwnerType
import com.deepwork.app.domain.model.ProtectionOwner
import com.deepwork.app.domain.model.SessionStatus
import com.deepwork.app.domain.protection.IntegrityCalculator
import com.deepwork.app.domain.repository.BlockingController
import com.deepwork.app.domain.repository.HealthEventRepository
import com.deepwork.app.domain.repository.NotificationController
import com.deepwork.app.domain.repository.ProtectionServiceController
import com.deepwork.app.domain.repository.SessionRepository
import com.deepwork.app.domain.session.SessionStateMachine
import com.deepwork.app.domain.session.SessionTimeCalculator
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class QuitSessionUseCase
    @Inject
    constructor(
        private val sessionRepository: SessionRepository,
        private val healthEventRepository: HealthEventRepository,
        private val blockingController: BlockingController,
        private val notificationController: NotificationController,
        private val sessionTimeCalculator: SessionTimeCalculator,
        private val sessionStateMachine: SessionStateMachine,
        private val integrityCalculator: IntegrityCalculator,
        private val protectionServiceController: ProtectionServiceController,
        private val clock: Clock,
    ) {
        suspend operator fun invoke(command: QuitSessionCommand): QuitSessionResult {
            val quitReason = command.quitReason.trim()
            if (quitReason.isEmpty()) {
                return QuitSessionResult.InvalidRequest("A quit reason is required.")
            }

            val session = sessionRepository.getSession(command.sessionId) ?: return QuitSessionResult.SessionNotFound
            if (!sessionStateMachine.isLive(session.status)) {
                return QuitSessionResult.SessionNotLive
            }

            val timing = sessionTimeCalculator.calculate(session, command.currentBootId, clock)
            val actualDurationMs = timing.elapsedDurationMs.coerceAtMost(session.plannedDurationMs)
            val endedAtEpochMs = clock.currentTimeMillis()
            val endedAtElapsedRealtimeMs = clock.elapsedRealtimeMillis()
            val quittingSession =
                session.copy(
                    endedAtEpochMs = endedAtEpochMs,
                    actualDurationMs = actualDurationMs,
                    status = SessionStatus.QUIT,
                    quitReason = quitReason,
                    clockAnomaly = session.clockAnomaly || timing.clockAnomaly,
                )
            val owner = ProtectionOwner(id = session.id, type = OwnerType.SESSION)

            sessionRepository.saveSession(quittingSession)

            if (session.blockedApps.isNotEmpty()) {
                blockingController.stopProtecting(owner)
            }
            if (session.notificationProtectionEnabled) {
                notificationController.restore(owner)
            }

            val sessionAfterProtectionStopped = sessionRepository.getSession(session.id) ?: quittingSession

            val integrityEndEpochMs =
                if (timing.usesElapsedRealtime) {
                    session.startedAtEpochMs + actualDurationMs
                } else {
                    session.startedAtEpochMs + actualDurationMs
                }
            val integrityEndElapsedRealtimeMs = session.startedAtElapsedRealtimeMs + actualDurationMs
            val integrity =
                integrityCalculator.calculate(
                    session = sessionAfterProtectionStopped,
                    endedAtEpochMs = integrityEndEpochMs,
                    endedAtElapsedRealtimeMs = integrityEndElapsedRealtimeMs,
                    currentBootId = command.currentBootId,
                    healthEvents = healthEventRepository.observeEvents(owner).first(),
                )
            val finalizedSession =
                sessionAfterProtectionStopped.copy(
                    integrityState = integrity.integrityState,
                    protectedDurationMs = integrity.protectedDurationMs,
                )

            sessionRepository.saveSession(finalizedSession)
            protectionServiceController.requestReconciliation()

            return QuitSessionResult.Quit(finalizedSession)
        }
    }
