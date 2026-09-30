package com.deepwork.app.domain.usecase

import com.deepwork.app.domain.model.Session

sealed interface ReflectOnSessionResult {
    data class Reflected(
        val session: Session,
    ) : ReflectOnSessionResult

    data object SessionNotFound : ReflectOnSessionResult

    data object ReflectionNotAvailable : ReflectOnSessionResult
}
