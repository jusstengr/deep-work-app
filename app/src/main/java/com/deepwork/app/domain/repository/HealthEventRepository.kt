package com.deepwork.app.domain.repository

import com.deepwork.app.domain.model.HealthEvent
import com.deepwork.app.domain.model.ProtectionOwner
import kotlinx.coroutines.flow.Flow

interface HealthEventRepository {
    fun observeEvents(owner: ProtectionOwner): Flow<List<HealthEvent>>

    suspend fun recordEvent(healthEvent: HealthEvent): Long
}
