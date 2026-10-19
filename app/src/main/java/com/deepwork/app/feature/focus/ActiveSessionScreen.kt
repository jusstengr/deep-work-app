package com.deepwork.app.feature.focus

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.deepwork.app.core.ui.theme.DeepWorkSpacing
import com.deepwork.app.core.ui.theme.NearBlack

@Composable
fun ActiveSessionScreen(
    viewModel: ActiveSessionViewModel,
    onSessionFinished: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.isLoading, uiState.hasLiveSession) {
        if (!uiState.isLoading && !uiState.hasLiveSession) {
            onSessionFinished()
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
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = DeepWorkSpacing.Large, vertical = DeepWorkSpacing.XLarge),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "NOW COMMITTED",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelMedium,
            )
            Column {
                uiState.protectionStatus?.let { protectionStatus ->
                    Text(
                        text = protectionStatus.label,
                        color =
                            if (protectionStatus.isActive) {
                                MaterialTheme.colorScheme.onSurface
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                        style = MaterialTheme.typography.labelMedium,
                    )
                    Spacer(modifier = Modifier.height(DeepWorkSpacing.XXLarge))
                }
                Text(
                    text = "INTENT",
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
                uiState.protectionStatus?.let { protectionStatus ->
                    Spacer(modifier = Modifier.height(DeepWorkSpacing.Large))
                    Text(
                        text = protectionStatus.detail,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
            }
            Column {
                OutlinedButton(
                    onClick = {},
                    enabled = false,
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = MaterialTheme.shapes.small,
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
