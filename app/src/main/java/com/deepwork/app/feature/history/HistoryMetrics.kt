package com.deepwork.app.feature.history

data class HistoryMetrics(
    val focusedDurationMs: Long = 0,
    val protectedDurationMs: Long = 0,
    val sessionCount: Int = 0,
    val accomplishedGoalCount: Int = 0,
    val partialGoalCount: Int = 0,
    val notAccomplishedGoalCount: Int = 0,
    val reflectedSessionCount: Int = 0,
    val unreflectedSessionCount: Int = 0,
    val blockedAttemptCount: Int = 0,
    val averageSessionDurationMs: Long? = null,
    val reflectionInsights: HistoryReflectionInsights = HistoryReflectionInsights(),
)
