package com.deepwork.app.data.repository

import com.deepwork.app.data.local.db.DiagnosticEventEntity
import com.deepwork.app.domain.model.DiagnosticEvent

fun DiagnosticEventEntity.toDomain(): DiagnosticEvent =
    DiagnosticEvent(
        id = id,
        timestampEpochMs = timestampEpochMs,
        eventType = eventType,
        detail = detail,
    )

fun DiagnosticEvent.toEntity(): DiagnosticEventEntity =
    DiagnosticEventEntity(
        id = id,
        timestampEpochMs = timestampEpochMs,
        eventType = eventType,
        detail = detail,
    )
