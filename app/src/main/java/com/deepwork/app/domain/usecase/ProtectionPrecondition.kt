package com.deepwork.app.domain.usecase

import com.deepwork.app.domain.model.HealthReason
import com.deepwork.app.domain.model.Mechanism

data class ProtectionPrecondition(
    val mechanism: Mechanism,
    val reason: HealthReason,
)
