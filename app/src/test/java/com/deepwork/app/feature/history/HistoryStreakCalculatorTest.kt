package com.deepwork.app.feature.history

import com.deepwork.app.domain.model.SessionStatus
import com.deepwork.app.domain.testdouble.testSession
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

class HistoryStreakCalculatorTest {
    private val utc = ZoneId.of("UTC")

    @Test
    fun countsOnlyCompletedSessionsForCurrentAndLongestStreaks() {
        val today = LocalDate.of(2026, 10, 23)
        val sessions =
            listOf(
                completedOn("earlier-1", LocalDate.of(2026, 10, 16)),
                completedOn("earlier-2", LocalDate.of(2026, 10, 17)),
                completedOn("current-1", LocalDate.of(2026, 10, 21)),
                completedOn("current-2", LocalDate.of(2026, 10, 22)),
                completedOn("current-3", LocalDate.of(2026, 10, 23)),
                testSession(
                    id = "quit",
                    startedAtEpochMs = epochMs(LocalDate.of(2026, 10, 20)),
                    status = SessionStatus.QUIT,
                ),
            )

        val streak =
            HistoryStreakCalculator.calculate(
                sessions = sessions,
                today = today,
                fallbackZoneId = utc,
            )

        assertEquals(3, streak.currentDays)
        assertEquals(3, streak.longestDays)
    }

    @Test
    fun usesTheSessionStoredZoneForDayBuckets() {
        val session =
            testSession(
                id = "india",
                startedAtEpochMs = Instant.parse("2026-10-22T20:30:00Z").toEpochMilli(),
                status = SessionStatus.COMPLETED,
            ).copy(zoneId = "Asia/Kolkata")

        val streak =
            HistoryStreakCalculator.calculate(
                sessions = listOf(session),
                today = LocalDate.of(2026, 10, 23),
                fallbackZoneId = utc,
            )

        assertEquals(1, streak.currentDays)
        assertEquals(1, streak.longestDays)
    }

    private fun completedOn(
        id: String,
        date: LocalDate,
    ) = testSession(
        id = id,
        startedAtEpochMs = epochMs(date),
        status = SessionStatus.COMPLETED,
    )

    private fun epochMs(date: LocalDate): Long = date.atStartOfDay(utc).toInstant().toEpochMilli()
}
