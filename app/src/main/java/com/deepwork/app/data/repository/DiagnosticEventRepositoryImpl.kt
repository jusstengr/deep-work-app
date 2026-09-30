package com.deepwork.app.data.repository

import com.deepwork.app.data.local.db.DiagnosticEventDao
import com.deepwork.app.domain.model.DiagnosticEvent
import com.deepwork.app.domain.repository.DiagnosticEventRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DiagnosticEventRepositoryImpl
    @Inject
    constructor(
        private val diagnosticEventDao: DiagnosticEventDao,
    ) : DiagnosticEventRepository {
        override fun observeEvents(): Flow<List<DiagnosticEvent>> =
            diagnosticEventDao.observeAll().map { diagnosticEvents ->
                diagnosticEvents.map { diagnosticEvent -> diagnosticEvent.toDomain() }
            }

        override suspend fun recordEvent(diagnosticEvent: DiagnosticEvent): Long =
            diagnosticEventDao.insertAndTrim(
                diagnosticEvent = diagnosticEvent.toEntity(),
                oldestRetainedEpochMs = diagnosticEvent.timestampEpochMs - RETENTION_DURATION_MS,
                maxEventCount = MAX_EVENT_COUNT,
            )

        private companion object {
            const val MAX_EVENT_COUNT = 5_000
            const val RETENTION_DURATION_MS = 7 * 24 * 60 * 60 * 1_000L
        }
    }
