package com.deepwork.app.feature.history

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.deepwork.app.core.ui.components.DeepWorkScreenHeader
import com.deepwork.app.core.ui.components.deepWorkScreenContentPadding
import com.deepwork.app.core.ui.theme.Black
import com.deepwork.app.core.ui.theme.DeepWorkSpacing
import com.deepwork.app.core.ui.theme.Graphite
import com.deepwork.app.core.ui.theme.MutedGray
import com.deepwork.app.core.ui.theme.NearBlack
import com.deepwork.app.core.ui.theme.ProtectionGreen
import com.deepwork.app.core.ui.theme.ProtectionRed
import com.deepwork.app.core.ui.theme.SoftWhite
import com.deepwork.app.core.ui.theme.White
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter

@Composable
fun HistoryScreen(
    viewModel: HistoryViewModel,
    onOpenSession: (String) -> Unit,
) {
    val uiState by viewModel.uiState.collectAsState()
    var showCustomRangePicker by rememberSaveable { mutableStateOf(false) }
    val pagerState =
        rememberPagerState(
            initialPage = HistoryViewMode.SESSIONS.ordinal,
            pageCount = { HistoryViewMode.entries.size },
        )
    val scope = rememberCoroutineScope()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = NearBlack,
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
        ) {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .deepWorkScreenContentPadding(),
            ) {
                DeepWorkScreenHeader(featureName = "HISTORY")
                Spacer(modifier = Modifier.height(DeepWorkSpacing.XLarge))
                Text(
                    text = "Your focus, honestly recorded.",
                    style = MaterialTheme.typography.titleLarge,
                )
                Spacer(modifier = Modifier.height(DeepWorkSpacing.Large))
                HistoryFilterRow(
                    selectedFilter = uiState.selectedFilter,
                    onFilterSelected = { filter ->
                        viewModel.selectFilter(filter)
                        showCustomRangePicker = filter == HistoryFilter.CUSTOM
                    },
                )
                Spacer(modifier = Modifier.height(DeepWorkSpacing.XLarge))
                HistoryViewModeRow(
                    selectedView = HistoryViewMode.entries[pagerState.currentPage],
                    onViewSelected = { view ->
                        scope.launch {
                            pagerState.animateScrollToPage(view.ordinal)
                        }
                    },
                )
            }
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f).fillMaxWidth(),
            ) { page ->
                Column(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = DeepWorkSpacing.Large)
                            .padding(bottom = DeepWorkSpacing.Medium),
                ) {
                    Spacer(modifier = Modifier.height(DeepWorkSpacing.XLarge))
                    when (HistoryViewMode.entries[page]) {
                        HistoryViewMode.SESSIONS ->
                            HistorySessionsOverview(
                                uiState = uiState,
                                onOpenSession = onOpenSession,
                            )

                        HistoryViewMode.INSIGHTS -> HistoryInsightsSection(uiState = uiState)
                    }
                }
            }
        }
    }

    if (showCustomRangePicker) {
        HistoryCustomRangeDialog(
            startDate = LocalDate.parse(uiState.customStartDate),
            endDate = LocalDate.parse(uiState.customEndDate),
            maximumSelectableDate = uiState.maximumSelectableDate,
            onDismiss = { showCustomRangePicker = false },
            onRangeSelected = { startDate, endDate ->
                viewModel.selectCustomRange(startDate, endDate)
                showCustomRangePicker = false
            },
        )
    }
}

@Composable
private fun HistoryViewModeRow(
    selectedView: HistoryViewMode,
    onViewSelected: (HistoryViewMode) -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Graphite,
        shape = MaterialTheme.shapes.small,
    ) {
        Row(
            modifier = Modifier.height(52.dp).padding(DeepWorkSpacing.XSmall),
        ) {
            HistoryViewMode.entries.forEach { view ->
                val selected = selectedView == view
                Box(
                    modifier =
                        Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(MaterialTheme.shapes.small)
                            .background(if (selected) White else Color.Transparent)
                            .clickable(onClick = { onViewSelected(view) }),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = view.label,
                        color = if (selected) Black else SoftWhite,
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
            }
        }
    }
}

@Composable
private fun HistoryFilterRow(
    selectedFilter: HistoryFilter,
    onFilterSelected: (HistoryFilter) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(DeepWorkSpacing.Small)) {
        HistoryFilter.entries.chunked(2).forEach { filterRow ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(DeepWorkSpacing.Small),
            ) {
                filterRow.forEach { filter ->
                    val selected = selectedFilter == filter
                    if (selected) {
                        Button(
                            onClick = { onFilterSelected(filter) },
                            modifier = Modifier.weight(1f).height(44.dp),
                            shape = MaterialTheme.shapes.small,
                            contentPadding = FILTER_BUTTON_PADDING,
                        ) {
                            Text(filter.label.uppercase(), style = MaterialTheme.typography.labelMedium)
                        }
                    } else {
                        OutlinedButton(
                            onClick = { onFilterSelected(filter) },
                            modifier = Modifier.weight(1f).height(44.dp),
                            shape = MaterialTheme.shapes.small,
                            border = BorderStroke(1.dp, Graphite),
                            contentPadding = FILTER_BUTTON_PADDING,
                        ) {
                            Text(filter.label.uppercase(), style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HistoryCustomRangeDialog(
    startDate: LocalDate,
    endDate: LocalDate,
    maximumSelectableDate: LocalDate,
    onDismiss: () -> Unit,
    onRangeSelected: (LocalDate, LocalDate) -> Unit,
) {
    var selectedStartDate by remember(startDate, endDate) { mutableStateOf(startDate) }
    var selectedEndDate by remember(startDate, endDate) { mutableStateOf(endDate) }
    var selectingEndDate by remember(startDate, endDate) { mutableStateOf(false) }
    val firstMonth = remember(maximumSelectableDate) { YearMonth.from(maximumSelectableDate.minusYears(10)) }
    val lastMonth = remember(maximumSelectableDate) { YearMonth.from(maximumSelectableDate) }
    val pagerState =
        rememberPagerState(
            initialPage = (YearMonth.from(startDate).monthOffsetFrom(firstMonth)).coerceAtLeast(0),
            pageCount = { firstMonth.monthCountThrough(lastMonth) },
        )
    val scope = rememberCoroutineScope()

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = Graphite,
            shape = MaterialTheme.shapes.medium,
        ) {
            Column(modifier = Modifier.padding(DeepWorkSpacing.Large)) {
                Text(
                    text = "SELECT DATE RANGE",
                    style = MaterialTheme.typography.labelMedium,
                )
                Spacer(modifier = Modifier.height(DeepWorkSpacing.Small))
                Text(
                    text = selectedStartDate.rangeLabel(selectedEndDate),
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 1,
                    overflow = TextOverflow.Clip,
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyLarge,
                )
                Spacer(modifier = Modifier.height(DeepWorkSpacing.Large))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(
                        enabled = pagerState.currentPage > 0,
                        onClick = {
                            scope.launch {
                                pagerState.animateScrollToPage(pagerState.currentPage - 1)
                            }
                        },
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Previous month",
                        )
                    }
                    Text(
                        text = firstMonth.plusMonths(pagerState.currentPage.toLong()).format(MONTH_FORMATTER),
                        style = MaterialTheme.typography.labelMedium,
                    )
                    IconButton(
                        enabled = pagerState.currentPage < pagerState.pageCount - 1,
                        onClick = {
                            scope.launch {
                                pagerState.animateScrollToPage(pagerState.currentPage + 1)
                            }
                        },
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Next month",
                        )
                    }
                }
                Spacer(modifier = Modifier.height(DeepWorkSpacing.Small))
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxWidth(),
                ) { page ->
                    HistoryCalendarMonth(
                        month = firstMonth.plusMonths(page.toLong()),
                        maximumSelectableDate = maximumSelectableDate,
                        selectedStartDate = selectedStartDate,
                        selectedEndDate = selectedEndDate,
                        onDateSelected = { date ->
                            when {
                                date.isAfter(maximumSelectableDate) -> Unit
                                !selectingEndDate -> {
                                    selectedStartDate = date
                                    selectedEndDate = date
                                    selectingEndDate = true
                                }

                                date.isBefore(selectedStartDate) -> {
                                    selectedStartDate = date
                                    selectedEndDate = date
                                }

                                else -> {
                                    selectedEndDate = date
                                    selectingEndDate = false
                                }
                            }
                        },
                    )
                }
                Spacer(modifier = Modifier.height(DeepWorkSpacing.Large))
                Row(horizontalArrangement = Arrangement.spacedBy(DeepWorkSpacing.Small)) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = MaterialTheme.shapes.small,
                    ) {
                        Text("CANCEL", style = MaterialTheme.typography.labelMedium)
                    }
                    Button(
                        onClick = { onRangeSelected(selectedStartDate, selectedEndDate) },
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = MaterialTheme.shapes.small,
                    ) {
                        Text("APPLY", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}

@Composable
private fun HistoryCalendarMonth(
    month: YearMonth,
    maximumSelectableDate: LocalDate,
    selectedStartDate: LocalDate,
    selectedEndDate: LocalDate,
    onDateSelected: (LocalDate) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth()) {
            WEEKDAY_LABELS.forEach { weekday ->
                Text(
                    text = weekday,
                    modifier = Modifier.weight(1f),
                    color = MutedGray,
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelMedium,
                )
            }
        }
        Spacer(modifier = Modifier.height(DeepWorkSpacing.Small))
        month.calendarSlots().chunked(DAYS_PER_WEEK).forEach { week ->
            Row(modifier = Modifier.fillMaxWidth()) {
                week.forEach { date ->
                    if (date == null) {
                        Spacer(modifier = Modifier.weight(1f).aspectRatio(1f))
                    } else {
                        HistoryCalendarDay(
                            date = date,
                            isEnabled = !date.isAfter(maximumSelectableDate),
                            isSelectedStart = date == selectedStartDate,
                            isSelectedEnd = date == selectedEndDate,
                            isInSelectedRange =
                                !date.isBefore(selectedStartDate) && !date.isAfter(selectedEndDate),
                            onClick = { onDateSelected(date) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RowScope.HistoryCalendarDay(
    date: LocalDate,
    isEnabled: Boolean,
    isSelectedStart: Boolean,
    isSelectedEnd: Boolean,
    isInSelectedRange: Boolean,
    onClick: () -> Unit,
) {
    val isSelectedEdge = isSelectedStart || isSelectedEnd
    val backgroundColor =
        when {
            isSelectedEdge -> White
            isInSelectedRange -> NearBlack
            else -> Color.Transparent
        }
    val contentColor =
        when {
            !isEnabled -> MutedGray.copy(alpha = 0.45f)
            isSelectedEdge -> Black
            else -> SoftWhite
        }
    Box(
        modifier =
            Modifier
                .weight(1f)
                .aspectRatio(1f)
                .padding(2.dp)
                .clip(CircleShape)
                .background(backgroundColor)
                .clickable(enabled = isEnabled, onClick = onClick)
                .semantics { contentDescription = date.toString() },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = date.dayOfMonth.toString(),
            color = contentColor,
            style = MaterialTheme.typography.labelMedium,
        )
    }
}

@Composable
private fun HistoryInsightsSection(uiState: HistoryUiState) {
    Text(
        text = "INSIGHTS",
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.labelMedium,
    )
    Spacer(modifier = Modifier.height(DeepWorkSpacing.XSmall))
    Text(
        text = uiState.periodLabel,
        style = MaterialTheme.typography.labelMedium,
    )
    Spacer(modifier = Modifier.height(DeepWorkSpacing.Large))
    if (uiState.isLoading) {
        Text(
            text = "Loading your history...",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyLarge,
        )
        return
    }

    Row(modifier = Modifier.fillMaxWidth()) {
        HistoryMetric(
            label = "AVERAGE SESSION",
            value =
                uiState.metrics.averageSessionDurationMs?.let(HistoryDurationFormatter::format)
                    ?: "--",
            modifier = Modifier.weight(1f),
        )
        Spacer(modifier = Modifier.width(DeepWorkSpacing.Large))
        HistoryMetric(
            label = "BLOCKED ATTEMPTS",
            value = uiState.metrics.blockedAttemptCount.toString(),
            modifier = Modifier.weight(1f),
        )
    }
    uiState.comparison?.let { comparison ->
        Spacer(modifier = Modifier.height(DeepWorkSpacing.Large))
        Text(
            text = comparison.label,
            color = comparisonColor(comparison.direction),
            style = MaterialTheme.typography.labelMedium,
        )
    }
    Spacer(modifier = Modifier.height(DeepWorkSpacing.XLarge))
    HistoryGoalOutcomesSection(metrics = uiState.metrics)
    Spacer(modifier = Modifier.height(DeepWorkSpacing.XLarge))
    HistoryReflectionInsightsSection(metrics = uiState.metrics)
    Spacer(modifier = Modifier.height(DeepWorkSpacing.XLarge))
    HistoryStreakSection(streak = uiState.streak)
}

@Composable
private fun HistorySessionsOverview(
    uiState: HistoryUiState,
    onOpenSession: (String) -> Unit,
) {
    if (uiState.isLoading) {
        Text(
            text = "Loading your history...",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyLarge,
        )
        return
    }

    Row(modifier = Modifier.fillMaxWidth()) {
        HistoryMetric(
            label = "FOCUSED",
            value = HistoryDurationFormatter.format(uiState.metrics.focusedDurationMs),
            modifier = Modifier.weight(1f),
        )
        Spacer(modifier = Modifier.width(DeepWorkSpacing.Medium))
        HistoryMetric(
            label = "PROTECTED",
            value = HistoryDurationFormatter.format(uiState.metrics.protectedDurationMs),
            modifier = Modifier.weight(1f),
        )
        Spacer(modifier = Modifier.width(DeepWorkSpacing.Medium))
        HistoryMetric(
            label = "SESSIONS",
            value = uiState.metrics.sessionCount.toString(),
            modifier = Modifier.weight(1f),
        )
    }
    Spacer(modifier = Modifier.height(DeepWorkSpacing.XLarge))
    HistorySessionsSection(
        uiState = uiState,
        onOpenSession = onOpenSession,
    )
}

@Composable
private fun HistoryGoalOutcomesSection(metrics: HistoryMetrics) {
    Text(
        text = "GOAL OUTCOMES",
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.labelMedium,
    )
    Spacer(modifier = Modifier.height(DeepWorkSpacing.Large))
    Row(modifier = Modifier.fillMaxWidth()) {
        HistoryMetric(
            label = "ACCOMPLISHED",
            value = "${metrics.accomplishedGoalCount} / ${metrics.sessionCount}",
            modifier = Modifier.weight(1f),
        )
        Spacer(modifier = Modifier.width(DeepWorkSpacing.Large))
        HistoryMetric(
            label = "PARTLY ACCOMPLISHED",
            value = "${metrics.partialGoalCount} / ${metrics.sessionCount}",
            modifier = Modifier.weight(1f),
        )
    }
    Spacer(modifier = Modifier.height(DeepWorkSpacing.Large))
    Row(modifier = Modifier.fillMaxWidth()) {
        HistoryMetric(
            label = "NOT ACCOMPLISHED",
            value = "${metrics.notAccomplishedGoalCount} / ${metrics.sessionCount}",
            modifier = Modifier.weight(1f),
        )
        Spacer(modifier = Modifier.width(DeepWorkSpacing.Large))
        HistoryMetric(
            label = "NOT REFLECTED",
            value = "${metrics.unreflectedSessionCount} / ${metrics.sessionCount}",
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun HistoryReflectionInsightsSection(metrics: HistoryMetrics) {
    val insights = metrics.reflectionInsights
    Text(
        text = "REFLECTION INSIGHTS",
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.labelMedium,
    )
    Spacer(modifier = Modifier.height(DeepWorkSpacing.XSmall))
    Text(
        text = "${metrics.reflectedSessionCount} / ${metrics.sessionCount} REFLECTED",
        style = MaterialTheme.typography.labelMedium,
    )
    Spacer(modifier = Modifier.height(DeepWorkSpacing.Large))
    Text(
        text = "SELF-REPORTED DISTRACTIONS",
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.labelMedium,
    )
    Spacer(modifier = Modifier.height(DeepWorkSpacing.XSmall))
    Text(
        text =
            "0: ${insights.zeroDistractionCount}  |  1: ${insights.oneDistractionCount}  |  " +
                "2-3: ${insights.twoToThreeDistractionCount}  |  4+: ${insights.fourPlusDistractionCount}",
        style = MaterialTheme.typography.bodyLarge,
    )
    Spacer(modifier = Modifier.height(DeepWorkSpacing.Large))
    Text(
        text = "MOST COMMON REPORTED DISTRACTION",
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.labelMedium,
    )
    Spacer(modifier = Modifier.height(DeepWorkSpacing.XSmall))
    val mostCommonDistraction = insights.mostCommonDistraction
    Text(
        text =
            if (mostCommonDistraction == null) {
                "No distraction source reported yet."
            } else {
                "$mostCommonDistraction in ${insights.mostCommonDistractionCount} " +
                    "${if (insights.mostCommonDistractionCount == 1) "reflection" else "reflections"}."
            },
        style = MaterialTheme.typography.bodyLarge,
    )
}

@Composable
private fun HistoryStreakSection(streak: HistoryStreak) {
    Text(
        text = "STREAK",
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.labelMedium,
    )
    Spacer(modifier = Modifier.height(DeepWorkSpacing.Large))
    Row(modifier = Modifier.fillMaxWidth()) {
        HistoryMetric(
            label = "CURRENT",
            value = "${streak.currentDays} ${if (streak.currentDays == 1) "DAY" else "DAYS"}",
            modifier = Modifier.weight(1f),
        )
        Spacer(modifier = Modifier.width(DeepWorkSpacing.Large))
        HistoryMetric(
            label = "LONGEST",
            value = "${streak.longestDays} ${if (streak.longestDays == 1) "DAY" else "DAYS"}",
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun HistorySessionsSection(
    uiState: HistoryUiState,
    onOpenSession: (String) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = "SESSIONS",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelMedium,
        )
        Text(
            text = "${uiState.sessions.size}",
            style = MaterialTheme.typography.labelMedium,
        )
    }
    Spacer(modifier = Modifier.height(DeepWorkSpacing.Medium))
    if (!uiState.isLoading && uiState.sessions.isEmpty()) {
        Text(
            text = "No sessions in this period yet.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyLarge,
        )
    } else {
        uiState.sessions.forEach { session ->
            HistorySessionRow(
                session = session,
                onClick = { onOpenSession(session.id) },
            )
        }
    }
}

private fun YearMonth.calendarSlots(): List<LocalDate?> {
    val startOffset = atDay(1).dayOfWeek.mondayFirstIndex()
    val dates = List(startOffset) { null } + (1..lengthOfMonth()).map(::atDay)
    return dates + List((DAYS_PER_WEEK - dates.size % DAYS_PER_WEEK) % DAYS_PER_WEEK) { null }
}

private fun DayOfWeek.mondayFirstIndex(): Int = value - 1

private fun YearMonth.monthOffsetFrom(firstMonth: YearMonth): Int =
    ((year - firstMonth.year) * MONTHS_PER_YEAR) + monthValue - firstMonth.monthValue

private fun YearMonth.monthCountThrough(lastMonth: YearMonth): Int = lastMonth.monthOffsetFrom(this) + 1

private fun LocalDate.rangeLabel(endDate: LocalDate): String =
    "${format(RANGE_DATE_FORMATTER)} - ${endDate.format(RANGE_DATE_FORMATTER)}".uppercase()

private fun comparisonColor(direction: HistoryComparisonDirection): Color =
    when (direction) {
        HistoryComparisonDirection.UP -> ProtectionGreen
        HistoryComparisonDirection.DOWN -> ProtectionRed
        HistoryComparisonDirection.SAME -> SoftWhite
    }

private val FILTER_BUTTON_PADDING = PaddingValues(horizontal = DeepWorkSpacing.Medium)
private val MONTH_FORMATTER = DateTimeFormatter.ofPattern("MMMM uuuu")
private val RANGE_DATE_FORMATTER = DateTimeFormatter.ofPattern("d MMM uuuu")
private val WEEKDAY_LABELS = listOf("M", "T", "W", "T", "F", "S", "S")
private const val DAYS_PER_WEEK = 7
private const val MONTHS_PER_YEAR = 12
