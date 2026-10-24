package com.deepwork.app.feature.history

import java.time.DayOfWeek
import java.time.LocalDate

object HistoryRangeFactory {
    fun current(
        filter: HistoryFilter,
        today: LocalDate,
        customRange: HistoryDateRange,
    ): HistoryDateRange =
        when (filter) {
            HistoryFilter.TODAY -> HistoryDateRange(today, today)
            HistoryFilter.WEEK ->
                HistoryDateRange(
                    startDate = today.with(DayOfWeek.MONDAY),
                    endDate = today,
                )

            HistoryFilter.MONTH ->
                HistoryDateRange(
                    startDate = today.withDayOfMonth(1),
                    endDate = today,
                )

            HistoryFilter.CUSTOM -> customRange
        }

    fun previous(
        filter: HistoryFilter,
        currentRange: HistoryDateRange,
    ): HistoryDateRange? =
        when (filter) {
            HistoryFilter.WEEK ->
                HistoryDateRange(
                    startDate = currentRange.startDate.minusWeeks(1),
                    endDate = currentRange.endDate.minusWeeks(1),
                )

            HistoryFilter.MONTH ->
                HistoryDateRange(
                    startDate = currentRange.startDate.minusMonths(1),
                    endDate = currentRange.endDate.minusMonths(1),
                )

            HistoryFilter.TODAY,
            HistoryFilter.CUSTOM,
            -> null
        }
}
