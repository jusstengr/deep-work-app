package com.deepwork.app.feature.history

import com.deepwork.app.domain.model.Session
import com.deepwork.app.domain.model.SessionStatus
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

object HistoryStreakCalculator {
    fun calculate(
        sessions: List<Session>,
        today: LocalDate,
        fallbackZoneId: ZoneId,
    ): HistoryStreak {
        val qualifyingDates =
            sessions
                .asSequence()
                .filter { session -> session.status == SessionStatus.COMPLETED }
                .map { session -> session.localStartDate(fallbackZoneId) }
                .filterNot { date -> date.isAfter(today) }
                .distinct()
                .sorted()
                .toList()
        if (qualifyingDates.isEmpty()) {
            return HistoryStreak()
        }

        val longestDays = qualifyingDates.longestRunLength()
        val dates = qualifyingDates.toSet()
        var currentDate =
            when {
                today in dates -> today
                today.minusDays(1) in dates -> today.minusDays(1)
                else -> return HistoryStreak(currentDays = 0, longestDays = longestDays)
            }
        var currentDays = 0
        while (currentDate in dates) {
            currentDays += 1
            currentDate = currentDate.minusDays(1)
        }

        return HistoryStreak(
            currentDays = currentDays,
            longestDays = longestDays,
        )
    }

    private fun Session.localStartDate(fallbackZoneId: ZoneId): LocalDate {
        val sessionZoneId = runCatching { ZoneId.of(zoneId) }.getOrDefault(fallbackZoneId)
        return Instant.ofEpochMilli(startedAtEpochMs).atZone(sessionZoneId).toLocalDate()
    }

    private fun List<LocalDate>.longestRunLength(): Int {
        var longest = 0
        var run = 0
        var previousDate: LocalDate? = null
        forEach { date ->
            run = if (previousDate?.plusDays(1) == date) run + 1 else 1
            longest = maxOf(longest, run)
            previousDate = date
        }
        return longest
    }
}
