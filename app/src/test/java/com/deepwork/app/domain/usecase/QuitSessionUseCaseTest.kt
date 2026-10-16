package com.deepwork.app.domain.usecase

import com.deepwork.app.domain.model.HealthEvent
import com.deepwork.app.domain.model.HealthReason
import com.deepwork.app.domain.model.Mechanism
import com.deepwork.app.domain.model.OwnerType
import com.deepwork.app.domain.model.ProtectionHealth
import com.deepwork.app.domain.model.SessionStatus
import com.deepwork.app.domain.protection.IntegrityCalculator
import com.deepwork.app.domain.session.SessionStateMachine
import com.deepwork.app.domain.session.SessionTimeCalculator
import com.deepwork.app.domain.testdouble.FakeBlockingController
import com.deepwork.app.domain.testdouble.FakeClock
import com.deepwork.app.domain.testdouble.FakeHealthEventRepository
import com.deepwork.app.domain.testdouble.FakeNotificationController
import com.deepwork.app.domain.testdouble.FakeProtectionServiceController
import com.deepwork.app.domain.testdouble.FakeSessionRepository
import com.deepwork.app.domain.testdouble.testSession
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class QuitSessionUseCaseTest {
    @Test
    fun persistsQuitBeforeStoppingProtectionAndFinalizesIntegrity() =
        runBlocking {
            val clock = FakeClock(epochMs = 1_000, elapsedRealtimeMs = 500)
            val sessionRepository = FakeSessionRepository()
            val healthEventRepository = FakeHealthEventRepository()
            val blockingController = FakeBlockingController()
            val session = testSession()
            sessionRepository.saveSession(session)
            healthEventRepository.recordEvent(
                HealthEvent(
                    ownerId = session.id,
                    ownerType = OwnerType.SESSION,
                    mechanism = Mechanism.APP_BLOCKING,
                    health = ProtectionHealth.ACTIVE,
                    reason = HealthReason.OK,
                    timestampEpochMs = 1_000,
                    elapsedRealtimeMs = 500,
                ),
            )
            blockingController.onStopProtecting = { owner ->
                assertEquals(SessionStatus.QUIT, sessionRepository.storedSession(owner.id)?.status)
            }
            clock.advanceBy(3_000)
            val protectionServiceController = FakeProtectionServiceController()
            val useCase =
                QuitSessionUseCase(
                    sessionRepository = sessionRepository,
                    healthEventRepository = healthEventRepository,
                    blockingController = blockingController,
                    notificationController = FakeNotificationController(),
                    sessionTimeCalculator = SessionTimeCalculator(),
                    sessionStateMachine = SessionStateMachine(),
                    integrityCalculator = IntegrityCalculator(),
                    protectionServiceController = protectionServiceController,
                    clock = clock,
                )

            val result = useCase(QuitSessionCommand(session.id, "Need to take a call", currentBootId = 1))

            val quitSession = (result as QuitSessionResult.Quit).session
            assertEquals(SessionStatus.QUIT, quitSession.status)
            assertEquals(3_000L, quitSession.actualDurationMs)
            assertEquals(3_000L, quitSession.protectedDurationMs)
            assertEquals(1, blockingController.stoppedOwners.size)
            assertEquals(1, protectionServiceController.reconciliationRequestCount)
            assertTrue(quitSession.quitReason?.isNotBlank() == true)
        }
}
