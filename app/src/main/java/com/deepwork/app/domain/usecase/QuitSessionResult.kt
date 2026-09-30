package com.deepwork.app.domain.usecase

import com.deepwork.app.domain.model.Session

sealed interface QuitSessionResult {
    data class Quit(
        val session: Session,
    ) : QuitSessionResult

    data object SessionNotFound : QuitSessionResult

    data object SessionNotLive : QuitSessionResult

    data class InvalidRequest(
        val message: String,
    ) : QuitSessionResult
}
