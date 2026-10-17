package com.deepwork.app.domain.protection

import com.deepwork.app.domain.model.AccessibilityProtectionState
import com.deepwork.app.domain.model.HealthReason
import com.deepwork.app.domain.model.HealthSnapshot
import com.deepwork.app.domain.model.Mechanism
import com.deepwork.app.domain.model.ProtectionHealth

class AccessibilityHealthEvaluator {
    fun evaluate(state: AccessibilityProtectionState): HealthSnapshot =
        HealthSnapshot(
            mechanism = Mechanism.APP_BLOCKING,
            health = if (isAvailable(state)) ProtectionHealth.ACTIVE else ProtectionHealth.UNAVAILABLE,
            reason = reasonFor(state),
        )

    private fun isAvailable(state: AccessibilityProtectionState): Boolean =
        state.consentAccepted &&
            state.accessibilityEnabledInSettings &&
            state.accessibilityConnected &&
            state.postNotificationsGranted

    private fun reasonFor(state: AccessibilityProtectionState): HealthReason =
        when {
            !state.consentAccepted -> HealthReason.CONSENT_MISSING
            state.advancedProtectionEnabled &&
                (!state.accessibilityEnabledInSettings || !state.accessibilityConnected) ->
                HealthReason.ADVANCED_PROTECTION_ENABLED

            !state.accessibilityEnabledInSettings -> HealthReason.ACCESSIBILITY_DISABLED
            !state.accessibilityConnected -> HealthReason.ACCESSIBILITY_NOT_CONNECTED
            !state.postNotificationsGranted -> HealthReason.POST_NOTIFICATIONS_DENIED
            else -> HealthReason.OK
        }
}
