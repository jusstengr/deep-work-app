package com.deepwork.app.domain.model

data class QuickBlock(
    val id: String,
    val startedAtEpochMs: Long,
    val startedAtElapsedRealtimeMs: Long,
    val bootId: Int?,
    val durationMs: Long,
    val endsAtEpochMs: Long,
    val blockedApps: List<String>,
    val finalizedAtEpochMs: Long?,
)
