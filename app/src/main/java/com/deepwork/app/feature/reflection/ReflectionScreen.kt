package com.deepwork.app.feature.reflection

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.deepwork.app.core.ui.components.DeepWorkScreenHeader
import com.deepwork.app.core.ui.components.deepWorkScreenContentPadding
import com.deepwork.app.core.ui.theme.Black
import com.deepwork.app.core.ui.theme.DeepWorkSpacing
import com.deepwork.app.core.ui.theme.Graphite
import com.deepwork.app.core.ui.theme.NearBlack
import com.deepwork.app.core.ui.theme.White
import com.deepwork.app.domain.model.DistractionBucket
import com.deepwork.app.domain.model.GoalOutcome

@Composable
fun ReflectionScreen(
    uiState: ReflectionUiState,
    onGoalOutcomeSelected: (GoalOutcome) -> Unit,
    onDistractionBucketSelected: (DistractionBucket) -> Unit,
    onDistractionCategoryToggled: (String) -> Unit,
    onOtherDistractionChanged: (String) -> Unit,
    onSubmit: () -> Unit,
    onSkip: () -> Unit,
    onReturnToFocus: () -> Unit,
) {
    val otherInputFocusRequester = remember { FocusRequester() }
    val otherInputBringIntoViewRequester = remember { BringIntoViewRequester() }
    var shouldFocusOtherInput by rememberSaveable { mutableStateOf(false) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = NearBlack,
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .deepWorkScreenContentPadding(),
        ) {
            DeepWorkScreenHeader(featureName = "REFLECTION")
            when {
                uiState.isLoading -> {
                    Spacer(modifier = Modifier.height(DeepWorkSpacing.XXLarge))
                    Text(
                        text = "Preparing your reflection...",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }

                !uiState.isReflectionAvailable -> {
                    Spacer(modifier = Modifier.height(DeepWorkSpacing.XXLarge))
                    Text(
                        text = "This reflection is already saved.",
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Spacer(modifier = Modifier.height(DeepWorkSpacing.Medium))
                    Text(
                        text = "Your session is ready whenever you want to begin another one.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Button(
                        onClick = onReturnToFocus,
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = MaterialTheme.shapes.small,
                        colors =
                            ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                            ),
                    ) {
                        Text("Back to Focus", style = MaterialTheme.typography.labelMedium)
                    }
                }

                else -> {
                    Column(
                        modifier =
                            Modifier
                                .weight(1f)
                                .verticalScroll(rememberScrollState())
                                .padding(top = DeepWorkSpacing.XXLarge),
                    ) {
                        Text(
                            text = "How did it go?",
                            style = MaterialTheme.typography.headlineLarge,
                        )
                        Spacer(modifier = Modifier.height(DeepWorkSpacing.Medium))
                        Text(
                            text = uiState.goal,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodyLarge,
                        )
                        Spacer(modifier = Modifier.height(DeepWorkSpacing.XLarge))
                        Text(
                            text = "GOAL OUTCOME",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.labelMedium,
                        )
                        Spacer(modifier = Modifier.height(DeepWorkSpacing.Small))
                        Row(horizontalArrangement = Arrangement.spacedBy(DeepWorkSpacing.Small)) {
                            GoalOutcome.entries.forEach { outcome ->
                                val selected = uiState.goalOutcome == outcome
                                if (selected) {
                                    Button(
                                        onClick = { onGoalOutcomeSelected(outcome) },
                                        modifier = Modifier.weight(1f).height(48.dp),
                                        shape = MaterialTheme.shapes.small,
                                    ) {
                                        Text(
                                            text =
                                                when (outcome) {
                                                    GoalOutcome.ACCOMPLISHED -> "Yes"
                                                    GoalOutcome.PARTIAL -> "Partly"
                                                    GoalOutcome.NOT_ACCOMPLISHED -> "No"
                                                },
                                            style = MaterialTheme.typography.labelMedium,
                                        )
                                    }
                                } else {
                                    OutlinedButton(
                                        onClick = { onGoalOutcomeSelected(outcome) },
                                        modifier = Modifier.weight(1f).height(48.dp),
                                        shape = MaterialTheme.shapes.small,
                                    ) {
                                        Text(
                                            text =
                                                when (outcome) {
                                                    GoalOutcome.ACCOMPLISHED -> "Yes"
                                                    GoalOutcome.PARTIAL -> "Partly"
                                                    GoalOutcome.NOT_ACCOMPLISHED -> "No"
                                                },
                                            style = MaterialTheme.typography.labelMedium,
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(DeepWorkSpacing.XLarge))
                        Text(
                            text = "DISTRACTIONS",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.labelMedium,
                        )
                        Spacer(modifier = Modifier.height(DeepWorkSpacing.Small))
                        Row(horizontalArrangement = Arrangement.spacedBy(DeepWorkSpacing.Small)) {
                            DistractionBucket.entries.forEach { bucket ->
                                val selected = uiState.distractionBucket == bucket
                                OutlinedButton(
                                    onClick = { onDistractionBucketSelected(bucket) },
                                    modifier = Modifier.weight(1f),
                                    shape = MaterialTheme.shapes.small,
                                    border = BorderStroke(1.dp, if (selected) White else Graphite),
                                    contentPadding = PaddingValues(horizontal = 2.dp, vertical = 0.dp),
                                    colors =
                                        ButtonDefaults.outlinedButtonColors(
                                            containerColor = if (selected) White else Black,
                                            contentColor =
                                                if (selected) {
                                                    Black
                                                } else {
                                                    MaterialTheme.colorScheme.onSurface
                                                },
                                        ),
                                ) {
                                    Text(
                                        text =
                                            when (bucket) {
                                                DistractionBucket.ZERO -> "0"
                                                DistractionBucket.ONE -> "1"
                                                DistractionBucket.TWO_THREE -> "2-3"
                                                DistractionBucket.FOUR_PLUS -> "4+"
                                            },
                                        maxLines = 1,
                                        softWrap = false,
                                        style = MaterialTheme.typography.labelMedium,
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(DeepWorkSpacing.XLarge))
                        Text(
                            text = "What pulled you away? (optional)",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.labelMedium,
                        )
                        Spacer(modifier = Modifier.height(DeepWorkSpacing.Small))
                        listOf(
                            listOf("Phone", "Social media"),
                            listOf("Messages", "Other apps"),
                            listOf("People", "Thoughts"),
                            listOf("Other"),
                        ).forEach { rowCategories ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(DeepWorkSpacing.Small),
                            ) {
                                rowCategories.forEach { category ->
                                    FilterChip(
                                        selected = category in uiState.distractionCategories,
                                        onClick = {
                                            if (
                                                category == OTHER_CATEGORY &&
                                                category !in uiState.distractionCategories
                                            ) {
                                                shouldFocusOtherInput = true
                                            }
                                            onDistractionCategoryToggled(category)
                                        },
                                        colors =
                                            FilterChipDefaults.filterChipColors(
                                                containerColor = Black,
                                                labelColor = White,
                                                selectedContainerColor = White,
                                                selectedLabelColor = Black,
                                            ),
                                        label = {
                                            Text(
                                                text = category,
                                                modifier = Modifier.fillMaxWidth(),
                                                textAlign = TextAlign.Center,
                                                maxLines = 1,
                                            )
                                        },
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                                repeat(2 - rowCategories.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                            Spacer(modifier = Modifier.height(DeepWorkSpacing.XSmall))
                        }
                        if (OTHER_CATEGORY in uiState.distractionCategories) {
                            OutlinedTextField(
                                value = uiState.otherDistraction,
                                onValueChange = onOtherDistractionChanged,
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .bringIntoViewRequester(otherInputBringIntoViewRequester)
                                        .focusRequester(otherInputFocusRequester),
                                label = { Text("What else?") },
                                singleLine = true,
                                colors =
                                    OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = White,
                                        unfocusedBorderColor = Graphite,
                                        focusedLabelColor = White,
                                    ),
                            )
                            LaunchedEffect(shouldFocusOtherInput) {
                                if (shouldFocusOtherInput) {
                                    otherInputBringIntoViewRequester.bringIntoView()
                                    otherInputFocusRequester.requestFocus()
                                    shouldFocusOtherInput = false
                                }
                            }
                        }
                    }
                    uiState.errorMessage?.let { message ->
                        Text(
                            text = message,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyLarge,
                        )
                        Spacer(modifier = Modifier.height(DeepWorkSpacing.Small))
                    }
                    TextButton(
                        onClick = onSkip,
                        enabled = !uiState.isSaving,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = if (uiState.isRePrompt) "Dismiss" else "Skip for now",
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }
                    Spacer(modifier = Modifier.height(DeepWorkSpacing.Small))
                    Button(
                        onClick = onSubmit,
                        enabled = uiState.canSubmit,
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = MaterialTheme.shapes.small,
                        colors =
                            ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                            ),
                    ) {
                        Text(
                            text = if (uiState.isSaving) "Saving" else "Save reflection",
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }
                }
            }
        }
    }
}

private const val OTHER_CATEGORY = "Other"
