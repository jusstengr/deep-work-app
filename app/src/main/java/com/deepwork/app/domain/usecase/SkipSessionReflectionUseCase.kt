package com.deepwork.app.domain.usecase

import com.deepwork.app.domain.repository.SessionRepository
import com.deepwork.app.domain.session.SessionStateMachine
import javax.inject.Inject

class SkipSessionReflectionUseCase
    @Inject
    constructor(
        private val sessionRepository: SessionRepository,
        private val sessionStateMachine: SessionStateMachine,
    ) {
        suspend operator fun invoke(sessionId: String): SkipSessionReflectionResult {
            val session =
                sessionRepository.getSession(sessionId)
                    ?: return SkipSessionReflectionResult.ReflectionNotAvailable
            if (!sessionStateMachine.isReflectionEligible(session.status) || session.goalOutcome != null) {
                return SkipSessionReflectionResult.ReflectionNotAvailable
            }

            sessionRepository.saveSession(
                session.copy(
                    reflectionSkipCount = (session.reflectionSkipCount + 1).coerceAtMost(MAX_SKIP_COUNT),
                ),
            )
            return SkipSessionReflectionResult.Skipped
        }

        private companion object {
            const val MAX_SKIP_COUNT = 2
        }
    }
