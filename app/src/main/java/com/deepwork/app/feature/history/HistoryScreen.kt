package com.deepwork.app.feature.history

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.History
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
            initialPage = HistoryViewMode.INSIGHTS.ordinal,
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
                Spacer(modifier = Modifier.height(DeepWorkSpacing.Medium))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.History,
                        contentDescription = null,
                        modifier =
                            Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Graphite)
                                .padding(13.dp),
                        tint = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "Focus history",
                        modifier = Modifier.padding(start = DeepWorkSpacing.Medium),
                        style = MaterialTheme.typography.titleLarge,
                    )
                }
                Spacer(modifier = Modifier.height(DeepWorkSpacing.Medium))
                HistoryViewModeRow(
                    selectedView = HistoryViewMode.entries[pagerState.currentPage],
                    onViewSelected = { view ->
                        scope.launch {
                            pagerState.animateScrollToPage(view.ordinal)
                        }
                    },
                )
                Spacer(modifier = Modifier.height(DeepWorkSpacing.Medium))
                HistoryFilterRow(
                    selectedFilter = uiState.selectedFilter,
                    onFilterSelected = { filter ->
                        viewModel.selectFilter(filter)
                        showCustomRangePicker = filter == HistoryFilter.CUSTOM
                    },
                )
                if (uiState.selectedFilter == HistoryFilter.CUSTOM) {
                    Spacer(modifier = Modifier.height(DeepWorkSpacing.Small))
                    Text(
                        text = uiState.periodLabel,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
                Spacer(modifier = Modifier.height(DeepWorkSpacing.Medium))
            }
            HistorySectionGap()
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f).fillMaxWidth(),
            ) { page ->
                Column(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(bottom = DeepWorkSpacing.Medium),
                ) {
                    when (HistoryViewMode.entries[page]) {
                        HistoryViewMode.SESSIONS ->
                            HistorySessionsView(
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
            modifier = Modifier.height(48.dp).padding(DeepWorkSpacing.XSmall),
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
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Graphite,
        shape = MaterialTheme.shapes.small,
    ) {
        Row(
            modifier = Modifier.height(44.dp).padding(DeepWorkSpacing.XSmall),
        ) {
            HistoryFilter.entries.forEach { filter ->
                val selected = selectedFilter == filter
                Box(
                    modifier =
                        Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(MaterialTheme.shapes.small)
                            .background(if (selected) White else Color.Transparent)
                            .clickable(onClick = { onFilterSelected(filter) }),
                    contentAlignment = Alignment.Center,
                ) {
                    if (filter == HistoryFilter.CUSTOM) {
                        Icon(
                            imageVector = Icons.Outlined.CalendarMonth,
                            contentDescription = "Choose custom date range",
                            modifier = Modifier.size(22.dp),
                            tint = if (selected) Black else SoftWhite,
                        )
                    } else {
                        Text(
                            text = filter.label,
                            color = if (selected) Black else SoftWhite,
                            style = MaterialTheme.typography.labelMedium,
                        )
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
                    text = "Select date range",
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
                        Text("Cancel", style = MaterialTheme.typography.labelMedium)
                    }
                    Button(
                        onClick = { onRangeSelected(selectedStartDate, selectedEndDate) },
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = MaterialTheme.shapes.small,
                    ) {
                        Text("Apply", style = MaterialTheme.typography.labelMedium)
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
    if (uiState.isLoading) {
        HistoryContentSection {
            Text(
                text = "Loading your history...",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyLarge,
            )
        }
        return
    }

    HistoryContentSection {
        HistoryStreakSection(streak = uiState.streak)
    }
    HistorySectionGap()
    HistoryContentSection {
        HistoryPeriodSummarySection(uiState = uiState)
    }
    HistorySectionGap()
    HistoryContentSection {
        HistorySessionHabitsSection(metrics = uiState.metrics)
    }
    HistorySectionGap()
    HistoryContentSection {
        HistoryGoalOutcomesSection(metrics = uiState.metrics)
    }
    HistorySectionGap()
    HistoryContentSection {
        HistoryReflectionInsightsSection(metrics = uiState.metrics)
    }
}

@Composable
private fun HistorySessionsView(
    uiState: HistoryUiState,
    onOpenSession: (String) -> Unit,
) {
    if (uiState.isLoading) {
        HistoryContentSection {
            Text(
                text = "Loading your history...",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyLarge,
            )
        }
        return
    }

    HistoryContentSection {
        HistorySessionsSection(
            uiState = uiState,
            onOpenSession = onOpenSession,
        )
    }
}

@Composable
private fun HistoryPeriodSummarySection(uiState: HistoryUiState) {
    HistorySectionTitle(title = uiState.periodLabel)
    Spacer(modifier = Modifier.height(DeepWorkSpacing.Medium))
    Row(modifier = Modifier.fillMaxWidth()) {
        HistoryMetric(
            label = "Focused time",
            value = HistoryDurationFormatter.format(uiState.metrics.focusedDurationMs),
            modifier = Modifier.weight(1f),
        )
        Spacer(modifier = Modifier.width(DeepWorkSpacing.Medium))
        HistoryMetric(
            label = "Protected time",
            value = HistoryDurationFormatter.format(uiState.metrics.protectedDurationMs),
            modifier = Modifier.weight(1f),
        )
        Spacer(modifier = Modifier.width(DeepWorkSpacing.Medium))
        HistoryMetric(
            label = "Sessions",
            value = uiState.metrics.sessionCount.toString(),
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
}

@Composable
private fun HistorySessionHabitsSection(metrics: HistoryMetrics) {
    HistorySectionTitle(title = "Session habits")
    Spacer(modifier = Modifier.height(DeepWorkSpacing.Medium))
    Row(modifier = Modifier.fillMaxWidth()) {
        HistoryMetric(
            label = "Average session",
            value = metrics.averageSessionDurationMs?.let(HistoryDurationFormatter::format) ?: "--",
            modifier = Modifier.weight(1f),
        )
        Spacer(modifier = Modifier.width(DeepWorkSpacing.Large))
        HistoryMetric(
            label = "Blocked attempts",
            value = metrics.blockedAttemptCount.toString(),
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun HistoryGoalOutcomesSection(metrics: HistoryMetrics) {
    HistorySectionTitle(title = "Goal outcomes")
    Spacer(modifier = Modifier.height(DeepWorkSpacing.Small))
    val largestOutcomeGroup =
        maxOf(
            metrics.accomplishedGoalCount,
            metrics.partialGoalCount,
            metrics.notAccomplishedGoalCount,
            metrics.unreflectedSessionCount,
            1,
        )
    HistoryDistributionRow(
        label = "Accomplished",
        count = metrics.accomplishedGoalCount,
        largestCount = largestOutcomeGroup,
        totalCount = metrics.sessionCount,
    )
    HistoryDistributionRow(
        label = "Partly accomplished",
        count = metrics.partialGoalCount,
        largestCount = largestOutcomeGroup,
        totalCount = metrics.sessionCount,
    )
    HistoryDistributionRow(
        label = "Not accomplished",
        count = metrics.notAccomplishedGoalCount,
        largestCount = largestOutcomeGroup,
        totalCount = metrics.sessionCount,
    )
    HistoryDistributionRow(
        label = "Not reflected",
        count = metrics.unreflectedSessionCount,
        largestCount = largestOutcomeGroup,
        totalCount = metrics.sessionCount,
    )
}

@Composable
private fun HistoryReflectionInsightsSection(metrics: HistoryMetrics) {
    val insights = metrics.reflectionInsights
    HistorySectionTitle(title = "Reflection insights")
    Spacer(modifier = Modifier.height(DeepWorkSpacing.XSmall))
    Text(
        text = "${metrics.reflectedSessionCount} of ${metrics.sessionCount} sessions reflected",
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.bodyLarge,
    )
    Spacer(modifier = Modifier.height(DeepWorkSpacing.Large))
    Text(
        text = "Reported distractions",
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.labelMedium,
    )
    Spacer(modifier = Modifier.height(DeepWorkSpacing.Small))
    val largestDistractionGroup =
        maxOf(
            insights.zeroDistractionCount,
            insights.oneDistractionCount,
            insights.twoToThreeDistractionCount,
            insights.fourPlusDistractionCount,
            1,
        )
    HistoryDistributionRow(
        label = "None",
        count = insights.zeroDistractionCount,
        largestCount = largestDistractionGroup,
        totalCount = metrics.reflectedSessionCount,
    )
    HistoryDistributionRow(
        label = "One",
        count = insights.oneDistractionCount,
        largestCount = largestDistractionGroup,
        totalCount = metrics.reflectedSessionCount,
    )
    HistoryDistributionRow(
        label = "2-3",
        count = insights.twoToThreeDistractionCount,
        largestCount = largestDistractionGroup,
        totalCount = metrics.reflectedSessionCount,
    )
    HistoryDistributionRow(
        label = "4+",
        count = insights.fourPlusDistractionCount,
        largestCount = largestDistractionGroup,
        totalCount = metrics.reflectedSessionCount,
    )
    Spacer(modifier = Modifier.height(DeepWorkSpacing.Large))
    Text(
        text = "Most common distraction",
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.labelMedium,
    )
    Spacer(modifier = Modifier.height(DeepWorkSpacing.XSmall))
    val mostCommonDistraction = insights.mostCommonDistraction
    Text(
        text = mostCommonDistraction ?: "No distraction reported yet.",
        style = MaterialTheme.typography.bodyLarge,
    )
    if (mostCommonDistraction != null) {
        Spacer(modifier = Modifier.height(DeepWorkSpacing.XSmall))
        Text(
            text =
                "Reported in ${insights.mostCommonDistractionCount} " +
                    if (insights.mostCommonDistractionCount == 1) "reflection" else "reflections",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelMedium,
        )
    }
}

@Composable
private fun HistoryDistributionRow(
    label: String,
    count: Int,
    largestCount: Int,
    totalCount: Int,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = label,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelMedium,
            )
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = "$count/$totalCount",
                style = MaterialTheme.typography.labelMedium,
            )
        }
        Spacer(modifier = Modifier.height(DeepWorkSpacing.XSmall))
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(Graphite),
        ) {
            if (count > 0) {
                Box(
                    modifier =
                        Modifier
                            .fillMaxWidth(count.toFloat() / largestCount)
                            .fillMaxHeight()
                            .background(SoftWhite),
                )
            }
        }
        Spacer(modifier = Modifier.height(DeepWorkSpacing.Small))
    }
}

@Composable
private fun HistoryStreakSection(streak: HistoryStreak) {
    HistorySectionTitle(title = "Streak")
    Spacer(modifier = Modifier.height(DeepWorkSpacing.Medium))
    Row(modifier = Modifier.fillMaxWidth()) {
        HistoryMetric(
            label = "Current",
            value = "${streak.currentDays} ${if (streak.currentDays == 1) "day" else "days"}",
            modifier = Modifier.weight(1f),
        )
        Spacer(modifier = Modifier.width(DeepWorkSpacing.Large))
        HistoryMetric(
            label = "Longest",
            value = "${streak.longestDays} ${if (streak.longestDays == 1) "day" else "days"}",
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun HistorySessionsSection(
    uiState: HistoryUiState,
    onOpenSession: (String) -> Unit,
) {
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

@Composable
private fun HistorySectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleLarge,
    )
}

@Composable
private fun HistoryContentSection(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(horizontal = DeepWorkSpacing.Large, vertical = DeepWorkSpacing.Medium),
        content = content,
    )
}

@Composable
private fun HistorySectionGap() {
    Spacer(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(5.dp)
                .background(Graphite),
    )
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
    "${format(RANGE_DATE_FORMATTER)} - ${endDate.format(RANGE_DATE_FORMATTER)}"

private fun comparisonColor(direction: HistoryComparisonDirection): Color =
    when (direction) {
        HistoryComparisonDirection.UP -> ProtectionGreen
        HistoryComparisonDirection.DOWN -> ProtectionRed
        HistoryComparisonDirection.SAME -> SoftWhite
    }

private val MONTH_FORMATTER = DateTimeFormatter.ofPattern("MMMM uuuu")
private val RANGE_DATE_FORMATTER = DateTimeFormatter.ofPattern("d MMM uuuu")
private val WEEKDAY_LABELS = listOf("M", "T", "W", "T", "F", "S", "S")
private const val DAYS_PER_WEEK = 7
private const val MONTHS_PER_YEAR = 12
