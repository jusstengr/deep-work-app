package com.deepwork.app.platform.service

import com.deepwork.app.domain.model.HealthEvent
import com.deepwork.app.domain.model.HealthReason
import com.deepwork.app.domain.model.Mechanism
import com.deepwork.app.domain.model.OwnerType
import com.deepwork.app.domain.model.ProtectionHealth
import com.deepwork.app.domain.model.ProtectionOwner
import com.deepwork.app.domain.model.SessionStatus
import com.deepwork.app.domain.testdouble.FakeBlockingController
import com.deepwork.app.domain.testdouble.FakeClock
import com.deepwork.app.domain.testdouble.FakeDiagnosticEventRepository
import com.deepwork.app.domain.testdouble.FakeHealthEventRepository
import com.deepwork.app.domain.testdouble.FakeNotificationController
import com.deepwork.app.domain.testdouble.FakePermissionStateObserver
import com.deepwork.app.domain.testdouble.FakeQuickBlockRepository
import com.deepwork.app.domain.testdouble.FakeSessionRepository
import com.deepwork.app.domain.testdouble.testSession
import com.deepwork.app.platform.boot.FakeBootIdProvider
import com.deepwork.app.platform.diagnostics.DiagnosticLogger
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ProtectionCoordinatorTest {
    @Test
    fun `reconcile resumes a live same-boot session and records active blocking health`() =
        runBlocking {
            val fixture = fixture()
            fixture.sessionRepository.saveSession(testSession())

            val result = fixture.coordinator.reconcile()

            assertTrue(result.hasLiveProtection)
            assertEquals(1, fixture.blockingController.startedOwners.size)
            val events = fixture.healthEventRepository.observeEvents(SESSION_OWNER).first()
            assertEquals(ProtectionHealth.ACTIVE, events.single().health)
            assertEquals(HealthReason.OK, events.single().reason)
        }

    @Test
    fun `reconcile finalizes an overdue session and posts its completion notification`() =
        runBlocking {
            val fixture = fixture()
            val session = testSession(plannedDurationMs = 1_000)
            fixture.reflectionPromptTracker.trackSession(session.id)
            fixture.sessionRepository.saveSession(session)
            fixture.healthEventRepository.recordEvent(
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
            fixture.clock.advanceBy(1_000)

            val result = fixture.coordinator.reconcile()

            assertFalse(result.hasLiveProtection)
            val finalizedSession = fixture.sessionRepository.storedSession(session.id)
            assertEquals(SessionStatus.COMPLETED, finalizedSession?.status)
            assertEquals(1_000L, finalizedSession?.protectedDurationMs)
            assertEquals(1, fixture.blockingController.stoppedOwners.size)
            assertEquals(listOf(session.id), fixture.completionNotifier.completedSessions.map { value -> value.id })
            assertEquals(session.id, fixture.reflectionPromptTracker.pendingSessionId.value)
        }

    @Test
    fun `reconcile finalizes expired Quick Blocks`() =
        runBlocking {
            val fixture = fixture()
            val quickBlock =
                com.deepwork.app.domain.model.QuickBlock(
                    id = "quick-block-1",
                    startedAtEpochMs = 1_000,
                    startedAtElapsedRealtimeMs = 500,
                    bootId = 1,
                    durationMs = 1_000,
                    endsAtEpochMs = 2_000,
                    blockedApps = listOf("com.example.distraction"),
                    finalizedAtEpochMs = null,
                )
            fixture.quickBlockRepository.saveQuickBlock(quickBlock)
            fixture.clock.advanceBy(1_000)

            val result = fixture.coordinator.reconcile()

            assertFalse(result.hasLiveProtection)
            assertNotNull(fixture.quickBlockRepository.storedQuickBlock(quickBlock.id)?.finalizedAtEpochMs)
            assertEquals(1, fixture.blockingController.stoppedOwners.size)
        }

    @Test
    fun `reconcile protects every live Quick Block independently`() =
        runBlocking {
            val fixture = fixture()
            val firstQuickBlock =
                quickBlock(
                    id = "quick-block-first",
                    durationMs = 1_000,
                    endsAtEpochMs = 2_000,
                    blockedApp = "com.example.first",
                )
            val secondQuickBlock =
                quickBlock(
                    id = "quick-block-second",
                    durationMs = 2_000,
                    endsAtEpochMs = 3_000,
                    blockedApp = "com.example.second",
                )
            fixture.quickBlockRepository.saveQuickBlock(firstQuickBlock)
            fixture.quickBlockRepository.saveQuickBlock(secondQuickBlock)

            val result = fixture.coordinator.reconcile()

            assertTrue(result.hasLiveProtection)
            assertEquals(
                setOf(firstQuickBlock.id, secondQuickBlock.id),
                fixture.blockingController.startedOwners
                    .map(ProtectionOwner::id)
                    .toSet(),
            )
            assertTrue(fixture.blockingController.stoppedOwners.isEmpty())
        }

    @Test
    fun `reconcile keeps a session alive when the user continued without protection`() =
        runBlocking {
            val fixture = fixture()
            fixture.sessionRepository.saveSession(
                testSession(
                    blockedApps = emptyList(),
                    notificationProtectionEnabled = false,
                ),
            )

            val result = fixture.coordinator.reconcile()

            assertFalse(result.hasLiveProtection)
            assertTrue(result.hasLiveSession)
        }

    @Test
    fun `reconcile restores a stale DND filter from a finalized session`() =
        runBlocking {
            val fixture = fixture()
            val session =
                testSession(
                    status = SessionStatus.COMPLETED,
                    notificationProtectionEnabled = true,
                ).copy(priorInterruptionFilter = 1)
            fixture.sessionRepository.saveSession(session)

            fixture.coordinator.reconcile()

            assertEquals(listOf(SESSION_OWNER), fixture.notificationController.restoredOwners)
        }

    private fun fixture(): Fixture {
        val clock = FakeClock(epochMs = 1_000, elapsedRealtimeMs = 500)
        val healthEventRepository = FakeHealthEventRepository()
        val diagnosticEventRepository = FakeDiagnosticEventRepository()
        val completionNotifier = FakeSessionCompletionNotifier()
        val reflectionPromptTracker = InMemorySessionReflectionPromptTracker()
        val sessionRepository = FakeSessionRepository()
        val quickBlockRepository = FakeQuickBlockRepository()
        val blockingController = FakeBlockingController()
        val notificationController = FakeNotificationController()
        val permissionStateObserver = FakePermissionStateObserver()
        return Fixture(
            coordinator =
                ProtectionCoordinator(
                    sessionRepository = sessionRepository,
                    quickBlockRepository = quickBlockRepository,
                    healthEventRepository = healthEventRepository,
                    blockingController = blockingController,
                    notificationController = notificationController,
                    permissionStateObserver = permissionStateObserver,
                    sessionCompletionNotifier = completionNotifier,
                    sessionReflectionPromptTracker = reflectionPromptTracker,
                    bootIdProvider = FakeBootIdProvider(),
                    diagnosticLogger = DiagnosticLogger(diagnosticEventRepository, clock),
                    clock = clock,
                ),
            sessionRepository = sessionRepository,
            quickBlockRepository = quickBlockRepository,
            healthEventRepository = healthEventRepository,
            blockingController = blockingController,
            notificationController = notificationController,
            completionNotifier = completionNotifier,
            reflectionPromptTracker = reflectionPromptTracker,
            clock = clock,
        )
    }

    private data class Fixture(
        val coordinator: ProtectionCoordinator,
        val sessionRepository: FakeSessionRepository,
        val quickBlockRepository: FakeQuickBlockRepository,
        val healthEventRepository: FakeHealthEventRepository,
        val blockingController: FakeBlockingController,
        val notificationController: FakeNotificationController,
        val completionNotifier: FakeSessionCompletionNotifier,
        val reflectionPromptTracker: InMemorySessionReflectionPromptTracker,
        val clock: FakeClock,
    )

    private companion object {
        val SESSION_OWNER = ProtectionOwner("session-1", OwnerType.SESSION)

        fun quickBlock(
            id: String,
            durationMs: Long,
            endsAtEpochMs: Long,
            blockedApp: String,
        ) = com.deepwork.app.domain.model.QuickBlock(
            id = id,
            startedAtEpochMs = 1_000,
            startedAtElapsedRealtimeMs = 500,
            bootId = 1,
            durationMs = durationMs,
            endsAtEpochMs = endsAtEpochMs,
            blockedApps = listOf(blockedApp),
            finalizedAtEpochMs = null,
        )
    }
}
