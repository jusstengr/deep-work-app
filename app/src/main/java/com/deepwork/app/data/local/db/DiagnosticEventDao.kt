package com.deepwork.app.data.local.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface DiagnosticEventDao {
    @Insert
    suspend fun insert(diagnosticEvent: DiagnosticEventEntity): Long

    @Query("SELECT * FROM diagnostic_event ORDER BY timestampEpochMs ASC, id ASC")
    fun observeAll(): Flow<List<DiagnosticEventEntity>>

    @Query("DELETE FROM diagnostic_event WHERE timestampEpochMs < :oldestRetainedEpochMs")
    suspend fun deleteOlderThan(oldestRetainedEpochMs: Long)

    @Query(
        "DELETE FROM diagnostic_event WHERE id NOT IN (" +
            "SELECT id FROM diagnostic_event ORDER BY timestampEpochMs DESC, id DESC LIMIT :maxEventCount" +
            ")",
    )
    suspend fun deleteOldestBeyond(maxEventCount: Int)

    @Transaction
    suspend fun insertAndTrim(
        diagnosticEvent: DiagnosticEventEntity,
        oldestRetainedEpochMs: Long,
        maxEventCount: Int,
    ): Long {
        val insertedId = insert(diagnosticEvent)
        deleteOlderThan(oldestRetainedEpochMs)
        deleteOldestBeyond(maxEventCount)
        return insertedId
    }
}
