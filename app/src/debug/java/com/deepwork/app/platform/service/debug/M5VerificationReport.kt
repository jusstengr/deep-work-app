package com.deepwork.app.platform.service.debug

import com.deepwork.app.domain.model.HealthSnapshot
import com.deepwork.app.domain.model.SessionStatus

data class M5VerificationReport(
    val serviceRunning: Boolean,
    val sessionStatus: SessionStatus?,
    val quickBlockActive: Boolean,
    val blockingHealth: HealthSnapshot,
    val notificationHealth: HealthSnapshot,
)
