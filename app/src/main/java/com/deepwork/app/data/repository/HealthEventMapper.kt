package com.deepwork.app.data.repository

import com.deepwork.app.data.local.db.HealthEventEntity
import com.deepwork.app.domain.model.HealthEvent

fun HealthEventEntity.toDomain(): HealthEvent =
    HealthEvent(
        id = id,
        ownerId = ownerId,
        ownerType = ownerType,
        mechanism = mechanism,
        health = health,
        reason = reason,
        timestampEpochMs = timestampEpochMs,
        elapsedRealtimeMs = elapsedRealtimeMs,
    )

fun HealthEvent.toEntity(): HealthEventEntity =
    HealthEventEntity(
        id = id,
        ownerId = ownerId,
        ownerType = ownerType,
        mechanism = mechanism,
        health = health,
        reason = reason,
        timestampEpochMs = timestampEpochMs,
        elapsedRealtimeMs = elapsedRealtimeMs,
    )
