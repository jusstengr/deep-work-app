package com.deepwork.app.domain.protection

import com.deepwork.app.domain.model.HealthSnapshot
import com.deepwork.app.domain.model.ProtectionHealth
import com.deepwork.app.domain.model.Session
import com.deepwork.app.domain.model.SessionProtectionState
import javax.inject.Inject

class SessionProtectionStateCalculator
    @Inject
    constructor() {
        fun calculate(
            session: Session,
            appBlockingHealth: HealthSnapshot,
            notificationHealth: HealthSnapshot,
        ): SessionProtectionState {
            val selectedHealth =
                selectedHealthSnapshots(
                    session = session,
                    appBlockingHealth = appBlockingHealth,
                    notificationHealth = notificationHealth,
                )

            return when {
                selectedHealth.isEmpty() -> SessionProtectionState.NONE_SELECTED
                selectedHealth.all { it.health == ProtectionHealth.ACTIVE } -> SessionProtectionState.ACTIVE
                selectedHealth.any { it.health == ProtectionHealth.ACTIVE } -> SessionProtectionState.LIMITED
                else -> SessionProtectionState.UNAVAILABLE
            }
        }

        fun selectedHealthSnapshots(
            session: Session,
            appBlockingHealth: HealthSnapshot,
            notificationHealth: HealthSnapshot,
        ): List<HealthSnapshot> =
            buildList {
                if (session.blockedApps.isNotEmpty()) {
                    add(appBlockingHealth)
                }
                if (session.notificationProtectionEnabled) {
                    add(notificationHealth)
                }
            }
    }
