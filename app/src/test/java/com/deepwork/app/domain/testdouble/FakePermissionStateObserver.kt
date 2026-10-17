package com.deepwork.app.domain.testdouble

import com.deepwork.app.domain.model.HealthReason
import com.deepwork.app.domain.model.HealthSnapshot
import com.deepwork.app.domain.model.Mechanism
import com.deepwork.app.domain.model.ProtectionHealth
import com.deepwork.app.domain.repository.PermissionStateObserver
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class FakePermissionStateObserver(
    initialHealth: HealthSnapshot =
        HealthSnapshot(
            mechanism = Mechanism.APP_BLOCKING,
            health = ProtectionHealth.ACTIVE,
            reason = HealthReason.OK,
        ),
) : PermissionStateObserver {
    private val healthState = MutableStateFlow(initialHealth)

    override val appBlockingHealth: StateFlow<HealthSnapshot> = healthState

    var refreshCount = 0
        private set

    var monitoring = false
        private set

    override suspend fun refresh() {
        refreshCount += 1
    }

    override fun startMonitoring(scope: CoroutineScope) {
        monitoring = true
    }

    override fun stopMonitoring() {
        monitoring = false
    }

    fun emit(health: HealthSnapshot) {
        healthState.value = health
    }
}
