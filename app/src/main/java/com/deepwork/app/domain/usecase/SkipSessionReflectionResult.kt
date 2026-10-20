package com.deepwork.app.domain.usecase

sealed interface SkipSessionReflectionResult {
    data object Skipped : SkipSessionReflectionResult

    data object ReflectionNotAvailable : SkipSessionReflectionResult
}
