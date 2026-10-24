package com.deepwork.app.feature.history

import com.deepwork.app.domain.model.Session
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

data class HistoryDateRange(
    val startDate: LocalDate,
    val endDate: LocalDate,
) {
    init {
        require(!endDate.isBefore(startDate))
    }

    fun contains(
        session: Session,
        fallbackZoneId: ZoneId,
    ): Boolean {
        val sessionZoneId = runCatching { ZoneId.of(session.zoneId) }.getOrDefault(fallbackZoneId)
        val sessionDate =
            Instant
                .ofEpochMilli(session.startedAtEpochMs)
                .atZone(sessionZoneId)
                .toLocalDate()
        return !sessionDate.isBefore(startDate) && !sessionDate.isAfter(endDate)
    }
}
