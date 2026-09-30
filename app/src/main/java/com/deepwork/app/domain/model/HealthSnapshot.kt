package com.deepwork.app.domain.model

data class HealthSnapshot(
    val mechanism: Mechanism,
    val health: ProtectionHealth,
    val reason: HealthReason,
)
