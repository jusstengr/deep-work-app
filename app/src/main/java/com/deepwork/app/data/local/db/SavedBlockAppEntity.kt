package com.deepwork.app.data.local.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "saved_block_app")
data class SavedBlockAppEntity(
    @PrimaryKey val packageName: String,
    val addedAt: Long,
)
