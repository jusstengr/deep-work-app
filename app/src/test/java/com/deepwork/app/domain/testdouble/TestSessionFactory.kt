package com.deepwork.app.domain.testdouble

import com.deepwork.app.domain.model.IntegrityState
import com.deepwork.app.domain.model.Session
import com.deepwork.app.domain.model.SessionStatus

fun testSession(
    id: String = "session-1",
    startedAtEpochMs: Long = 1_000,
    startedAtElapsedRealtimeMs: Long = 500,
    bootId: Int? = 1,
    plannedDurationMs: Long = 10_000,
    status: SessionStatus = SessionStatus.ACTIVE,
    blockedApps: List<String> = listOf("com.example.distraction"),
    notificationProtectionEnabled: Boolean = false,
): Session =
    Session(
        id = id,
        createdAt = startedAtEpochMs,
        startedAtEpochMs = startedAtEpochMs,
        startedAtElapsedRealtimeMs = startedAtElapsedRealtimeMs,
        bootId = bootId,
        zoneId = "UTC",
        plannedDurationMs = plannedDurationMs,
        endedAtEpochMs = null,
        actualDurationMs = null,
        status = status,
        goal = "Finish the work",
        goalOutcome = null,
        distractionBucket = null,
        distractionCategories = emptyList(),
        quitReason = null,
        blockedApps = blockedApps,
        notificationProtectionEnabled = notificationProtectionEnabled,
        priorInterruptionFilter = null,
        blockedAttemptCount = 0,
        integrityState = IntegrityState.PROTECTION_UNAVAILABLE,
        protectedDurationMs = 0,
        clockAnomaly = false,
    )
