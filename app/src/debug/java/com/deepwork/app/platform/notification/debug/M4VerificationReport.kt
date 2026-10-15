package com.deepwork.app.platform.notification.debug

import com.deepwork.app.domain.model.HealthSnapshot

data class M4VerificationReport(
    val policyAccessGranted: Boolean,
    val currentInterruptionFilter: String,
    val storedPriorInterruptionFilter: String?,
    val healthSnapshot: HealthSnapshot,
    val userChangeLogCount: Int,
)
