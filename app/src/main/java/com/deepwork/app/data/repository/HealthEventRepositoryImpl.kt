package com.deepwork.app.data.repository

import com.deepwork.app.data.local.db.HealthEventDao
import com.deepwork.app.domain.model.HealthEvent
import com.deepwork.app.domain.model.ProtectionOwner
import com.deepwork.app.domain.repository.HealthEventRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HealthEventRepositoryImpl
    @Inject
    constructor(
        private val healthEventDao: HealthEventDao,
    ) : HealthEventRepository {
        override fun observeEvents(owner: ProtectionOwner): Flow<List<HealthEvent>> =
            healthEventDao.observeForOwner(owner.id, owner.type).map { healthEvents ->
                healthEvents.map { healthEvent -> healthEvent.toDomain() }
            }

        override suspend fun recordEvent(healthEvent: HealthEvent): Long = healthEventDao.insert(healthEvent.toEntity())
    }
