package com.deepwork.app.domain.protection

import com.deepwork.app.domain.model.AccessibilityProtectionState
import com.deepwork.app.domain.model.HealthReason
import com.deepwork.app.domain.model.ProtectionHealth
import org.junit.Assert.assertEquals
import org.junit.Test

class AccessibilityHealthEvaluatorTest {
    private val evaluator = AccessibilityHealthEvaluator()

    @Test
    fun `reports active when consent and accessibility connection are confirmed`() {
        val health = evaluator.evaluate(confirmedState())

        assertEquals(ProtectionHealth.ACTIVE, health.health)
        assertEquals(HealthReason.OK, health.reason)
    }

    @Test
    fun `does not mark blocking unavailable solely because AAPM is enabled`() {
        val health = evaluator.evaluate(confirmedState(advancedProtectionEnabled = true))

        assertEquals(ProtectionHealth.ACTIVE, health.health)
        assertEquals(HealthReason.OK, health.reason)
    }

    @Test
    fun `attributes a lost accessibility connection to AAPM when AAPM is enabled`() {
        val health =
            evaluator.evaluate(
                confirmedState(
                    accessibilityConnected = false,
                    advancedProtectionEnabled = true,
                ),
            )

        assertEquals(ProtectionHealth.UNAVAILABLE, health.health)
        assertEquals(HealthReason.ADVANCED_PROTECTION_ENABLED, health.reason)
    }

    @Test
    fun `reports missing consent before evaluating accessibility access`() {
        val health = evaluator.evaluate(confirmedState(consentAccepted = false))

        assertEquals(ProtectionHealth.UNAVAILABLE, health.health)
        assertEquals(HealthReason.CONSENT_MISSING, health.reason)
    }

    @Test
    fun `reports denied notifications when required visible protection cannot be posted`() {
        val health = evaluator.evaluate(confirmedState(postNotificationsGranted = false))

        assertEquals(ProtectionHealth.UNAVAILABLE, health.health)
        assertEquals(HealthReason.POST_NOTIFICATIONS_DENIED, health.reason)
    }

    private fun confirmedState(
        consentAccepted: Boolean = true,
        accessibilityEnabledInSettings: Boolean = true,
        accessibilityConnected: Boolean = true,
        postNotificationsGranted: Boolean = true,
        advancedProtectionEnabled: Boolean = false,
    ) = AccessibilityProtectionState(
        consentAccepted = consentAccepted,
        accessibilityEnabledInSettings = accessibilityEnabledInSettings,
        accessibilityConnected = accessibilityConnected,
        postNotificationsGranted = postNotificationsGranted,
        advancedProtectionEnabled = advancedProtectionEnabled,
    )
}
