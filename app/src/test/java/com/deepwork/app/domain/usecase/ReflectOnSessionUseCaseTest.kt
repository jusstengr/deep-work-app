package com.deepwork.app.domain.usecase

import com.deepwork.app.domain.model.DistractionBucket
import com.deepwork.app.domain.model.GoalOutcome
import com.deepwork.app.domain.model.SessionStatus
import com.deepwork.app.domain.session.SessionStateMachine
import com.deepwork.app.domain.testdouble.FakeSessionRepository
import com.deepwork.app.domain.testdouble.testSession
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class ReflectOnSessionUseCaseTest {
    @Test
    fun savesReflectionOnlyForFinalizedSession() =
        runBlocking {
            val sessionRepository = FakeSessionRepository()
            val completedSession = testSession(status = SessionStatus.COMPLETED)
            sessionRepository.saveSession(completedSession)
            val useCase = ReflectOnSessionUseCase(sessionRepository, SessionStateMachine())

            val result =
                useCase(
                    ReflectOnSessionCommand(
                        sessionId = completedSession.id,
                        goalOutcome = GoalOutcome.ACCOMPLISHED,
                        distractionBucket = DistractionBucket.ONE,
                        distractionCategories = setOf("Messages", "Phone"),
                    ),
                )

            val reflectedSession = (result as ReflectOnSessionResult.Reflected).session
            assertEquals(GoalOutcome.ACCOMPLISHED, reflectedSession.goalOutcome)
            assertEquals(DistractionBucket.ONE, reflectedSession.distractionBucket)
            assertEquals(listOf("Messages", "Phone"), reflectedSession.distractionCategories)
            assertEquals(0, reflectedSession.reflectionSkipCount)
        }

    @Test
    fun rejectsReflectionForLiveSession() =
        runBlocking {
            val sessionRepository = FakeSessionRepository()
            val liveSession = testSession(status = SessionStatus.ACTIVE)
            sessionRepository.saveSession(liveSession)
            val useCase = ReflectOnSessionUseCase(sessionRepository, SessionStateMachine())

            val result =
                useCase(
                    ReflectOnSessionCommand(
                        sessionId = liveSession.id,
                        goalOutcome = GoalOutcome.PARTIAL,
                        distractionBucket = DistractionBucket.TWO_THREE,
                        distractionCategories = emptySet(),
                    ),
                )

            assertEquals(ReflectOnSessionResult.ReflectionNotAvailable, result)
        }
}
