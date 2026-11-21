package com.deepwork.app.feature.quitfriction

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.deepwork.app.core.ui.components.DeepWorkScreenHeader
import com.deepwork.app.core.ui.components.TypedPhraseField
import com.deepwork.app.core.ui.components.deepWorkScreenContentPadding
import com.deepwork.app.core.ui.theme.DeepWorkSpacing
import com.deepwork.app.core.ui.theme.Graphite
import com.deepwork.app.core.ui.theme.NearBlack
import com.deepwork.app.core.ui.theme.White

@Composable
fun QuitFrictionScreen(
    uiState: QuitFrictionUiState,
    onReasonChange: (String) -> Unit,
    onContinueFromReason: () -> Unit,
    onConfirmationPhraseChange: (String) -> Unit,
    onBeginCountdown: () -> Unit,
    onQuitSession: () -> Unit,
    onReturnToSession: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = NearBlack,
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .imePadding()
                    .deepWorkScreenContentPadding(),
        ) {
            DeepWorkScreenHeader(
                featureName = "DEEP WORK",
                protectionStatus = uiState.headerProtectionStatus?.label,
                protectionTone = uiState.headerProtectionStatus?.indicatorTone,
            )
            Column(
                modifier =
                    Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
            ) {
                Spacer(modifier = Modifier.height(DeepWorkSpacing.XLarge))
                when {
                    uiState.isLoading -> {
                        Text(
                            text = "Preparing your session...",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodyLarge,
                        )
                    }

                    !uiState.isSessionAvailable -> {
                        Column {
                            Text(
                                text = "This session is no longer active.",
                                style = MaterialTheme.typography.titleLarge,
                            )
                            Spacer(modifier = Modifier.height(DeepWorkSpacing.Medium))
                            Text(
                                text = "Return to your Focus screen to begin another session.",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodyLarge,
                            )
                        }
                    }

                    uiState.step == QuitFrictionStep.REASON -> {
                        Column {
                            Text(
                                text = "Before you end this session",
                                style = MaterialTheme.typography.headlineLarge,
                            )
                            Spacer(modifier = Modifier.height(DeepWorkSpacing.Medium))
                            Text(
                                text = "What is making you want to stop?",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodyLarge,
                            )
                            Spacer(modifier = Modifier.height(DeepWorkSpacing.XXLarge))
                            OutlinedTextField(
                                value = uiState.quitReason,
                                onValueChange = onReasonChange,
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text("Why are you quitting?") },
                                minLines = 3,
                                maxLines = 3,
                                colors =
                                    OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = White,
                                        unfocusedBorderColor = Graphite,
                                        focusedLabelColor = White,
                                    ),
                            )
                        }
                    }

                    uiState.step == QuitFrictionStep.CONFIRMATION -> {
                        Column {
                            Text(
                                text = "Make this a deliberate choice.",
                                style = MaterialTheme.typography.headlineLarge,
                            )
                            Spacer(modifier = Modifier.height(DeepWorkSpacing.Medium))
                            Text(
                                text = "Type the phrase below to continue.",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodyLarge,
                            )
                            Spacer(modifier = Modifier.height(DeepWorkSpacing.XXLarge))
                            Text(
                                text = QuitFrictionUiState.REQUIRED_PHRASE,
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                            )
                            Spacer(modifier = Modifier.height(DeepWorkSpacing.Medium))
                            TypedPhraseField(
                                value = uiState.confirmationPhrase,
                                onValueChange = onConfirmationPhraseChange,
                            )
                        }
                    }

                    else -> {
                        Column {
                            Text(
                                text = "Take a minute.",
                                style = MaterialTheme.typography.headlineLarge,
                            )
                            Spacer(modifier = Modifier.height(DeepWorkSpacing.Medium))
                            Text(
                                text = "Your session is still running. You can return to it at any time.",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodyLarge,
                            )
                            Spacer(modifier = Modifier.height(DeepWorkSpacing.XXLarge))
                            Text(
                                text = formatCountdown(uiState.remainingCountdownSeconds),
                                style = MaterialTheme.typography.displayLarge,
                            )
                            Spacer(modifier = Modifier.height(DeepWorkSpacing.Small))
                            Text(
                                text = "Quit session unlocks when this ends",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.labelMedium,
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(DeepWorkSpacing.XLarge))
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                uiState.errorMessage?.let { message ->
                    Text(
                        text = message,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    Spacer(modifier = Modifier.height(DeepWorkSpacing.Medium))
                }
                when (uiState.step) {
                    QuitFrictionStep.REASON ->
                        Button(
                            onClick = onContinueFromReason,
                            enabled = uiState.canContinueFromReason,
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            shape = MaterialTheme.shapes.small,
                            colors =
                                ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary,
                                ),
                        ) {
                            Text("Continue", style = MaterialTheme.typography.labelMedium)
                        }

                    QuitFrictionStep.CONFIRMATION ->
                        Button(
                            onClick = onBeginCountdown,
                            enabled = uiState.canBeginCountdown,
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            shape = MaterialTheme.shapes.small,
                            colors =
                                ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary,
                                ),
                        ) {
                            Text("Continue", style = MaterialTheme.typography.labelMedium)
                        }

                    QuitFrictionStep.COUNTDOWN ->
                        Button(
                            onClick = onQuitSession,
                            enabled = uiState.canQuit,
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            shape = MaterialTheme.shapes.small,
                            colors =
                                ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary,
                                ),
                        ) {
                            Text(
                                text = if (uiState.isQuitting) "Ending session" else "Quit session",
                                style = MaterialTheme.typography.labelMedium,
                            )
                        }
                }
                Spacer(modifier = Modifier.height(DeepWorkSpacing.Medium))
                OutlinedButton(
                    onClick = onReturnToSession,
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = MaterialTheme.shapes.small,
                ) {
                    Text("Go back to my session", style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

private fun formatCountdown(totalSeconds: Int): String {
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "%02d:%02d".format(minutes, seconds)
}
