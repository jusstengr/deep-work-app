package com.deepwork.app.feature.quitfriction

object QuitFrictionCountdown {
    fun deadlineElapsedRealtimeMs(nowElapsedRealtimeMs: Long): Long =
        nowElapsedRealtimeMs + QuitFrictionUiState.COUNTDOWN_SECONDS * MILLIS_PER_SECOND

    fun remainingSeconds(
        deadlineElapsedRealtimeMs: Long,
        nowElapsedRealtimeMs: Long,
    ): Int {
        val remainingMs = (deadlineElapsedRealtimeMs - nowElapsedRealtimeMs).coerceAtLeast(0)
        return ((remainingMs + MILLIS_PER_SECOND - 1) / MILLIS_PER_SECOND).toInt()
    }

    private const val MILLIS_PER_SECOND = 1_000L
}
