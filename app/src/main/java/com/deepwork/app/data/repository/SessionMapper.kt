package com.deepwork.app.data.repository

import com.deepwork.app.data.local.db.SessionEntity
import com.deepwork.app.domain.model.Session

fun SessionEntity.toDomain(): Session =
    Session(
        id = id,
        createdAt = createdAt,
        startedAtEpochMs = startedAtEpochMs,
        startedAtElapsedRealtimeMs = startedAtElapsedRealtimeMs,
        bootId = bootId,
        zoneId = zoneId,
        plannedDurationMs = plannedDurationMs,
        endedAtEpochMs = endedAtEpochMs,
        actualDurationMs = actualDurationMs,
        status = status,
        goal = goal,
        goalOutcome = goalOutcome,
        distractionBucket = distractionBucket,
        distractionCategories = distractionCategories,
        quitReason = quitReason,
        blockedApps = blockedApps,
        notificationProtectionEnabled = notificationProtectionEnabled,
        priorInterruptionFilter = priorInterruptionFilter,
        blockedAttemptCount = blockedAttemptCount,
        integrityState = integrityState,
        protectedDurationMs = protectedDurationMs,
        clockAnomaly = clockAnomaly,
        reflectionSkipCount = reflectionSkipCount,
    )

fun Session.toEntity(): SessionEntity =
    SessionEntity(
        id = id,
        createdAt = createdAt,
        startedAtEpochMs = startedAtEpochMs,
        startedAtElapsedRealtimeMs = startedAtElapsedRealtimeMs,
        bootId = bootId,
        zoneId = zoneId,
        plannedDurationMs = plannedDurationMs,
        endedAtEpochMs = endedAtEpochMs,
        actualDurationMs = actualDurationMs,
        status = status,
        goal = goal,
        goalOutcome = goalOutcome,
        distractionBucket = distractionBucket,
        distractionCategories = distractionCategories,
        quitReason = quitReason,
        blockedApps = blockedApps,
        notificationProtectionEnabled = notificationProtectionEnabled,
        priorInterruptionFilter = priorInterruptionFilter,
        blockedAttemptCount = blockedAttemptCount,
        integrityState = integrityState,
        protectedDurationMs = protectedDurationMs,
        clockAnomaly = clockAnomaly,
        reflectionSkipCount = reflectionSkipCount,
    )
