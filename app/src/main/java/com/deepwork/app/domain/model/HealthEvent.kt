package com.deepwork.app.domain.model

data class HealthEvent(
    val id: Long = 0,
    val ownerId: String,
    val ownerType: OwnerType,
    val mechanism: Mechanism,
    val health: ProtectionHealth,
    val reason: HealthReason,
    val timestampEpochMs: Long,
    val elapsedRealtimeMs: Long,
)
