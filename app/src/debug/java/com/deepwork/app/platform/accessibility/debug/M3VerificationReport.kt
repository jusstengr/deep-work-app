package com.deepwork.app.platform.accessibility.debug

import com.deepwork.app.domain.model.HealthEvent

data class M3VerificationReport(
    val isConfigured: Boolean = false,
    val targetPackage: String? = null,
    val attemptCount: Int = 0,
    val latestRedirectSucceeded: Boolean? = null,
    val latestHealthEvent: HealthEvent? = null,
)
