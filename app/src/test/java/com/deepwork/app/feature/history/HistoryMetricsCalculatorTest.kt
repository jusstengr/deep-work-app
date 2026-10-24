package com.deepwork.app.feature.history

import com.deepwork.app.domain.model.DistractionBucket
import com.deepwork.app.domain.model.GoalOutcome
import com.deepwork.app.domain.model.SessionStatus
import com.deepwork.app.domain.testdouble.testSession
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class HistoryMetricsCalculatorTest {
    @Test
    fun calculatesReportsFromFinishedSessionsOnly() {
        val metrics =
            HistoryMetricsCalculator.calculate(
                listOf(
                    testSession(id = "completed", status = SessionStatus.COMPLETED).copy(
                        actualDurationMs = 60_000L,
                        protectedDurationMs = 60_000L,
                        goalOutcome = GoalOutcome.ACCOMPLISHED,
                        distractionBucket = DistractionBucket.ZERO,
                        distractionCategories = listOf("Social media"),
                        blockedAttemptCount = 2,
                    ),
                    testSession(id = "quit", status = SessionStatus.QUIT).copy(
                        actualDurationMs = 120_000L,
                        protectedDurationMs = 30_000L,
                        goalOutcome = GoalOutcome.PARTIAL,
                        distractionBucket = DistractionBucket.TWO_THREE,
                        distractionCategories = listOf("Social media", "Messages"),
                        blockedAttemptCount = 1,
                    ),
                    testSession(id = "recovered", status = SessionStatus.INTERRUPTED_RECOVERED).copy(
                        actualDurationMs = 180_000L,
                    ),
                    testSession(id = "active", status = SessionStatus.ACTIVE).copy(
                        actualDurationMs = 240_000L,
                        protectedDurationMs = 240_000L,
                        blockedAttemptCount = 5,
                    ),
                    testSession(id = "interrupted", status = SessionStatus.INTERRUPTED).copy(
                        actualDurationMs = 300_000L,
                        protectedDurationMs = 300_000L,
                        blockedAttemptCount = 6,
                    ),
                ),
            )

        assertEquals(360_000L, metrics.focusedDurationMs)
        assertEquals(90_000L, metrics.protectedDurationMs)
        assertEquals(3, metrics.sessionCount)
        assertEquals(1, metrics.accomplishedGoalCount)
        assertEquals(1, metrics.partialGoalCount)
        assertEquals(0, metrics.notAccomplishedGoalCount)
        assertEquals(2, metrics.reflectedSessionCount)
        assertEquals(1, metrics.unreflectedSessionCount)
        assertEquals(3, metrics.blockedAttemptCount)
        assertEquals(120_000L, metrics.averageSessionDurationMs)
        assertEquals(1, metrics.reflectionInsights.zeroDistractionCount)
        assertEquals(1, metrics.reflectionInsights.twoToThreeDistractionCount)
        assertEquals("Social media", metrics.reflectionInsights.mostCommonDistraction)
        assertEquals(2, metrics.reflectionInsights.mostCommonDistractionCount)
    }

    @Test
    fun reportsNoAverageWhenFinishedSessionsHaveNoActualDuration() {
        val metrics =
            HistoryMetricsCalculator.calculate(
                listOf(testSession(status = SessionStatus.COMPLETED)),
            )

        assertNull(metrics.averageSessionDurationMs)
    }
}
