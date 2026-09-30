package com.deepwork.app.data.repository

import com.deepwork.app.data.local.db.QuickBlockEntity
import com.deepwork.app.domain.model.QuickBlock

fun QuickBlockEntity.toDomain(): QuickBlock =
    QuickBlock(
        id = id,
        startedAtEpochMs = startedAtEpochMs,
        startedAtElapsedRealtimeMs = startedAtElapsedRealtimeMs,
        bootId = bootId,
        durationMs = durationMs,
        endsAtEpochMs = endsAtEpochMs,
        blockedApps = blockedApps,
        finalizedAtEpochMs = finalizedAtEpochMs,
    )

fun QuickBlock.toEntity(): QuickBlockEntity =
    QuickBlockEntity(
        id = id,
        startedAtEpochMs = startedAtEpochMs,
        startedAtElapsedRealtimeMs = startedAtElapsedRealtimeMs,
        bootId = bootId,
        durationMs = durationMs,
        endsAtEpochMs = endsAtEpochMs,
        blockedApps = blockedApps,
        finalizedAtEpochMs = finalizedAtEpochMs,
    )
