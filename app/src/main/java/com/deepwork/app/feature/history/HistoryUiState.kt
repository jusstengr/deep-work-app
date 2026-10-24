package com.deepwork.app.feature.history

import com.deepwork.app.domain.model.Session
import java.time.LocalDate

data class HistoryUiState(
    val isLoading: Boolean = true,
    val selectedFilter: HistoryFilter = HistoryFilter.TODAY,
    val periodLabel: String = "TODAY",
    val maximumSelectableDate: LocalDate = LocalDate.MIN,
    val customStartDate: String = "",
    val customEndDate: String = "",
    val sessions: List<Session> = emptyList(),
    val metrics: HistoryMetrics = HistoryMetrics(),
    val comparison: HistoryComparison? = null,
    val streak: HistoryStreak = HistoryStreak(),
)
