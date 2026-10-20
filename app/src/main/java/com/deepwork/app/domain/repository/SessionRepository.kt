package com.deepwork.app.domain.repository

import com.deepwork.app.domain.model.GoalOutcomeCount
import com.deepwork.app.domain.model.Session
import com.deepwork.app.domain.model.SessionStatus
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

interface SessionRepository {
    fun observeSession(id: String): Flow<Session?>

    fun observeLiveSession(): Flow<Session?>

    suspend fun getPendingReflectionPrompt(): Session?

    fun observeSessionsWithPriorInterruptionFilter(): Flow<List<Session>>

    fun observeSessionsInRange(
        startEpochMs: Long,
        endEpochMs: Long,
    ): Flow<List<Session>>

    suspend fun getSession(id: String): Session?

    suspend fun saveSession(session: Session)

    suspend fun incrementBlockedAttemptCount(id: String)

    suspend fun totalActualDurationMs(
        startEpochMs: Long,
        endEpochMs: Long,
        statuses: Set<SessionStatus>,
    ): Long

    suspend fun totalProtectedDurationMs(
        startEpochMs: Long,
        endEpochMs: Long,
    ): Long

    suspend fun totalBlockedAttemptCount(
        startEpochMs: Long,
        endEpochMs: Long,
    ): Long

    suspend fun averageActualDurationMs(
        startEpochMs: Long,
        endEpochMs: Long,
    ): Double?

    suspend fun goalOutcomeCounts(
        startEpochMs: Long,
        endEpochMs: Long,
    ): List<GoalOutcomeCount>

    suspend fun qualifyingSessionDates(
        startEpochMs: Long,
        endEpochMs: Long,
        statuses: Set<SessionStatus>,
    ): Set<LocalDate>
}
