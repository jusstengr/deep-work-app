package com.deepwork.app.data.local.db

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.deepwork.app.domain.model.OwnerType

@Entity(
    tableName = "block_attempt",
    indices = [Index("ownerId"), Index("timestampEpochMs")],
)
data class BlockAttemptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val ownerId: String,
    val ownerType: OwnerType,
    val packageName: String,
    val timestampEpochMs: Long,
    val redirectSucceeded: Boolean,
)
