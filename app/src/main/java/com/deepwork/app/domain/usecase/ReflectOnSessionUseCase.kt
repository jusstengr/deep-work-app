package com.deepwork.app.domain.usecase

import com.deepwork.app.domain.repository.SessionRepository
import com.deepwork.app.domain.session.SessionStateMachine
import javax.inject.Inject

class ReflectOnSessionUseCase
    @Inject
    constructor(
        private val sessionRepository: SessionRepository,
        private val sessionStateMachine: SessionStateMachine,
    ) {
        suspend operator fun invoke(command: ReflectOnSessionCommand): ReflectOnSessionResult {
            val session =
                sessionRepository.getSession(command.sessionId)
                    ?: return ReflectOnSessionResult.SessionNotFound
            if (!sessionStateMachine.isReflectionEligible(session.status)) {
                return ReflectOnSessionResult.ReflectionNotAvailable
            }

            val reflectedSession =
                session.copy(
                    goalOutcome = command.goalOutcome,
                    distractionBucket = command.distractionBucket,
                    distractionCategories = command.distractionCategories.toList().sorted(),
                )
            sessionRepository.saveSession(reflectedSession)

            return ReflectOnSessionResult.Reflected(reflectedSession)
        }
    }
