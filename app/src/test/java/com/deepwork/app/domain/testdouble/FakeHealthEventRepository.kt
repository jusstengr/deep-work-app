package com.deepwork.app.domain.testdouble

import com.deepwork.app.domain.model.HealthEvent
import com.deepwork.app.domain.model.ProtectionOwner
import com.deepwork.app.domain.repository.HealthEventRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class FakeHealthEventRepository : HealthEventRepository {
    private val events = MutableStateFlow<List<HealthEvent>>(emptyList())
    private var nextId = 1L

    override fun observeEvents(owner: ProtectionOwner): Flow<List<HealthEvent>> =
        events.map { values ->
            values.filter { event -> event.ownerId == owner.id && event.ownerType == owner.type }
        }

    override suspend fun recordEvent(healthEvent: HealthEvent): Long {
        val persistedEvent = healthEvent.copy(id = if (healthEvent.id == 0L) nextId++ else healthEvent.id)
        events.value = events.value + persistedEvent
        return persistedEvent.id
    }
}
