package com.deepwork.app.domain.testdouble

import com.deepwork.app.domain.model.HealthEvent
import com.deepwork.app.domain.model.HealthReason
import com.deepwork.app.domain.model.Mechanism
import com.deepwork.app.domain.model.OwnerType
import com.deepwork.app.domain.model.ProtectionHealth

fun testHealthEvent(
    id: Long,
    ownerId: String = "session-1",
    mechanism: Mechanism = Mechanism.APP_BLOCKING,
    health: ProtectionHealth,
    timestampEpochMs: Long,
    elapsedRealtimeMs: Long,
): HealthEvent =
    HealthEvent(
        id = id,
        ownerId = ownerId,
        ownerType = OwnerType.SESSION,
        mechanism = mechanism,
        health = health,
        reason = if (health == ProtectionHealth.ACTIVE) HealthReason.OK else HealthReason.ACCESSIBILITY_DISABLED,
        timestampEpochMs = timestampEpochMs,
        elapsedRealtimeMs = elapsedRealtimeMs,
    )
