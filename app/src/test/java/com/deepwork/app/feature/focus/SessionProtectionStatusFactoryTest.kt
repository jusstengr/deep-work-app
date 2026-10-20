package com.deepwork.app.feature.focus

import com.deepwork.app.core.ui.components.ProtectionIndicatorTone
import com.deepwork.app.domain.model.HealthReason
import com.deepwork.app.domain.model.HealthSnapshot
import com.deepwork.app.domain.model.Mechanism
import com.deepwork.app.domain.model.ProtectionHealth
import com.deepwork.app.domain.protection.SessionProtectionStateCalculator
import com.deepwork.app.domain.testdouble.testSession
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SessionProtectionStatusFactoryTest {
    private val factory = SessionProtectionStatusFactory(SessionProtectionStateCalculator())

    @Test
    fun reportsProtectedOnlyWhenEveryRequestedMechanismIsActive() {
        val status =
            factory.create(
                session = testSession(notificationProtectionEnabled = true),
                appBlockingHealth = appBlockingHealth(ProtectionHealth.ACTIVE, HealthReason.OK),
                notificationHealth = notificationHealth(ProtectionHealth.ACTIVE, HealthReason.OK),
            )

        assertEquals("PROTECTED", status.label)
        assertEquals(ProtectionIndicatorTone.PROTECTED, status.indicatorTone)
        assertNull(status.detail)
    }

    @Test
    fun reportsUnprotectedWhenNoSelectedMechanismIsActive() {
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

        assertEquals("UNPROTECTED", status.label)
        assertEquals(ProtectionIndicatorTone.UNPROTECTED, status.indicatorTone)
        assertEquals(
            "App blocking is unavailable because the Accessibility service is not connected.",
            status.detail,
        )
    }

    @Test
    fun reportsPartiallyProtectedWhenSomeSelectedMechanismsAreActive() {
        val status =
            factory.create(
                session = testSession(notificationProtectionEnabled = true),
                appBlockingHealth = appBlockingHealth(ProtectionHealth.ACTIVE, HealthReason.OK),
                notificationHealth = notificationHealth(ProtectionHealth.UNAVAILABLE, HealthReason.DND_ACCESS_MISSING),
            )

        assertEquals("PARTIALLY PROTECTED", status.label)
        assertEquals(ProtectionIndicatorTone.PARTIALLY_PROTECTED, status.indicatorTone)
        assertEquals(
            "Do Not Disturb is unavailable because Deep Work does not have access.",
            status.detail,
        )
    }

    @Test
    fun reportsUnprotectedWhenTheSessionHasNoSelectedMechanisms() {
        val status =
            factory.create(
                session = testSession(blockedApps = emptyList()),
                appBlockingHealth = appBlockingHealth(ProtectionHealth.ACTIVE, HealthReason.OK),
                notificationHealth = notificationHealth(ProtectionHealth.ACTIVE, HealthReason.OK),
            )

        assertEquals("UNPROTECTED", status.label)
        assertEquals(ProtectionIndicatorTone.UNPROTECTED, status.indicatorTone)
        assertEquals(
            "No app blocking or Do Not Disturb was selected for this session.",
            status.detail,
        )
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
