package com.deepwork.app.domain.protection

import com.deepwork.app.domain.model.IntegrityState
import com.deepwork.app.domain.model.Mechanism
import com.deepwork.app.domain.model.ProtectionHealth
import com.deepwork.app.domain.testdouble.testHealthEvent
import com.deepwork.app.domain.testdouble.testSession
import org.junit.Assert.assertEquals
import org.junit.Test

class IntegrityCalculatorTest {
    private val calculator = IntegrityCalculator()

    @Test
    fun allActiveProtectionIsProtectedForTheFullSession() {
        val result =
            calculator.calculate(
                session = testSession(),
                endedAtEpochMs = 11_000,
                endedAtElapsedRealtimeMs = 10_500,
                currentBootId = 1,
                healthEvents =
                    listOf(
                        testHealthEvent(
                            id = 1,
                            health = ProtectionHealth.ACTIVE,
                            timestampEpochMs = 1_000,
                            elapsedRealtimeMs = 500,
                        ),
                    ),
            )

        assertEquals(IntegrityState.PROTECTED, result.integrityState)
        assertEquals(10_000L, result.protectedDurationMs)
    }

    @Test
    fun midSessionHealthLossMakesProtectionPartial() {
        val result =
            calculator.calculate(
                session = testSession(),
                endedAtEpochMs = 11_000,
                endedAtElapsedRealtimeMs = 10_500,
                currentBootId = 1,
                healthEvents =
                    listOf(
                        testHealthEvent(
                            1,
                            health = ProtectionHealth.ACTIVE,
                            timestampEpochMs = 1_000,
                            elapsedRealtimeMs = 500,
                        ),
                        testHealthEvent(
                            2,
                            health = ProtectionHealth.UNAVAILABLE,
                            timestampEpochMs = 6_000,
                            elapsedRealtimeMs = 5_500,
                        ),
                    ),
            )

        assertEquals(IntegrityState.PARTIALLY_PROTECTED, result.integrityState)
        assertEquals(5_000L, result.protectedDurationMs)
    }

    @Test
    fun missingActiveHealthNeverClaimsProtection() {
        val result =
            calculator.calculate(
                session = testSession(),
                endedAtEpochMs = 11_000,
                endedAtElapsedRealtimeMs = 10_500,
                currentBootId = 1,
                healthEvents = emptyList(),
            )

        assertEquals(IntegrityState.PROTECTION_UNAVAILABLE, result.integrityState)
        assertEquals(0L, result.protectedDurationMs)
    }

    @Test
    fun healthGapAfterForceStopIsNotCountedAsProtected() {
        val result =
            calculator.calculate(
                session = testSession(),
                endedAtEpochMs = 11_000,
                endedAtElapsedRealtimeMs = 10_500,
                currentBootId = 1,
                healthEvents =
                    listOf(
                        testHealthEvent(
                            1,
                            health = ProtectionHealth.ACTIVE,
                            timestampEpochMs = 1_000,
                            elapsedRealtimeMs = 500,
                        ),
                        testHealthEvent(
                            2,
                            health = ProtectionHealth.UNAVAILABLE,
                            timestampEpochMs = 5_000,
                            elapsedRealtimeMs = 4_500,
                        ),
                        testHealthEvent(
                            3,
                            health = ProtectionHealth.ACTIVE,
                            timestampEpochMs = 8_000,
                            elapsedRealtimeMs = 7_500,
                        ),
                    ),
            )

        assertEquals(IntegrityState.PARTIALLY_PROTECTED, result.integrityState)
        assertEquals(7_000L, result.protectedDurationMs)
    }

    @Test
    fun twoMechanismsUseOnlyTheirActiveIntersection() {
        val session = testSession(notificationProtectionEnabled = true)

        val result =
            calculator.calculate(
                session = session,
                endedAtEpochMs = 11_000,
                endedAtElapsedRealtimeMs = 10_500,
                currentBootId = 1,
                healthEvents =
                    listOf(
                        testHealthEvent(
                            1,
                            health = ProtectionHealth.ACTIVE,
                            timestampEpochMs = 1_000,
                            elapsedRealtimeMs = 500,
                        ),
                        testHealthEvent(
                            2,
                            mechanism = Mechanism.NOTIFICATION,
                            health = ProtectionHealth.ACTIVE,
                            timestampEpochMs = 4_000,
                            elapsedRealtimeMs = 3_500,
                        ),
                        testHealthEvent(
                            3,
                            mechanism = Mechanism.NOTIFICATION,
                            health = ProtectionHealth.UNAVAILABLE,
                            timestampEpochMs = 9_000,
                            elapsedRealtimeMs = 8_500,
                        ),
                    ),
            )

        assertEquals(IntegrityState.PARTIALLY_PROTECTED, result.integrityState)
        assertEquals(5_000L, result.protectedDurationMs)
    }

    @Test
    fun toleranceAllowsSmallStartStopSkew() {
        val result =
            calculator.calculate(
                session = testSession(),
                endedAtEpochMs = 11_000,
                endedAtElapsedRealtimeMs = 10_500,
                currentBootId = 1,
                healthEvents =
                    listOf(
                        testHealthEvent(
                            1,
                            health = ProtectionHealth.ACTIVE,
                            timestampEpochMs = 1_000,
                            elapsedRealtimeMs = 500,
                        ),
                        testHealthEvent(
                            2,
                            health = ProtectionHealth.UNAVAILABLE,
                            timestampEpochMs = 9_000,
                            elapsedRealtimeMs = 8_500,
                        ),
                    ),
            )

        assertEquals(IntegrityState.PROTECTED, result.integrityState)
        assertEquals(8_000L, result.protectedDurationMs)
    }

    @Test
    fun postRebootCalculationUsesWallClockTimestamps() {
        val result =
            calculator.calculate(
                session = testSession(),
                endedAtEpochMs = 11_000,
                endedAtElapsedRealtimeMs = 2_000,
                currentBootId = 2,
                healthEvents =
                    listOf(
                        testHealthEvent(
                            1,
                            health = ProtectionHealth.ACTIVE,
                            timestampEpochMs = 1_000,
                            elapsedRealtimeMs = 9_000,
                        ),
                        testHealthEvent(
                            2,
                            health = ProtectionHealth.UNAVAILABLE,
                            timestampEpochMs = 6_000,
                            elapsedRealtimeMs = 10_000,
                        ),
                    ),
            )

        assertEquals(IntegrityState.PARTIALLY_PROTECTED, result.integrityState)
        assertEquals(5_000L, result.protectedDurationMs)
    }
}
