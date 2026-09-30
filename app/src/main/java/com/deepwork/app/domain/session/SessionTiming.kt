package com.deepwork.app.domain.session

data class SessionTiming(
    val elapsedDurationMs: Long,
    val usesElapsedRealtime: Boolean,
    val clockAnomaly: Boolean,
)
