package com.deepwork.app.domain.protection

import com.deepwork.app.domain.model.IntegrityState

data class IntegrityCalculation(
    val integrityState: IntegrityState,
    val protectedDurationMs: Long,
)
