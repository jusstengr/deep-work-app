package com.deepwork.app.platform.notification

import android.app.NotificationManager
import com.deepwork.app.domain.model.HealthReason
import com.deepwork.app.domain.model.OwnerType
import com.deepwork.app.domain.model.ProtectionHealth
import com.deepwork.app.domain.model.ProtectionOwner
import com.deepwork.app.domain.testdouble.FakeClock
import com.deepwork.app.domain.testdouble.FakeDiagnosticEventRepository
import com.deepwork.app.domain.testdouble.FakeSessionRepository
import com.deepwork.app.domain.testdouble.testSession
import com.deepwork.app.platform.diagnostics.DiagnosticLogger
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DndNotificationControllerTest {
    @Test
    fun `enable persists the prior filter then activates priority DND`() =
        runBlocking {
            val fixture = fixture()
            fixture.sessionRepository.saveSession(testSession(notificationProtectionEnabled = true))

            fixture.controller.enable(OWNER)

            assertEquals(1, fixture.gateway.priorityActivationCount)
            assertEquals(
                NotificationManager.INTERRUPTION_FILTER_PRIORITY,
                fixture.gateway.interruptionFilter,
            )
            assertEquals(
                NotificationManager.INTERRUPTION_FILTER_ALL,
                fixture.sessionRepository.storedSession(OWNER.id)?.priorInterruptionFilter,
            )
            assertEquals(
                ProtectionHealth.ACTIVE,
                fixture.controller.health
                    .first()
                    .health,
            )
        }

    @Test
    fun `enable without policy access leaves DND unchanged and reports unavailable`() =
        runBlocking {
            val fixture = fixture(policyAccessGranted = false)
            fixture.sessionRepository.saveSession(testSession(notificationProtectionEnabled = true))

            fixture.controller.enable(OWNER)

            assertEquals(0, fixture.gateway.priorityActivationCount)
            assertNull(
                fixture.sessionRepository.storedSession(OWNER.id)?.priorInterruptionFilter,
            )
            assertEquals(
                ProtectionHealth.UNAVAILABLE,
                fixture.controller.health
                    .first()
                    .health,
            )
            assertEquals(
                HealthReason.DND_ACCESS_MISSING,
                fixture.controller.health
                    .first()
                    .reason,
            )
        }

    @Test
    fun `restore returns to the saved prior filter when priority is still active`() =
        runBlocking {
            val fixture = fixture()
            fixture.sessionRepository.saveSession(testSession(notificationProtectionEnabled = true))
            fixture.controller.enable(OWNER)

            fixture.controller.restore(OWNER)

            assertEquals(
                NotificationManager.INTERRUPTION_FILTER_ALL,
                fixture.gateway.interruptionFilter,
            )
            assertEquals(
                listOf(NotificationManager.INTERRUPTION_FILTER_ALL),
                fixture.gateway.restoredFilters,
            )
            assertNull(fixture.sessionRepository.storedSession(OWNER.id)?.priorInterruptionFilter)
        }

    @Test
    fun `restore respects a DND filter changed by the user`() =
        runBlocking {
            val fixture = fixture()
            fixture.sessionRepository.saveSession(testSession(notificationProtectionEnabled = true))
            fixture.controller.enable(OWNER)
            fixture.gateway.interruptionFilter = NotificationManager.INTERRUPTION_FILTER_ALARMS

            fixture.controller.restore(OWNER)

            assertEquals(
                NotificationManager.INTERRUPTION_FILTER_ALARMS,
                fixture.gateway.interruptionFilter,
            )
            assertTrue(fixture.gateway.restoredFilters.isEmpty())
            assertNull(
                fixture.sessionRepository.storedSession(OWNER.id)?.priorInterruptionFilter,
            )
            assertEquals(
                ProtectionHealth.DEGRADED,
                fixture.controller.health
                    .first()
                    .health,
            )
            assertEquals(
                HealthReason.DND_FILTER_CHANGED_BY_USER,
                fixture.controller.health
                    .first()
                    .reason,
            )
            assertEquals(
                "DND_FILTER_CHANGED_BY_USER",
                fixture.diagnosticEventRepository
                    .storedEvents()
                    .single()
                    .eventType,
            )
        }

    @Test
    fun `recheck reports degraded when the user turns off our priority filter`() =
        runBlocking {
            val fixture = fixture()
            fixture.sessionRepository.saveSession(testSession(notificationProtectionEnabled = true))
            fixture.controller.enable(OWNER)
            fixture.gateway.interruptionFilter = NotificationManager.INTERRUPTION_FILTER_ALL

            fixture.controller.recheck(OWNER)

            assertEquals(
                ProtectionHealth.DEGRADED,
                fixture.controller.health
                    .first()
                    .health,
            )
            assertEquals(
                HealthReason.DND_FILTER_CHANGED_BY_USER,
                fixture.controller.health
                    .first()
                    .reason,
            )
        }

    @Test
    fun `quick blocks do not change the notification interruption filter`() =
        runBlocking {
            val fixture = fixture()

            fixture.controller.enable(ProtectionOwner("quick-block", OwnerType.QUICK_BLOCK))

            assertEquals(0, fixture.gateway.priorityActivationCount)
            assertEquals(
                NotificationManager.INTERRUPTION_FILTER_ALL,
                fixture.gateway.interruptionFilter,
            )
        }

    private fun fixture(policyAccessGranted: Boolean = true): Fixture {
        val clock = FakeClock()
        val sessionRepository = FakeSessionRepository()
        val diagnosticEventRepository = FakeDiagnosticEventRepository()
        val gateway =
            FakeDndInterruptionFilterGateway().apply {
                this.policyAccessGranted = policyAccessGranted
            }
        return Fixture(
            controller =
                DndNotificationController(
                    dndInterruptionFilterGateway = gateway,
                    sessionRepository = sessionRepository,
                    diagnosticLogger = DiagnosticLogger(diagnosticEventRepository, clock),
                ),
            sessionRepository = sessionRepository,
            diagnosticEventRepository = diagnosticEventRepository,
            gateway = gateway,
        )
    }

    private data class Fixture(
        val controller: DndNotificationController,
        val sessionRepository: FakeSessionRepository,
        val diagnosticEventRepository: FakeDiagnosticEventRepository,
        val gateway: FakeDndInterruptionFilterGateway,
    )

    private companion object {
        val OWNER = ProtectionOwner("session-1", OwnerType.SESSION)
    }
}
