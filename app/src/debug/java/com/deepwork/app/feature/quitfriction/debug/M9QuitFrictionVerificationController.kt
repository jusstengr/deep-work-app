package com.deepwork.app.feature.quitfriction.debug

import com.deepwork.app.core.time.Clock
import com.deepwork.app.domain.model.IntegrityState
import com.deepwork.app.domain.model.Session
import com.deepwork.app.domain.model.SessionStatus
import com.deepwork.app.domain.repository.BootIdProvider
import com.deepwork.app.domain.repository.ProtectionServiceController
import com.deepwork.app.domain.repository.SessionRepository
import kotlinx.coroutines.flow.first
import java.util.UUID
import javax.inject.Inject

class M9QuitFrictionVerificationController
    @Inject
    constructor(
        private val bootIdProvider: BootIdProvider,
        private val clock: Clock,
        private val protectionServiceController: ProtectionServiceController,
        private val sessionRepository: SessionRepository,
    ) {
        suspend fun prepareValidationSession(): M9QuitFrictionPreparation {
            val existingLiveSession = sessionRepository.observeLiveSession().first()
            if (existingLiveSession != null) {
                return if (existingLiveSession.goal == VALIDATION_SESSION_GOAL) {
                    M9QuitFrictionPreparation.Ready(sessionId = existingLiveSession.id)
                } else {
                    M9QuitFrictionPreparation.ExistingLiveSession
                }
            }

            val startedAtEpochMs = clock.currentTimeMillis()
            val sessionId = UUID.randomUUID().toString()
            sessionRepository.saveSession(
                Session(
                    id = sessionId,
                    createdAt = startedAtEpochMs,
                    startedAtEpochMs = startedAtEpochMs,
                    startedAtElapsedRealtimeMs = clock.elapsedRealtimeMillis(),
                    bootId = bootIdProvider.currentBootId(),
                    zoneId = clock.zoneId().id,
                    plannedDurationMs = VALIDATION_SESSION_DURATION_MS,
                    endedAtEpochMs = null,
                    actualDurationMs = null,
                    status = SessionStatus.ACTIVE,
                    goal = VALIDATION_SESSION_GOAL,
                    goalOutcome = null,
                    distractionBucket = null,
                    distractionCategories = emptyList(),
                    quitReason = null,
                    blockedApps = emptyList(),
                    notificationProtectionEnabled = false,
                    priorInterruptionFilter = null,
                    blockedAttemptCount = 0,
                    integrityState = IntegrityState.PROTECTION_UNAVAILABLE,
                    protectedDurationMs = 0,
                    clockAnomaly = false,
                ),
            )
            protectionServiceController.startIfLiveProtectionExists()
            return M9QuitFrictionPreparation.Ready(sessionId = sessionId)
        }

        private companion object {
            const val VALIDATION_SESSION_GOAL = "M9 Quit Friction validation"
            const val VALIDATION_SESSION_DURATION_MS = 30 * 60 * 1_000L
        }
    }
