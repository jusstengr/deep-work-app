package com.deepwork.app.platform.service

import com.deepwork.app.domain.model.QuickBlock
import com.deepwork.app.domain.testdouble.testSession
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CompletionAlarmDeadlineCalculatorTest {
    private val calculator = CompletionAlarmDeadlineCalculator()

    @Test
    fun choosesTheEarliestFutureSessionOrQuickBlockDeadline() {
        val deadline =
            calculator.findNextDeadlineEpochMs(
                liveSession = testSession(startedAtEpochMs = 1_000, plannedDurationMs = 5_000),
                liveQuickBlocks =
                    listOf(
                        quickBlock(id = "later", endsAtEpochMs = 9_000),
                        quickBlock(id = "earlier", endsAtEpochMs = 4_000),
                    ),
                nowEpochMs = 2_000,
            )

        assertEquals(4_000L, deadline)
    }

    @Test
    fun ignoresDeadlinesThatHaveAlreadyPassed() {
        val deadline =
            calculator.findNextDeadlineEpochMs(
                liveSession = testSession(startedAtEpochMs = 1_000, plannedDurationMs = 1_000),
                liveQuickBlocks = listOf(quickBlock(id = "expired", endsAtEpochMs = 1_500)),
                nowEpochMs = 2_000,
            )

        assertNull(deadline)
    }

    private fun quickBlock(
        id: String,
        endsAtEpochMs: Long,
    ): QuickBlock =
        QuickBlock(
            id = id,
            startedAtEpochMs = 1_000,
            startedAtElapsedRealtimeMs = 1_000,
            bootId = 1,
            durationMs = endsAtEpochMs - 1_000,
            endsAtEpochMs = endsAtEpochMs,
            blockedApps = listOf("com.example.distraction"),
            finalizedAtEpochMs = null,
        )
}
