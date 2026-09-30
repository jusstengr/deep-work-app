package com.deepwork.app.domain.usecase

import com.deepwork.app.domain.model.Session

sealed interface StartSessionResult {
    data class Started(
        val session: Session,
        val unavailablePreconditions: List<ProtectionPrecondition>,
    ) : StartSessionResult

    data class PreconditionsNotMet(
        val preconditions: List<ProtectionPrecondition>,
    ) : StartSessionResult

    data object SessionAlreadyLive : StartSessionResult

    data class InvalidRequest(
        val message: String,
    ) : StartSessionResult
}
