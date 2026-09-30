package com.deepwork.app.domain.usecase

import com.deepwork.app.domain.model.HealthReason
import com.deepwork.app.domain.model.Mechanism
import com.deepwork.app.domain.repository.PermissionChecker
import com.deepwork.app.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.first

class ProtectionPreconditionEvaluator(
    private val permissionChecker: PermissionChecker,
    private val settingsRepository: SettingsRepository,
) {
    suspend fun evaluate(
        appBlockingRequested: Boolean,
        notificationProtectionRequested: Boolean,
    ): List<ProtectionPrecondition> =
        buildList {
            if (appBlockingRequested) {
                appBlockingFailure()?.let { reason ->
                    add(
                        ProtectionPrecondition(
                            mechanism = Mechanism.APP_BLOCKING,
                            reason = reason,
                        ),
                    )
                }
            }
            if (notificationProtectionRequested) {
                notificationProtectionFailure()?.let { reason ->
                    add(
                        ProtectionPrecondition(
                            mechanism = Mechanism.NOTIFICATION,
                            reason = reason,
                        ),
                    )
                }
            }
        }

    private suspend fun appBlockingFailure(): HealthReason? =
        when {
            permissionChecker.advancedProtectionEnabled() ->
                HealthReason.ADVANCED_PROTECTION_ENABLED

            settingsRepository.settings.first().accessibilityConsentAt == null ->
                HealthReason.CONSENT_MISSING

            !permissionChecker.accessibilityEnabledInSettings() ->
                HealthReason.ACCESSIBILITY_DISABLED

            !permissionChecker.accessibilityConnected() ->
                HealthReason.ACCESSIBILITY_NOT_CONNECTED

            !permissionChecker.postNotificationsGranted() ->
                HealthReason.POST_NOTIFICATIONS_DENIED

            else -> null
        }

    private fun notificationProtectionFailure(): HealthReason? =
        when {
            !permissionChecker.dndAccessGranted() -> HealthReason.DND_ACCESS_MISSING
            !permissionChecker.postNotificationsGranted() -> HealthReason.POST_NOTIFICATIONS_DENIED
            else -> null
        }
}
