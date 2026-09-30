package com.deepwork.app.domain.repository

import com.deepwork.app.domain.model.DiagnosticEvent
import kotlinx.coroutines.flow.Flow

interface DiagnosticEventRepository {
    fun observeEvents(): Flow<List<DiagnosticEvent>>

    suspend fun recordEvent(diagnosticEvent: DiagnosticEvent): Long
}
