package com.deepwork.app.domain.usecase

import com.deepwork.app.domain.model.IntegrityState
import com.deepwork.app.domain.model.OwnerType
import com.deepwork.app.domain.model.ProtectionOwner
import com.deepwork.app.domain.model.QuickBlock
import com.deepwork.app.domain.model.Session
import com.deepwork.app.domain.model.SessionStatus
import com.deepwork.app.domain.testdouble.FakeBlockingController
import com.deepwork.app.domain.testdouble.FakeNotificationController
import com.deepwork.app.domain.testdouble.FakeProtectionServiceController
import com.deepwork.app.domain.testdouble.FakeQuickBlockRepository
import com.deepwork.app.domain.testdouble.FakeSessionReflectionPromptTracker
import com.deepwork.app.domain.testdouble.FakeSessionRepository
import com.deepwork.app.domain.testdouble.FakeSettingsRepository
import com.deepwork.app.domain.testdouble.FakeUserDataRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class DeleteAllUserDataUseCaseTest {
    @Test
    fun stopsLiveProtectionBeforeClearingStoredData() =
        runBlocking {
            val sessionRepository = FakeSessionRepository()
            sessionRepository.saveSession(activeSession())
            val quickBlockRepository = FakeQuickBlockRepository()
            quickBlockRepository.saveQuickBlock(activeQuickBlock())
            val blockingController = FakeBlockingController()
            val notificationController = FakeNotificationController()
            val protectionServiceController = FakeProtectionServiceController()
            val reflectionPromptTracker = FakeSessionReflectionPromptTracker()
            val userDataRepository = FakeUserDataRepository()
            val settingsRepository = FakeSettingsRepository()

            DeleteAllUserDataUseCase(
                blockingController = blockingController,
                notificationController = notificationController,
                protectionServiceController = protectionServiceController,
                quickBlockRepository = quickBlockRepository,
                sessionReflectionPromptTracker = reflectionPromptTracker,
                sessionRepository = sessionRepository,
                settingsRepository = settingsRepository,
                userDataRepository = userDataRepository,
            )()

            assertEquals(
                listOf(
                    ProtectionOwner("session", OwnerType.SESSION),
                    ProtectionOwner("quick-block", OwnerType.QUICK_BLOCK),
                ),
                blockingController.stoppedOwners,
            )
            assertEquals(
                listOf(ProtectionOwner("session", OwnerType.SESSION)),
                notificationController.restoredOwners,
            )
            assertEquals(1, reflectionPromptTracker.clearCallCount)
            assertEquals(1, protectionServiceController.stopActiveProtectionCallCount)
            assertEquals(1, userDataRepository.clearAllDataCallCount)
            assertEquals(null, settingsRepository.settingsValue().userName)
        }

    private fun activeSession() =
        Session(
            id = "session",
            createdAt = 1,
            startedAtEpochMs = 2,
            startedAtElapsedRealtimeMs = 3,
            bootId = 1,
            zoneId = "UTC",
            plannedDurationMs = 60_000,
            endedAtEpochMs = null,
            actualDurationMs = null,
            status = SessionStatus.ACTIVE,
            goal = "Write",
            goalOutcome = null,
            distractionBucket = null,
            distractionCategories = emptyList(),
            quitReason = null,
            blockedApps = listOf("com.example.distraction"),
            notificationProtectionEnabled = true,
            priorInterruptionFilter = null,
            blockedAttemptCount = 0,
            integrityState = IntegrityState.PROTECTED,
            protectedDurationMs = 0,
            clockAnomaly = false,
        )

    private fun activeQuickBlock() =
        QuickBlock(
            id = "quick-block",
            startedAtEpochMs = 2,
            startedAtElapsedRealtimeMs = 3,
            bootId = 1,
            durationMs = 60_000,
            endsAtEpochMs = 60_002,
            blockedApps = listOf("com.example.other-distraction"),
            finalizedAtEpochMs = null,
        )
}
