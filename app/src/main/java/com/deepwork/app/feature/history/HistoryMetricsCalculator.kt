package com.deepwork.app.feature.history

import com.deepwork.app.domain.model.DistractionBucket
import com.deepwork.app.domain.model.GoalOutcome
import com.deepwork.app.domain.model.Session
import com.deepwork.app.domain.model.SessionStatus

object HistoryMetricsCalculator {
    fun calculate(sessions: List<Session>): HistoryMetrics {
        val finishedSessions = sessions.filter { session -> session.status in FOCUSED_TIME_STATUSES }
        val actualDurations = finishedSessions.mapNotNull(Session::actualDurationMs)
        val reflectedSessions = finishedSessions.filter { session -> session.goalOutcome != null }
        val mostCommonDistraction =
            reflectedSessions
                .flatMap(Session::distractionCategories)
                .groupingBy { category -> category }
                .eachCount()
                .entries
                .sortedWith(
                    compareByDescending<Map.Entry<String, Int>> { entry ->
                        entry.value
                    }.thenBy { entry -> entry.key },
                ).firstOrNull()

        return HistoryMetrics(
            focusedDurationMs = actualDurations.sum(),
            protectedDurationMs = finishedSessions.sumOf(Session::protectedDurationMs),
            sessionCount = finishedSessions.size,
            accomplishedGoalCount =
                finishedSessions.count { session -> session.goalOutcome == GoalOutcome.ACCOMPLISHED },
            partialGoalCount =
                finishedSessions.count { session -> session.goalOutcome == GoalOutcome.PARTIAL },
            notAccomplishedGoalCount =
                finishedSessions.count { session -> session.goalOutcome == GoalOutcome.NOT_ACCOMPLISHED },
            reflectedSessionCount = reflectedSessions.size,
            unreflectedSessionCount = finishedSessions.size - reflectedSessions.size,
            blockedAttemptCount = finishedSessions.sumOf(Session::blockedAttemptCount),
            averageSessionDurationMs =
                actualDurations
                    .takeIf { durations -> durations.isNotEmpty() }
                    ?.average()
                    ?.toLong(),
            reflectionInsights =
                HistoryReflectionInsights(
                    zeroDistractionCount =
                        reflectedSessions.count { session ->
                            session.distractionBucket == DistractionBucket.ZERO
                        },
                    oneDistractionCount =
                        reflectedSessions.count { session ->
                            session.distractionBucket == DistractionBucket.ONE
                        },
                    twoToThreeDistractionCount =
                        reflectedSessions.count { session ->
                            session.distractionBucket == DistractionBucket.TWO_THREE
                        },
                    fourPlusDistractionCount =
                        reflectedSessions.count { session ->
                            session.distractionBucket == DistractionBucket.FOUR_PLUS
                        },
                    mostCommonDistraction = mostCommonDistraction?.key,
                    mostCommonDistractionCount = mostCommonDistraction?.value ?: 0,
                ),
        )
    }

    private val FOCUSED_TIME_STATUSES =
        setOf(
            SessionStatus.COMPLETED,
            SessionStatus.QUIT,
            SessionStatus.INTERRUPTED_RECOVERED,
        )
}
