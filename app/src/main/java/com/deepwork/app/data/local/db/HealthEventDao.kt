package com.deepwork.app.data.local.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.deepwork.app.domain.model.OwnerType
import kotlinx.coroutines.flow.Flow

@Dao
interface HealthEventDao {
    @Insert
    suspend fun insert(healthEvent: HealthEventEntity): Long

    @Query(
        "SELECT * FROM health_event WHERE ownerId = :ownerId AND ownerType = :ownerType " +
            "ORDER BY timestampEpochMs ASC, id ASC",
    )
    fun observeForOwner(
        ownerId: String,
        ownerType: OwnerType,
    ): Flow<List<HealthEventEntity>>
}
