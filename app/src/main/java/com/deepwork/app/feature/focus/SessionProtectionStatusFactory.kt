package com.deepwork.app.feature.focus

import com.deepwork.app.core.ui.components.ProtectionIndicatorTone
import com.deepwork.app.domain.model.HealthReason
import com.deepwork.app.domain.model.HealthSnapshot
import com.deepwork.app.domain.model.Mechanism
import com.deepwork.app.domain.model.ProtectionHealth
import com.deepwork.app.domain.model.Session
import com.deepwork.app.domain.model.SessionProtectionState
import com.deepwork.app.domain.protection.SessionProtectionStateCalculator
import javax.inject.Inject

class SessionProtectionStatusFactory
    @Inject
    constructor(
        private val sessionProtectionStateCalculator: SessionProtectionStateCalculator,
    ) {
        fun create(
            session: Session,
            appBlockingHealth: HealthSnapshot,
            notificationHealth: HealthSnapshot,
        ): SessionProtectionStatus {
            val selectedHealth =
                sessionProtectionStateCalculator.selectedHealthSnapshots(
                    session = session,
                    appBlockingHealth = appBlockingHealth,
                    notificationHealth = notificationHealth,
                )
            return when (
                sessionProtectionStateCalculator.calculate(
                    session = session,
                    appBlockingHealth = appBlockingHealth,
                    notificationHealth = notificationHealth,
                )
            ) {
                SessionProtectionState.NONE_SELECTED ->
                    SessionProtectionStatus(
                        label = "UNPROTECTED",
                        detail = "No app blocking or Do Not Disturb was selected for this session.",
                        indicatorTone = ProtectionIndicatorTone.UNPROTECTED,
                    )

                SessionProtectionState.ACTIVE ->
                    SessionProtectionStatus(
                        label = "PROTECTED",
                        detail = null,
                        indicatorTone = ProtectionIndicatorTone.PROTECTED,
                    )

                SessionProtectionState.LIMITED ->
                    SessionProtectionStatus(
                        label = "PARTIALLY PROTECTED",
                        detail = unavailableProtectionDetail(selectedHealth),
                        indicatorTone = ProtectionIndicatorTone.PARTIALLY_PROTECTED,
                    )

                SessionProtectionState.UNAVAILABLE ->
                    SessionProtectionStatus(
                        label = "UNPROTECTED",
                        detail = unavailableProtectionDetail(selectedHealth),
                        indicatorTone = ProtectionIndicatorTone.UNPROTECTED,
                    )
            }
        }

        private fun unavailableProtectionDetail(selectedHealth: List<HealthSnapshot>): String =
            selectedHealth
                .filter { it.health != ProtectionHealth.ACTIVE }
                .map(::detailFor)
                .distinct()
                .joinToString(separator = "\n")

        private fun detailFor(snapshot: HealthSnapshot): String =
            when (snapshot.reason) {
                HealthReason.ACCESSIBILITY_DISABLED ->
                    "App blocking is unavailable because Accessibility access is off."

                HealthReason.ACCESSIBILITY_NOT_CONNECTED ->
                    "App blocking is unavailable because the Accessibility service is not connected."

                HealthReason.CONSENT_MISSING ->
                    "App blocking is unavailable because Accessibility access has not been granted."

                HealthReason.ADVANCED_PROTECTION_ENABLED ->
                    "App blocking is unavailable while Android Advanced Protection is on."

                HealthReason.DND_ACCESS_MISSING ->
                    "Do Not Disturb is unavailable because Deep Work does not have access."

                HealthReason.DND_FILTER_CHANGED_BY_USER ->
                    "Do Not Disturb was changed outside Deep Work."

                HealthReason.FOREGROUND_SERVICE_NOT_RUNNING ->
                    "Protection is not currently confirmed because the session service is not running."

                HealthReason.POST_NOTIFICATIONS_DENIED ->
                    "Deep Work cannot show its session notification because notifications are off."

                HealthReason.PROCESS_RESTARTED ->
                    "Deep Work restarted and protection is being checked."

                HealthReason.OK ->
                    if (snapshot.mechanism == Mechanism.APP_BLOCKING) {
                        "App blocking is not currently confirmed."
                    } else {
                        "Do Not Disturb is not currently confirmed."
                    }
            }
    }
