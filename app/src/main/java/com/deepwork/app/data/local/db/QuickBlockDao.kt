package com.deepwork.app.data.local.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface QuickBlockDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(quickBlock: QuickBlockEntity)

    @Query("SELECT * FROM quick_block WHERE id = :id")
    suspend fun getById(id: String): QuickBlockEntity?

    @Query("SELECT * FROM quick_block WHERE id = :id")
    fun observeById(id: String): Flow<QuickBlockEntity?>

    @Query("SELECT * FROM quick_block WHERE finalizedAtEpochMs IS NULL ORDER BY startedAtEpochMs DESC")
    fun observeUnfinalized(): Flow<List<QuickBlockEntity>>

    @Query("UPDATE quick_block SET finalizedAtEpochMs = :finalizedAtEpochMs WHERE id = :id")
    suspend fun finalize(
        id: String,
        finalizedAtEpochMs: Long,
    )
}
