package com.deepwork.app.feature.focus

import com.deepwork.app.domain.model.HealthReason
import com.deepwork.app.domain.model.HealthSnapshot
import com.deepwork.app.domain.model.Mechanism
import com.deepwork.app.domain.model.ProtectionHealth
import com.deepwork.app.domain.testdouble.testSession
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SessionProtectionStatusFactoryTest {
    private val factory = SessionProtectionStatusFactory()

    @Test
    fun reportsActiveOnlyWhenEveryRequestedMechanismIsActive() {
        val status =
            factory.create(
                session = testSession(notificationProtectionEnabled = true),
                appBlockingHealth = appBlockingHealth(ProtectionHealth.ACTIVE, HealthReason.OK),
                notificationHealth = notificationHealth(ProtectionHealth.ACTIVE, HealthReason.OK),
            )

        assertEquals("PROTECTION ACTIVE", status.label)
        assertTrue(status.isActive)
    }

    @Test
    fun reportsUnavailableWhenARequestedMechanismIsUnavailable() {
        val status =
            factory.create(
                session = testSession(),
                appBlockingHealth =
                    appBlockingHealth(
                        ProtectionHealth.UNAVAILABLE,
                        HealthReason.ACCESSIBILITY_NOT_CONNECTED,
                    ),
                notificationHealth = notificationHealth(ProtectionHealth.ACTIVE, HealthReason.OK),
            )

        assertEquals("PROTECTION UNAVAILABLE", status.label)
        assertFalse(status.isActive)
    }

    @Test
    fun reportsNoProtectionWhenTheSessionHasNoSelectedMechanisms() {
        val status =
            factory.create(
                session = testSession(blockedApps = emptyList()),
                appBlockingHealth = appBlockingHealth(ProtectionHealth.ACTIVE, HealthReason.OK),
                notificationHealth = notificationHealth(ProtectionHealth.ACTIVE, HealthReason.OK),
            )

        assertEquals("NO PROTECTION SELECTED", status.label)
        assertFalse(status.isActive)
    }

    private fun appBlockingHealth(
        health: ProtectionHealth,
        reason: HealthReason,
    ): HealthSnapshot = HealthSnapshot(Mechanism.APP_BLOCKING, health, reason)

    private fun notificationHealth(
        health: ProtectionHealth,
        reason: HealthReason,
    ): HealthSnapshot = HealthSnapshot(Mechanism.NOTIFICATION, health, reason)
}
