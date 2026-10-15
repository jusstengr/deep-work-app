package com.deepwork.app.domain.testdouble

import com.deepwork.app.domain.model.DiagnosticEvent
import com.deepwork.app.domain.repository.DiagnosticEventRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeDiagnosticEventRepository : DiagnosticEventRepository {
    private val events = MutableStateFlow<List<DiagnosticEvent>>(emptyList())
    private var nextId = 1L

    override fun observeEvents(): Flow<List<DiagnosticEvent>> = events

    override suspend fun recordEvent(diagnosticEvent: DiagnosticEvent): Long {
        val persistedEvent =
            diagnosticEvent.copy(id = if (diagnosticEvent.id == 0L) nextId++ else diagnosticEvent.id)
        events.value = events.value + persistedEvent
        return persistedEvent.id
    }

    fun storedEvents(): List<DiagnosticEvent> = events.value
}
