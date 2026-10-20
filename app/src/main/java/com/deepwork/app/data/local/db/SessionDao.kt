package com.deepwork.app.data.local.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SessionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(session: SessionEntity)

    @Query("SELECT * FROM session WHERE id = :id")
    suspend fun getById(id: String): SessionEntity?

    @Query("SELECT * FROM session WHERE id = :id")
    fun observeById(id: String): Flow<SessionEntity?>

    @Query(
        "SELECT * FROM session " +
            "WHERE status IN ('ACTIVE', 'INTERRUPTED') " +
            "ORDER BY startedAtEpochMs DESC LIMIT 1",
    )
    fun observeLiveSession(): Flow<SessionEntity?>

    @Query(
        "SELECT * FROM session " +
            "WHERE status IN ('COMPLETED', 'QUIT', 'INTERRUPTED_RECOVERED') " +
            "AND goalOutcome IS NULL AND reflectionSkipCount = 1 " +
            "ORDER BY endedAtEpochMs DESC LIMIT 1",
    )
    suspend fun getPendingReflectionPrompt(): SessionEntity?

    @Query(
        "SELECT * FROM session WHERE priorInterruptionFilter IS NOT NULL " +
            "ORDER BY startedAtEpochMs DESC",
    )
    fun observeWithPriorInterruptionFilter(): Flow<List<SessionEntity>>

    @Query("UPDATE session SET blockedAttemptCount = blockedAttemptCount + 1 WHERE id = :id")
    suspend fun incrementBlockedAttemptCount(id: String)

    @Query(
        "SELECT * FROM session " +
            "WHERE startedAtEpochMs >= :startEpochMs AND startedAtEpochMs < :endEpochMs " +
            "ORDER BY startedAtEpochMs DESC",
    )
    fun observeInRange(
        startEpochMs: Long,
        endEpochMs: Long,
    ): Flow<List<SessionEntity>>

    @Query(
        "SELECT COALESCE(SUM(actualDurationMs), 0) FROM session " +
            "WHERE startedAtEpochMs >= :startEpochMs AND startedAtEpochMs < :endEpochMs " +
            "AND status IN (:statuses)",
    )
    suspend fun totalActualDurationMs(
        startEpochMs: Long,
        endEpochMs: Long,
        statuses: List<String>,
    ): Long

    @Query(
        "SELECT COALESCE(SUM(protectedDurationMs), 0) FROM session " +
            "WHERE startedAtEpochMs >= :startEpochMs AND startedAtEpochMs < :endEpochMs",
    )
    suspend fun totalProtectedDurationMs(
        startEpochMs: Long,
        endEpochMs: Long,
    ): Long

    @Query(
        "SELECT COALESCE(SUM(blockedAttemptCount), 0) FROM session " +
            "WHERE startedAtEpochMs >= :startEpochMs AND startedAtEpochMs < :endEpochMs",
    )
    suspend fun totalBlockedAttemptCount(
        startEpochMs: Long,
        endEpochMs: Long,
    ): Long

    @Query(
        "SELECT AVG(actualDurationMs) FROM session " +
            "WHERE startedAtEpochMs >= :startEpochMs AND startedAtEpochMs < :endEpochMs",
    )
    suspend fun averageActualDurationMs(
        startEpochMs: Long,
        endEpochMs: Long,
    ): Double?

    @Query(
        "SELECT goalOutcome, COUNT(*) AS count FROM session " +
            "WHERE startedAtEpochMs >= :startEpochMs AND startedAtEpochMs < :endEpochMs " +
            "GROUP BY goalOutcome",
    )
    suspend fun goalOutcomeCounts(
        startEpochMs: Long,
        endEpochMs: Long,
    ): List<GoalOutcomeCountRow>

    @Query(
        "SELECT * FROM session " +
            "WHERE startedAtEpochMs >= :startEpochMs AND startedAtEpochMs < :endEpochMs " +
            "AND status IN (:statuses)",
    )
    suspend fun sessionsForQualifyingDates(
        startEpochMs: Long,
        endEpochMs: Long,
        statuses: List<String>,
    ): List<SessionEntity>
}
