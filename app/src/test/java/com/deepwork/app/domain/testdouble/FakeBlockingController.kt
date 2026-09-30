package com.deepwork.app.domain.testdouble

import com.deepwork.app.domain.model.BlockAttempt
import com.deepwork.app.domain.model.HealthReason
import com.deepwork.app.domain.model.HealthSnapshot
import com.deepwork.app.domain.model.Mechanism
import com.deepwork.app.domain.model.ProtectionHealth
import com.deepwork.app.domain.model.ProtectionOwner
import com.deepwork.app.domain.repository.BlockingController
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow

class FakeBlockingController : BlockingController {
    private val healthState =
        MutableStateFlow(
            HealthSnapshot(
                mechanism = Mechanism.APP_BLOCKING,
                health = ProtectionHealth.UNAVAILABLE,
                reason = HealthReason.ACCESSIBILITY_NOT_CONNECTED,
            ),
        )

    val startedOwners = mutableListOf<ProtectionOwner>()
    val stoppedOwners = mutableListOf<ProtectionOwner>()
    var onStartProtecting: ((ProtectionOwner) -> Unit)? = null
    var onStopProtecting: ((ProtectionOwner) -> Unit)? = null

    override suspend fun startProtecting(
        owner: ProtectionOwner,
        packages: Set<String>,
        endsAtElapsedMs: Long,
    ) {
        startedOwners += owner
        onStartProtecting?.invoke(owner)
        healthState.value =
            HealthSnapshot(
                mechanism = Mechanism.APP_BLOCKING,
                health = ProtectionHealth.ACTIVE,
                reason = HealthReason.OK,
            )
    }

    override suspend fun stopProtecting(owner: ProtectionOwner) {
        stoppedOwners += owner
        onStopProtecting?.invoke(owner)
        healthState.value =
            HealthSnapshot(
                mechanism = Mechanism.APP_BLOCKING,
                health = ProtectionHealth.UNAVAILABLE,
                reason = HealthReason.ACCESSIBILITY_NOT_CONNECTED,
            )
    }

    override val health: Flow<HealthSnapshot> = healthState
    override val attempts: Flow<BlockAttempt> = emptyFlow()
}
