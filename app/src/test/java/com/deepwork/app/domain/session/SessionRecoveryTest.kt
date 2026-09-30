package com.deepwork.app.domain.session

import com.deepwork.app.domain.model.SessionStatus
import com.deepwork.app.domain.testdouble.FakeClock
import com.deepwork.app.domain.testdouble.testSession
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SessionRecoveryTest {
    private val recovery = SessionRecovery()

    @Test
    fun sameBootRecoveryUsesElapsedRealtimeWhenWallClockChanges() {
        val clock = FakeClock(epochMs = 2_000, elapsedRealtimeMs = 3_500)

        val result = recovery.recover(testSession(), currentBootId = 1, clock = clock)

        assertEquals(SessionStatus.ACTIVE, result.session.status)
        assertEquals(7_000L, result.remainingDurationMs)
        assertFalse(result.isFinalized)
        assertTrue(result.requiresProtectionRecheck)
    }

    @Test
    fun postRebootRecoveryMarksLiveSessionInterruptedUntilProtectionIsRechecked() {
        val clock = FakeClock(epochMs = 5_000, elapsedRealtimeMs = 1_000)

        val result = recovery.recover(testSession(), currentBootId = 2, clock = clock)

        assertEquals(SessionStatus.INTERRUPTED, result.session.status)
        assertEquals(6_000L, result.remainingDurationMs)
        assertFalse(result.isFinalized)
        assertTrue(result.requiresProtectionRecheck)
    }

    @Test
    fun postRebootRecoveryFinalizesOverdueSessionAsInterruptedRecovered() {
        val clock = FakeClock(epochMs = 12_000, elapsedRealtimeMs = 1_000)

        val result = recovery.recover(testSession(), currentBootId = 2, clock = clock)

        assertEquals(SessionStatus.INTERRUPTED_RECOVERED, result.session.status)
        assertEquals(10_000L, result.session.actualDurationMs)
        assertEquals(11_000L, result.session.endedAtEpochMs)
        assertTrue(result.isFinalized)
    }

    @Test
    fun backwardWallClockFinalizesWithoutOvercountingTime() {
        val clock = FakeClock(epochMs = 500, elapsedRealtimeMs = 1_000)

        val result = recovery.recover(testSession(), currentBootId = 2, clock = clock)

        assertEquals(SessionStatus.INTERRUPTED_RECOVERED, result.session.status)
        assertEquals(0L, result.session.actualDurationMs)
        assertTrue(result.session.clockAnomaly)
        assertTrue(result.isFinalized)
    }
}
