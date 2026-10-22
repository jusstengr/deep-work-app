package com.deepwork.app.feature.focus

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.deepwork.app.core.ui.components.DeepWorkScreenHeader
import com.deepwork.app.core.ui.components.deepWorkScreenContentPadding
import com.deepwork.app.core.ui.theme.DeepWorkSpacing
import com.deepwork.app.core.ui.theme.NearBlack

@Composable
fun ActiveSessionScreen(
    viewModel: ActiveSessionViewModel,
    fallbackSessionId: String?,
    onSessionFinished: (String) -> Unit,
    onQuitSession: (String) -> Unit,
) {
    val uiState by viewModel.uiState.collectAsState()
    var sessionId by rememberSaveable(fallbackSessionId) { mutableStateOf(fallbackSessionId) }

    LaunchedEffect(uiState.sessionId) {
        uiState.sessionId?.let { sessionId = it }
    }

    LaunchedEffect(uiState.isLoading, uiState.hasLiveSession, uiState.completedSessionId) {
        if (!uiState.isLoading && !uiState.hasLiveSession) {
            (uiState.completedSessionId ?: sessionId)?.let(onSessionFinished)
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = NearBlack,
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .deepWorkScreenContentPadding(),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            DeepWorkScreenHeader(
                featureName = "DEEP WORK",
                protectionStatus = uiState.protectionStatus?.label,
                protectionTone = uiState.protectionStatus?.indicatorTone,
            )
            Column {
                Text(
                    text = "GOAL",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelMedium,
                )
                Spacer(modifier = Modifier.height(DeepWorkSpacing.Small))
                Text(
                    text = uiState.goal,
                    style = MaterialTheme.typography.titleLarge,
                )
                Spacer(modifier = Modifier.height(DeepWorkSpacing.XXLarge))
                Text(
                    text = uiState.remainingTime,
                    style = MaterialTheme.typography.displayLarge,
                )
                Spacer(modifier = Modifier.height(DeepWorkSpacing.Small))
                Text(
                    text = "REMAINING OF ${uiState.plannedDurationLabel}",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelMedium,
                )
                uiState.protectionStatus?.detail?.let { detail ->
                    Spacer(modifier = Modifier.height(DeepWorkSpacing.Large))
                    Text(
                        text = detail,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
            }
            Column {
                Button(
                    onClick = { uiState.sessionId?.let(onQuitSession) },
                    enabled = uiState.sessionId != null,
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = MaterialTheme.shapes.small,
                    colors =
                        ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                ) {
                    Text(
                        text = "END SESSION",
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
                Spacer(modifier = Modifier.height(DeepWorkSpacing.Medium))
                Text(
                    text = "Ending early takes a few deliberate steps.",
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
        }
    }
}
