package com.deepwork.app.feature.focus

import com.deepwork.app.domain.model.HealthSnapshot
import com.deepwork.app.domain.model.ProtectionHealth
import com.deepwork.app.domain.model.Session
import javax.inject.Inject

class SessionProtectionStatusFactory
    @Inject
    constructor() {
        fun create(
            session: Session,
            appBlockingHealth: HealthSnapshot,
            notificationHealth: HealthSnapshot,
        ): SessionProtectionStatus {
            val requiredHealth =
                buildList {
                    if (session.blockedApps.isNotEmpty()) {
                        add(appBlockingHealth.health)
                    }
                    if (session.notificationProtectionEnabled) {
                        add(notificationHealth.health)
                    }
                }

            return when {
                requiredHealth.isEmpty() ->
                    SessionProtectionStatus(
                        label = "NO PROTECTION SELECTED",
                        detail = "This session is running without app or notification protection.",
                        isActive = false,
                    )

                requiredHealth.all { it == ProtectionHealth.ACTIVE } ->
                    SessionProtectionStatus(
                        label = "PROTECTION ACTIVE",
                        detail = "Your selected focus support is currently available.",
                        isActive = true,
                    )

                requiredHealth.any { it == ProtectionHealth.UNAVAILABLE } ->
                    SessionProtectionStatus(
                        label = "PROTECTION UNAVAILABLE",
                        detail = "The session continues, but protection is not currently confirmed.",
                        isActive = false,
                    )

                else ->
                    SessionProtectionStatus(
                        label = "PROTECTION LIMITED",
                        detail = "The session continues, but protection is not fully confirmed.",
                        isActive = false,
                    )
            }
        }
    }
