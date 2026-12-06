package com.deepwork.app.feature.history

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.deepwork.app.core.ui.components.DeepWorkScreenHeader
import com.deepwork.app.core.ui.theme.DeepWorkSpacing
import com.deepwork.app.core.ui.theme.Graphite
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
                    .verticalScroll(rememberScrollState()),
        ) {
            DeepWorkScreenHeader(
                featureName = "SESSION DETAILS",
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = DeepWorkSpacing.Large)
                        .padding(top = DeepWorkSpacing.Medium),
            )
            Spacer(modifier = Modifier.height(DeepWorkSpacing.XLarge))
            when {
                uiState.isLoading ->
                    Text(
                        text = "Loading session...",
                        modifier = Modifier.padding(horizontal = DeepWorkSpacing.Large),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyLarge,
                    )

                uiState.session == null ->
                    Text(
                        text = "This session is no longer available.",
                        modifier = Modifier.padding(horizontal = DeepWorkSpacing.Large),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyLarge,
                    )

                else -> {
                    val session = requireNotNull(uiState.session)
                    Column(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(horizontal = DeepWorkSpacing.Large, vertical = DeepWorkSpacing.Medium),
                    ) {
                        Text(
                            text = "Goal",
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
                        Spacer(modifier = Modifier.height(DeepWorkSpacing.XSmall))
                        HistorySessionStatusSummary(session = session)
                    }
                    Spacer(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .background(Graphite),
                    )
                    Column(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(horizontal = DeepWorkSpacing.Large, vertical = DeepWorkSpacing.Medium),
                    ) {
                        Text(
                            text = "Time",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.labelMedium,
                        )
                        Spacer(modifier = Modifier.height(DeepWorkSpacing.Medium))
                        HistorySessionDetailRow(
                            label = "Actual duration",
                            value = session.actualDurationMs?.let(HistoryDurationFormatter::format) ?: "--",
                        )
                        HistorySessionDetailRow(
                            label = "Planned duration",
                            value = HistoryDurationFormatter.format(session.plannedDurationMs),
                        )
                        HistorySessionDetailRow(
                            label = "Blocked attempts",
                            value = session.blockedAttemptCount.toString(),
                            showDivider = false,
                        )
                    }
                    Spacer(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .background(Graphite),
                    )
                    Column(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(horizontal = DeepWorkSpacing.Large, vertical = DeepWorkSpacing.Medium),
                    ) {
                        Text(
                            text = "Reflection",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.labelMedium,
                        )
                        Spacer(modifier = Modifier.height(DeepWorkSpacing.Medium))
                        if (session.goalOutcome == null) {
                            Text(
                                text = "No reflection recorded for this session.",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodyLarge,
                            )
                        } else {
                            HistorySessionDetailRow(
                                label = "Goal outcome",
                                value = session.goalOutcome.historyLabel(),
                            )
                            HistorySessionDetailRow(
                                label = "Distractions",
                                value = session.distractionBucket?.historyLabel() ?: "--",
                            )
                            HistorySessionDetailRow(
                                label = "Reported distractions",
                                value =
                                    session.distractionCategories
                                        .ifEmpty { listOf("None reported") }
                                        .joinToString(),
                                showDivider = false,
                            )
                        }
                    }
                }
            }
        }
    }
}
