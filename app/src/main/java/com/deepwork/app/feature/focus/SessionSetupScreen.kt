package com.deepwork.app.feature.focus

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.deepwork.app.core.ui.components.DeepWorkScreenHeader
import com.deepwork.app.core.ui.components.ProtectionIndicatorTone
import com.deepwork.app.core.ui.components.deepWorkScreenContentPadding
import com.deepwork.app.core.ui.theme.Black
import com.deepwork.app.core.ui.theme.DeepWorkSpacing
import com.deepwork.app.core.ui.theme.Graphite
import com.deepwork.app.core.ui.theme.MutedGray
import com.deepwork.app.core.ui.theme.NearBlack
import com.deepwork.app.core.ui.theme.White
import com.deepwork.app.domain.model.ProtectionHealth
import kotlinx.coroutines.flow.collect

@Composable
fun SessionSetupScreen(
    viewModel: SessionSetupViewModel,
    onOpenActiveSession: () -> Unit,
    onOpenAppBlockingRepair: () -> Unit,
    onOpenDndAccess: () -> Unit,
    onRequestNotificationPermission: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsState()
    val customDurationFocusRequester = remember { FocusRequester() }
    val customDurationBringIntoViewRequester = remember { BringIntoViewRequester() }
    val scrollState = rememberScrollState()
    var shouldFocusCustomDuration by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(viewModel) {
        viewModel.navigation.collect { navigation ->
            if (navigation == SessionSetupNavigation.ActiveSession) {
                onOpenActiveSession()
            }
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
                    .verticalScroll(scrollState)
                    .deepWorkScreenContentPadding(),
        ) {
            val isProtectionReady =
                uiState.appBlockingHealth?.health == ProtectionHealth.ACTIVE
            DeepWorkScreenHeader(
                featureName = "DEEP WORK",
                protectionStatus = if (isProtectionReady) "PROTECTION READY" else "CHECK PROTECTION",
                protectionTone =
                    if (isProtectionReady) {
                        ProtectionIndicatorTone.PROTECTED
                    } else {
                        ProtectionIndicatorTone.UNPROTECTED
                    },
            )
            Spacer(modifier = Modifier.height(DeepWorkSpacing.XLarge))
            Text(
                text = "What deserves your attention?",
                style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp, lineHeight = 28.sp),
            )
            Spacer(modifier = Modifier.height(DeepWorkSpacing.Medium))
            OutlinedTextField(
                value = uiState.goal,
                onValueChange = viewModel::updateGoal,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("GOAL") },
                placeholder = { Text("Write the outcome you want.") },
                minLines = 2,
                maxLines = 2,
                colors =
                    OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = White,
                        unfocusedBorderColor = Graphite,
                        focusedLabelColor = White,
                    ),
            )
            Spacer(modifier = Modifier.height(DeepWorkSpacing.Large))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "DURATION",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelMedium,
                )
                Text(
                    text = "${uiState.plannedDurationMinutes ?: 0} MIN",
                    style = MaterialTheme.typography.labelMedium,
                )
            }
            Spacer(modifier = Modifier.height(DeepWorkSpacing.Small))
            Row(horizontalArrangement = Arrangement.spacedBy(DeepWorkSpacing.Small)) {
                SessionDurationSelection.entries.forEach { selection ->
                    val isSelected = uiState.durationSelection == selection
                    OutlinedButton(
                        onClick = {
                            if (selection == SessionDurationSelection.CUSTOM) {
                                shouldFocusCustomDuration = true
                            }
                            viewModel.selectDuration(selection)
                        },
                        modifier = Modifier.weight(1f),
                        shape = MaterialTheme.shapes.small,
                        border = BorderStroke(1.dp, if (isSelected) White else Graphite),
                        contentPadding = PaddingValues(horizontal = 2.dp, vertical = 0.dp),
                        colors =
                            ButtonDefaults.outlinedButtonColors(
                                containerColor = if (isSelected) White else Black,
                                contentColor = if (isSelected) Black else MaterialTheme.colorScheme.onSurface,
                            ),
                    ) {
                        Text(
                            text = selection.label,
                            maxLines = 1,
                            softWrap = false,
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }
                }
            }
            if (uiState.durationSelection == SessionDurationSelection.CUSTOM) {
                Spacer(modifier = Modifier.height(DeepWorkSpacing.Medium))
                OutlinedTextField(
                    value = uiState.customDurationMinutes,
                    onValueChange = viewModel::updateCustomDuration,
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .bringIntoViewRequester(customDurationBringIntoViewRequester)
                            .focusRequester(customDurationFocusRequester),
                    label = { Text("CUSTOM MINUTES") },
                    keyboardOptions =
                        androidx.compose.foundation.text.KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                        ),
                    singleLine = true,
                    colors =
                        OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = White,
                            unfocusedBorderColor = Graphite,
                            focusedLabelColor = White,
                        ),
                )
                LaunchedEffect(shouldFocusCustomDuration) {
                    if (shouldFocusCustomDuration) {
                        customDurationBringIntoViewRequester.bringIntoView()
                        customDurationFocusRequester.requestFocus()
                        shouldFocusCustomDuration = false
                    }
                }
            }
            Spacer(modifier = Modifier.height(DeepWorkSpacing.Large))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "BLOCK FOR THIS SESSION (OPTIONAL)",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelMedium,
                )
                Text(
                    text = "${uiState.selectedBlockedPackages.size} / ${uiState.savedBlockApps.size}",
                    style = MaterialTheme.typography.labelMedium,
                )
            }
            Spacer(modifier = Modifier.height(DeepWorkSpacing.Small))
            if (uiState.savedBlockApps.isEmpty()) {
                Column {
                    Text(
                        text = "NO SAVED APPS YET",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.labelMedium,
                    )
                    Spacer(modifier = Modifier.height(DeepWorkSpacing.Small))
                    OutlinedButton(
                        onClick = {},
                        modifier = Modifier.height(48.dp),
                        shape = MaterialTheme.shapes.small,
                        border = BorderStroke(1.dp, MutedGray),
                        colors =
                            ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.onSurface,
                            ),
                    ) {
                        Text(
                            text = "ADD APPS",
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }
                }
            } else {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = Black,
                    shape = MaterialTheme.shapes.small,
                    border = BorderStroke(1.dp, Graphite),
                ) {
                    Column {
                        uiState.savedBlockApps.forEachIndexed { index, app ->
                            Row(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = DeepWorkSpacing.Medium, vertical = DeepWorkSpacing.Small),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = app.packageName,
                                    modifier = Modifier.weight(1f),
                                    style = MaterialTheme.typography.bodyLarge,
                                )
                                Switch(
                                    checked = app.packageName in uiState.selectedBlockedPackages,
                                    onCheckedChange = { viewModel.toggleBlockedPackage(app.packageName) },
                                    colors =
                                        SwitchDefaults.colors(
                                            checkedThumbColor = Black,
                                            checkedTrackColor = White,
                                        ),
                                )
                            }
                            if (index < uiState.savedBlockApps.lastIndex) {
                                HorizontalDivider(color = Graphite)
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(DeepWorkSpacing.Large))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "DO NOT DISTURB",
                    style = MaterialTheme.typography.bodyLarge,
                )
                Switch(
                    checked = uiState.notificationProtectionEnabled,
                    onCheckedChange = viewModel::setNotificationProtectionEnabled,
                    colors =
                        SwitchDefaults.colors(
                            checkedThumbColor = Black,
                            checkedTrackColor = White,
                            uncheckedThumbColor = White,
                            uncheckedTrackColor = Graphite,
                            uncheckedBorderColor = MutedGray,
                        ),
                )
            }
            Spacer(modifier = Modifier.height(DeepWorkSpacing.Large))
            uiState.startError?.let { error ->
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyLarge,
                )
                Spacer(modifier = Modifier.height(DeepWorkSpacing.Medium))
            }
            Button(
                onClick = viewModel::startSession,
                enabled = !uiState.isStarting,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = MaterialTheme.shapes.small,
                colors =
                    ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
            ) {
                Text(
                    text = if (uiState.isStarting) "STARTING" else "START SESSION",
                    style = MaterialTheme.typography.labelMedium,
                )
            }
        }
    }

    if (uiState.unavailablePreconditions.isNotEmpty()) {
        ProtectionPreconditionDialog(
            preconditions = uiState.unavailablePreconditions,
            onContinueWithoutProtection = viewModel::continueWithoutUnavailableProtection,
            onDismiss = viewModel::dismissUnavailableProtection,
            onOpenAppBlockingRepair = onOpenAppBlockingRepair,
            onOpenDndAccess = onOpenDndAccess,
            onRequestNotificationPermission = onRequestNotificationPermission,
        )
    }
}
