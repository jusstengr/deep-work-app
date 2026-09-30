package com.deepwork.app.domain.session

import com.deepwork.app.domain.model.Session

data class SessionRecoveryResult(
    val session: Session,
    val remainingDurationMs: Long,
    val isFinalized: Boolean,
    val requiresProtectionRecheck: Boolean,
)
