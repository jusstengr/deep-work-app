package com.deepwork.app.domain.session

import com.deepwork.app.core.time.Clock
import com.deepwork.app.domain.model.Session
import com.deepwork.app.domain.model.SessionStatus

class SessionRecovery(
    private val sessionTimeCalculator: SessionTimeCalculator = SessionTimeCalculator(),
    private val sessionStateMachine: SessionStateMachine = SessionStateMachine(),
) {
    fun recover(
        session: Session,
        currentBootId: Int?,
        clock: Clock,
    ): SessionRecoveryResult {
        if (!sessionStateMachine.isLive(session.status)) {
            return SessionRecoveryResult(
                session = session,
                remainingDurationMs = 0,
                isFinalized = true,
                requiresProtectionRecheck = false,
            )
        }

        val timing = sessionTimeCalculator.calculate(session, currentBootId, clock)
        if (timing.clockAnomaly) {
            return SessionRecoveryResult(
                session =
                    session.copy(
                        endedAtEpochMs = clock.currentTimeMillis(),
                        actualDurationMs = 0,
                        status = SessionStatus.INTERRUPTED_RECOVERED,
                        clockAnomaly = true,
                    ),
                remainingDurationMs = 0,
                isFinalized = true,
                requiresProtectionRecheck = false,
            )
        }

        val remainingDurationMs = (session.plannedDurationMs - timing.elapsedDurationMs).coerceAtLeast(0)
        if (remainingDurationMs > 0) {
            val recoveredStatus =
                if (timing.usesElapsedRealtime) {
                    session.status
                } else {
                    SessionStatus.INTERRUPTED
                }

            return SessionRecoveryResult(
                session = session.copy(status = recoveredStatus),
                remainingDurationMs = remainingDurationMs,
                isFinalized = false,
                requiresProtectionRecheck = true,
            )
        }

        val finalizedStatus =
            if (timing.usesElapsedRealtime) {
                SessionStatus.COMPLETED
            } else {
                SessionStatus.INTERRUPTED_RECOVERED
            }

        return SessionRecoveryResult(
            session =
                session.copy(
                    endedAtEpochMs = session.startedAtEpochMs + session.plannedDurationMs,
                    actualDurationMs = session.plannedDurationMs,
                    status = finalizedStatus,
                    clockAnomaly = false,
                ),
            remainingDurationMs = 0,
            isFinalized = true,
            requiresProtectionRecheck = false,
        )
    }
}
