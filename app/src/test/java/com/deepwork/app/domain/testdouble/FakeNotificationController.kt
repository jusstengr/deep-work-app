package com.deepwork.app.domain.testdouble

import com.deepwork.app.domain.model.HealthReason
import com.deepwork.app.domain.model.HealthSnapshot
import com.deepwork.app.domain.model.Mechanism
import com.deepwork.app.domain.model.ProtectionHealth
import com.deepwork.app.domain.model.ProtectionOwner
import com.deepwork.app.domain.repository.NotificationController
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeNotificationController : NotificationController {
    private val healthState =
        MutableStateFlow(
            HealthSnapshot(
                mechanism = Mechanism.NOTIFICATION,
                health = ProtectionHealth.UNAVAILABLE,
                reason = HealthReason.DND_ACCESS_MISSING,
            ),
        )

    val enabledOwners = mutableListOf<ProtectionOwner>()
    val restoredOwners = mutableListOf<ProtectionOwner>()

    override suspend fun enable(owner: ProtectionOwner) {
        enabledOwners += owner
        healthState.value =
            HealthSnapshot(
                mechanism = Mechanism.NOTIFICATION,
                health = ProtectionHealth.ACTIVE,
                reason = HealthReason.OK,
            )
    }

    override suspend fun recheck(owner: ProtectionOwner) = Unit

    override suspend fun restore(owner: ProtectionOwner) {
        restoredOwners += owner
        healthState.value =
            HealthSnapshot(
                mechanism = Mechanism.NOTIFICATION,
                health = ProtectionHealth.UNAVAILABLE,
                reason = HealthReason.DND_ACCESS_MISSING,
            )
    }

    override val health: Flow<HealthSnapshot> = healthState
}
