package com.deepwork.app.domain.repository

import com.deepwork.app.domain.model.HealthSnapshot
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.StateFlow

interface PermissionStateObserver {
    val appBlockingHealth: StateFlow<HealthSnapshot>

    suspend fun refresh()

    fun startMonitoring(scope: CoroutineScope)

    fun stopMonitoring()
}
