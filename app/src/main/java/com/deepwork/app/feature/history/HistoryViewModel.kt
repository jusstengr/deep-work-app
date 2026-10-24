package com.deepwork.app.feature.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.deepwork.app.core.time.Clock
import com.deepwork.app.domain.model.Session
import com.deepwork.app.domain.repository.SessionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject

@HiltViewModel
class HistoryViewModel
    @Inject
    constructor(
        private val clock: Clock,
        private val sessionRepository: SessionRepository,
    ) : ViewModel() {
        private val today = currentDate()
        private val state =
            MutableStateFlow(
                HistoryUiState(
                    maximumSelectableDate = today,
                    customStartDate = today.toString(),
                    customEndDate = today.toString(),
                ),
            )
        private var allSessions: List<Session> = emptyList()
        private var selectedFilter = HistoryFilter.TODAY
        private var appliedCustomRange = HistoryDateRange(today, today)

        val uiState: StateFlow<HistoryUiState> = state.asStateFlow()

        init {
            viewModelScope.launch {
                sessionRepository
                    .observeSessionsInRange(
                        startEpochMs = 0,
                        endEpochMs = Long.MAX_VALUE,
                    ).collect { sessions ->
                        allSessions = sessions
                        updateHistory()
                    }
            }
        }

        fun selectFilter(filter: HistoryFilter) {
            selectedFilter = filter
            updateHistory()
        }

        fun selectCustomRange(
            startDate: LocalDate,
            endDate: LocalDate,
        ) {
            require(!endDate.isBefore(startDate))
            require(!startDate.isAfter(currentDate()))
            require(!endDate.isAfter(currentDate()))
            appliedCustomRange = HistoryDateRange(startDate, endDate)
            selectedFilter = HistoryFilter.CUSTOM
            state.update { current ->
                current.copy(
                    customStartDate = startDate.toString(),
                    customEndDate = endDate.toString(),
                )
            }
            updateHistory()
        }

        private fun updateHistory() {
            val today = currentDate()
            val currentRange =
                HistoryRangeFactory.current(
                    filter = selectedFilter,
                    today = today,
                    customRange = appliedCustomRange,
                )
            val sessionsInRange =
                allSessions.filter { session ->
                    currentRange.contains(
                        session = session,
                        fallbackZoneId = clock.zoneId(),
                    )
                }
            val metrics = HistoryMetricsCalculator.calculate(sessionsInRange)
            val comparison =
                HistoryRangeFactory.previous(selectedFilter, currentRange)?.let { previousRange ->
                    val previousMetrics =
                        HistoryMetricsCalculator.calculate(
                            allSessions.filter { session ->
                                previousRange.contains(
                                    session = session,
                                    fallbackZoneId = clock.zoneId(),
                                )
                            },
                        )
                    comparisonFor(
                        currentFocusedDurationMs = metrics.focusedDurationMs,
                        previousFocusedDurationMs = previousMetrics.focusedDurationMs,
                        filter = selectedFilter,
                    )
                }

            state.update { current ->
                current.copy(
                    isLoading = false,
                    selectedFilter = selectedFilter,
                    periodLabel = periodLabel(currentRange),
                    maximumSelectableDate = today,
                    sessions = sessionsInRange,
                    metrics = metrics,
                    comparison = comparison,
                    streak =
                        HistoryStreakCalculator.calculate(
                            sessions = allSessions,
                            today = today,
                            fallbackZoneId = clock.zoneId(),
                        ),
                )
            }
        }

        private fun comparisonFor(
            currentFocusedDurationMs: Long,
            previousFocusedDurationMs: Long,
            filter: HistoryFilter,
        ): HistoryComparison {
            val periodName = if (filter == HistoryFilter.WEEK) "LAST WEEK" else "LAST MONTH"
            return when {
                currentFocusedDurationMs > previousFocusedDurationMs ->
                    HistoryComparison(
                        label = "MORE FOCUSED TIME THAN $periodName",
                        direction = HistoryComparisonDirection.UP,
                    )

                currentFocusedDurationMs < previousFocusedDurationMs ->
                    HistoryComparison(
                        label = "LESS FOCUSED TIME THAN $periodName",
                        direction = HistoryComparisonDirection.DOWN,
                    )

                else ->
                    HistoryComparison(
                        label = "SAME FOCUSED TIME AS $periodName",
                        direction = HistoryComparisonDirection.SAME,
                    )
            }
        }

        private fun periodLabel(range: HistoryDateRange): String =
            when (selectedFilter) {
                HistoryFilter.TODAY -> "TODAY"
                HistoryFilter.WEEK -> "THIS WEEK"
                HistoryFilter.MONTH -> "THIS MONTH"
                HistoryFilter.CUSTOM ->
                    if (range.startDate == range.endDate) {
                        range.startDate.format(DATE_FORMATTER).uppercase()
                    } else {
                        (
                            "${range.startDate.format(DATE_FORMATTER)} - " +
                                range.endDate.format(DATE_FORMATTER)
                        ).uppercase()
                    }
            }

        private fun currentDate(): LocalDate =
            Instant
                .ofEpochMilli(clock.currentTimeMillis())
                .atZone(clock.zoneId())
                .toLocalDate()

        private companion object {
            val DATE_FORMATTER = DateTimeFormatter.ofPattern("d MMM uuuu")
        }
    }
