package com.deepwork.app.domain.usecase

import com.deepwork.app.domain.model.SessionStatus
import com.deepwork.app.domain.session.SessionStateMachine
import com.deepwork.app.domain.testdouble.FakeSessionRepository
import com.deepwork.app.domain.testdouble.testSession
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SkipSessionReflectionUseCaseTest {
    @Test
    fun doesNotPromptForAReflectionThatHasNotBeenSkipped() =
        runBlocking {
            val sessionRepository = FakeSessionRepository()
            sessionRepository.saveSession(testSession(status = SessionStatus.COMPLETED))

            assertNull(sessionRepository.getPendingReflectionPrompt())
        }

    @Test
    fun allowsOneLaterReflectionPromptAfterTheFirstSkip() =
        runBlocking {
            val sessionRepository = FakeSessionRepository()
            val session = testSession(status = SessionStatus.COMPLETED)
            sessionRepository.saveSession(session)
            val useCase = SkipSessionReflectionUseCase(sessionRepository, SessionStateMachine())

            assertEquals(SkipSessionReflectionResult.Skipped, useCase(session.id))
            assertEquals(1, sessionRepository.storedSession(session.id)?.reflectionSkipCount)
            assertEquals(session.id, sessionRepository.getPendingReflectionPrompt()?.id)
        }

    @Test
    fun stopsPromptingAfterTheSecondSkip() =
        runBlocking {
            val sessionRepository = FakeSessionRepository()
            val session = testSession(status = SessionStatus.QUIT)
            sessionRepository.saveSession(session)
            val useCase = SkipSessionReflectionUseCase(sessionRepository, SessionStateMachine())

            useCase(session.id)
            assertEquals(SkipSessionReflectionResult.Skipped, useCase(session.id))

            assertEquals(2, sessionRepository.storedSession(session.id)?.reflectionSkipCount)
            assertNull(sessionRepository.getPendingReflectionPrompt())
        }
}
