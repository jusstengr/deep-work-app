package com.deepwork.app.data.local.db

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.deepwork.app.domain.model.DistractionBucket
import com.deepwork.app.domain.model.GoalOutcome
import com.deepwork.app.domain.model.IntegrityState
import com.deepwork.app.domain.model.SessionStatus

@Entity(
    tableName = "session",
    indices = [Index("startedAtEpochMs"), Index("status")],
)
data class SessionEntity(
    @PrimaryKey val id: String,
    val createdAt: Long,
    val startedAtEpochMs: Long,
    val startedAtElapsedRealtimeMs: Long,
    val bootId: Int?,
    val zoneId: String,
    val plannedDurationMs: Long,
    val endedAtEpochMs: Long?,
    val actualDurationMs: Long?,
    val status: SessionStatus,
    val goal: String,
    val goalOutcome: GoalOutcome?,
    val distractionBucket: DistractionBucket?,
    val distractionCategories: List<String>,
    val quitReason: String?,
    val blockedApps: List<String>,
    val notificationProtectionEnabled: Boolean,
    val priorInterruptionFilter: Int?,
    val blockedAttemptCount: Int,
    val integrityState: IntegrityState,
    val protectedDurationMs: Long,
    val clockAnomaly: Boolean,
    val reflectionSkipCount: Int = 0,
)
