package com.deepwork.app.feature.history

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class HistoryRangeFactoryTest {
    @Test
    fun createsTheCurrentWeekAndItsComparablePreviousWeek() {
        val today = LocalDate.of(2026, 10, 23)
        val currentRange =
            HistoryRangeFactory.current(
                filter = HistoryFilter.WEEK,
                today = today,
                customRange = HistoryDateRange(today, today),
            )

        val previousRange = requireNotNull(HistoryRangeFactory.previous(HistoryFilter.WEEK, currentRange))

        assertEquals(LocalDate.of(2026, 10, 19), currentRange.startDate)
        assertEquals(today, currentRange.endDate)
        assertEquals(LocalDate.of(2026, 10, 12), previousRange.startDate)
        assertEquals(LocalDate.of(2026, 10, 16), previousRange.endDate)
    }

    @Test
    fun returnsTheCustomRangeWithoutComparison() {
        val customRange = HistoryDateRange(LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 5))

        assertEquals(
            customRange,
            HistoryRangeFactory.current(
                filter = HistoryFilter.CUSTOM,
                today = LocalDate.of(2026, 10, 23),
                customRange = customRange,
            ),
        )
        assertEquals(null, HistoryRangeFactory.previous(HistoryFilter.CUSTOM, customRange))
    }
}
