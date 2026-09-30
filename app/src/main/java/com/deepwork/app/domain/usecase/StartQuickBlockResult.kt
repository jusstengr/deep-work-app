package com.deepwork.app.domain.usecase

import com.deepwork.app.domain.model.QuickBlock

sealed interface StartQuickBlockResult {
    data class Started(
        val quickBlock: QuickBlock,
        val unavailablePreconditions: List<ProtectionPrecondition>,
    ) : StartQuickBlockResult

    data class PreconditionsNotMet(
        val preconditions: List<ProtectionPrecondition>,
    ) : StartQuickBlockResult

    data class InvalidRequest(
        val message: String,
    ) : StartQuickBlockResult
}
