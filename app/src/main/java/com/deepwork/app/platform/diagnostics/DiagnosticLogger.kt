package com.deepwork.app.platform.diagnostics

import com.deepwork.app.core.time.Clock
import com.deepwork.app.domain.model.DiagnosticEvent
import com.deepwork.app.domain.repository.DiagnosticEventRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DiagnosticLogger
    @Inject
    constructor(
        private val diagnosticEventRepository: DiagnosticEventRepository,
        private val clock: Clock,
    ) {
        suspend fun log(
            eventType: String,
            detail: String? = null,
        ) {
            diagnosticEventRepository.recordEvent(
                DiagnosticEvent(
                    timestampEpochMs = clock.currentTimeMillis(),
                    eventType = eventType,
                    detail = detail,
                ),
            )
        }
    }
