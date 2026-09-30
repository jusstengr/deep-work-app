package com.deepwork.app.data.local.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.deepwork.app.domain.model.OwnerType
import kotlinx.coroutines.flow.Flow

@Dao
interface BlockAttemptDao {
    @Insert
    suspend fun insert(blockAttempt: BlockAttemptEntity): Long

    @Query(
        "SELECT * FROM block_attempt WHERE ownerId = :ownerId AND ownerType = :ownerType " +
            "ORDER BY timestampEpochMs ASC, id ASC",
    )
    fun observeForOwner(
        ownerId: String,
        ownerType: OwnerType,
    ): Flow<List<BlockAttemptEntity>>
}
