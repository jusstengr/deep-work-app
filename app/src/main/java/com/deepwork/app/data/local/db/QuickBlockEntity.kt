package com.deepwork.app.data.local.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "quick_block")
data class QuickBlockEntity(
    @PrimaryKey val id: String,
    val startedAtEpochMs: Long,
    val startedAtElapsedRealtimeMs: Long,
    val bootId: Int?,
    val durationMs: Long,
    val endsAtEpochMs: Long,
    val blockedApps: List<String>,
    val finalizedAtEpochMs: Long?,
)
