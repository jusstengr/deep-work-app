package com.deepwork.app.feature.history

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.deepwork.app.core.ui.components.DeepWorkScreenHeader
import com.deepwork.app.core.ui.components.deepWorkScreenContentPadding
import com.deepwork.app.core.ui.theme.DeepWorkSpacing
import com.deepwork.app.core.ui.theme.NearBlack

@Composable
fun HistorySessionDetailScreen(
    sessionId: String,
    viewModel: HistorySessionDetailViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(sessionId) {
        viewModel.loadSession(sessionId)
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = NearBlack,
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .deepWorkScreenContentPadding(),
        ) {
            DeepWorkScreenHeader(featureName = "SESSION DETAILS")
            Spacer(modifier = Modifier.height(DeepWorkSpacing.XLarge))
            when {
                uiState.isLoading ->
                    Text(
                        text = "Loading session...",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyLarge,
                    )

                uiState.session == null ->
                    Text(
                        text = "This session is no longer available.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyLarge,
                    )

                else -> {
                    val session = requireNotNull(uiState.session)
                    val integrity = session.historyIntegrityLabel()
                    Text(
                        text = "GOAL",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.labelMedium,
                    )
                    Spacer(modifier = Modifier.height(DeepWorkSpacing.XSmall))
                    Text(
                        text = session.goal.ifBlank { "Untitled focus session" },
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Spacer(modifier = Modifier.height(DeepWorkSpacing.Large))
                    Text(
                        text = session.historySessionDetails(),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    Spacer(modifier = Modifier.height(DeepWorkSpacing.XLarge))
                    Row(modifier = Modifier.fillMaxWidth()) {
                        HistoryMetric(
                            label = "STATUS",
                            value = session.historyStatusLabel(),
                            modifier = Modifier.weight(1f),
                            valueStyle = MaterialTheme.typography.bodyLarge,
                            valueMaxLines = 2,
                            valueOverflow = TextOverflow.Clip,
                        )
                        Spacer(modifier = Modifier.width(DeepWorkSpacing.Large))
                        HistoryMetric(
                            label = "PROTECTION",
                            value = integrity.text,
                            modifier = Modifier.weight(1f),
                            valueStyle = MaterialTheme.typography.bodyLarge,
                            valueMaxLines = 2,
                            valueOverflow = TextOverflow.Clip,
                        )
                    }
                    Spacer(modifier = Modifier.height(DeepWorkSpacing.Large))
                    Row(modifier = Modifier.fillMaxWidth()) {
                        HistoryMetric(
                            label = "ACTUAL DURATION",
                            value = session.actualDurationMs?.let(HistoryDurationFormatter::format) ?: "--",
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(modifier = Modifier.width(DeepWorkSpacing.Large))
                        HistoryMetric(
                            label = "PLANNED DURATION",
                            value = HistoryDurationFormatter.format(session.plannedDurationMs),
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Spacer(modifier = Modifier.height(DeepWorkSpacing.Large))
                    HistoryMetric(
                        label = "BLOCKED ATTEMPTS",
                        value = session.blockedAttemptCount.toString(),
                    )
                    Spacer(modifier = Modifier.height(DeepWorkSpacing.XLarge))
                    Text(
                        text = "REFLECTION",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.labelMedium,
                    )
                    Spacer(modifier = Modifier.height(DeepWorkSpacing.Large))
                    if (session.goalOutcome == null) {
                        Text(
                            text = "No reflection recorded for this session.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodyLarge,
                        )
                    } else {
                        Row(modifier = Modifier.fillMaxWidth()) {
                            HistoryMetric(
                                label = "GOAL OUTCOME",
                                value = session.goalOutcome.historyLabel(),
                                modifier = Modifier.weight(1f),
                                valueStyle = MaterialTheme.typography.bodyLarge,
                                valueMaxLines = 2,
                                valueOverflow = TextOverflow.Clip,
                            )
                            Spacer(modifier = Modifier.width(DeepWorkSpacing.Large))
                            HistoryMetric(
                                label = "DISTRACTIONS",
                                value = session.distractionBucket?.historyLabel() ?: "--",
                                modifier = Modifier.weight(1f),
                                valueStyle = MaterialTheme.typography.bodyLarge,
                                valueMaxLines = 2,
                                valueOverflow = TextOverflow.Clip,
                            )
                        }
                        Spacer(modifier = Modifier.height(DeepWorkSpacing.Large))
                        Text(
                            text = "REPORTED DISTRACTIONS",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.labelMedium,
                        )
                        Spacer(modifier = Modifier.height(DeepWorkSpacing.XSmall))
                        Text(
                            text = session.distractionCategories.ifEmpty { listOf("None reported") }.joinToString(),
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.bodyLarge,
                        )
                    }
                }
            }
        }
    }
}
