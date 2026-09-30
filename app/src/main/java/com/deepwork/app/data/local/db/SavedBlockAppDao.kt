package com.deepwork.app.data.local.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SavedBlockAppDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(savedBlockApp: SavedBlockAppEntity)

    @Query("SELECT * FROM saved_block_app ORDER BY addedAt ASC")
    fun observeAll(): Flow<List<SavedBlockAppEntity>>

    @Query("DELETE FROM saved_block_app WHERE packageName = :packageName")
    suspend fun delete(packageName: String)
}
