package com.deepwork.app.domain.repository

import com.deepwork.app.domain.model.HealthSnapshot
import com.deepwork.app.domain.model.ProtectionOwner
import kotlinx.coroutines.flow.Flow

interface NotificationController {
    suspend fun enable(owner: ProtectionOwner)

    suspend fun recheck(owner: ProtectionOwner)

    suspend fun restore(owner: ProtectionOwner)

    val health: Flow<HealthSnapshot>
}
