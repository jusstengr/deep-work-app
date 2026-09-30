package com.deepwork.app.data.local.db

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.deepwork.app.domain.model.HealthReason
import com.deepwork.app.domain.model.Mechanism
import com.deepwork.app.domain.model.OwnerType
import com.deepwork.app.domain.model.ProtectionHealth

@Entity(
    tableName = "health_event",
    indices = [Index("ownerId"), Index("timestampEpochMs")],
)
data class HealthEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val ownerId: String,
    val ownerType: OwnerType,
    val mechanism: Mechanism,
    val health: ProtectionHealth,
    val reason: HealthReason,
    val timestampEpochMs: Long,
    val elapsedRealtimeMs: Long,
)
