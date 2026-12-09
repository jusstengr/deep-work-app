package com.deepwork.app.feature.focus

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.deepwork.app.core.ui.components.CompactTextField
import com.deepwork.app.core.ui.components.CompactToggle
import com.deepwork.app.core.ui.components.DeepWorkScreenHeader
import com.deepwork.app.core.ui.components.DeepWorkScreenSurface
import com.deepwork.app.core.ui.components.ProtectionPreconditionDialog
import com.deepwork.app.core.ui.components.SelectableOptionRow
import com.deepwork.app.core.ui.components.SlideToConfirm
import com.deepwork.app.core.ui.components.deepWorkScreenContentPadding
import com.deepwork.app.core.ui.theme.Black
import com.deepwork.app.core.ui.theme.DeepWorkSpacing
import com.deepwork.app.core.ui.theme.Graphite
import com.deepwork.app.core.ui.theme.White
import kotlinx.coroutines.flow.collect

@Composable
fun SessionSetupScreen(
    viewModel: SessionSetupViewModel,
    onOpenActiveSession: () -> Unit,
    onManageBlockedApps: () -> Unit,
    onOpenAppBlockingRepair: () -> Unit,
    onOpenDndAccess: () -> Unit,
    onRequestNotificationPermission: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsState()
    val customDurationFocusRequester = remember { FocusRequester() }
    val customDurationBringIntoViewRequester = remember { BringIntoViewRequester() }
    val scrollState = rememberScrollState()
    var shouldFocusCustomDuration by rememberSaveable { mutableStateOf(false) }
    var showAppBlockingSheet by rememberSaveable { mutableStateOf(false) }
    var enableAppBlockingAfterSheet by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(viewModel) {
        viewModel.navigation.collect { navigation ->
            if (navigation == SessionSetupNavigation.ActiveSession) {
                onOpenActiveSession()
            }
        }
    }

    DeepWorkScreenSurface {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .deepWorkScreenContentPadding(),
        ) {
            DeepWorkScreenHeader(featureName = "DEEP WORK")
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
                label = { Text("Goal") },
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
            SelectableOptionRow(
                options = SessionDurationSelection.entries,
                selectedOption = uiState.durationSelection,
                optionLabel = SessionDurationSelection::label,
                onOptionSelected = { selection ->
                    if (selection == SessionDurationSelection.CUSTOM) {
                        shouldFocusCustomDuration = true
                    }
                    viewModel.selectDuration(selection)
                },
            )
            if (uiState.durationSelection == SessionDurationSelection.CUSTOM) {
                Spacer(modifier = Modifier.height(DeepWorkSpacing.Medium))
                CompactTextField(
                    value = uiState.customDurationMinutes,
                    onValueChange = viewModel::updateCustomDuration,
                    placeholder = "Custom minutes",
                    textFieldModifier =
                        Modifier
                            .bringIntoViewRequester(customDurationBringIntoViewRequester)
                            .focusRequester(customDurationFocusRequester),
                    keyboardType = KeyboardType.Number,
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
            Text(
                text = "Focus support",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelMedium,
            )
            Spacer(modifier = Modifier.height(DeepWorkSpacing.Small))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Black,
                shape = MaterialTheme.shapes.small,
                border = BorderStroke(1.dp, Graphite),
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .clickable { showAppBlockingSheet = true }
                                .padding(horizontal = DeepWorkSpacing.Medium),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "App blocking",
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.bodyLarge,
                        )
                        Text(
                            text = "${uiState.selectedBlockedPackages.size} selected",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.labelMedium,
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Edit apps to block",
                            modifier = Modifier.padding(start = DeepWorkSpacing.Small),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        CompactToggle(
                            checked = uiState.appBlockingEnabled,
                            onCheckedChange = { enabled ->
                                if (enabled && uiState.selectedBlockedPackages.isEmpty()) {
                                    enableAppBlockingAfterSheet = true
                                    showAppBlockingSheet = true
                                } else {
                                    viewModel.setAppBlockingEnabled(enabled)
                                }
                            },
                        )
                    }
                    HorizontalDivider(color = Graphite)
                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .padding(horizontal = DeepWorkSpacing.Medium),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Do Not Disturb",
                            style = MaterialTheme.typography.bodyLarge,
                        )
                        CompactToggle(
                            checked = uiState.notificationProtectionEnabled,
                            onCheckedChange = viewModel::setNotificationProtectionEnabled,
                        )
                    }
                }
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
            SlideToConfirm(
                label = if (uiState.isStarting) "Starting session" else "Slide to start",
                onConfirmed = viewModel::startSession,
                enabled = !uiState.isStarting,
            )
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

    if (showAppBlockingSheet) {
        SessionAppBlockingSheet(
            apps = uiState.savedBlockApps,
            selectedPackageNames = uiState.selectedBlockedPackages,
            onDismiss = {
                enableAppBlockingAfterSheet = false
                showAppBlockingSheet = false
            },
            onApplySelection = { selectedPackageNames ->
                viewModel.setSelectedBlockedPackages(
                    packageNames = selectedPackageNames,
                    enableAppBlocking = enableAppBlockingAfterSheet,
                )
                enableAppBlockingAfterSheet = false
                showAppBlockingSheet = false
            },
            onManageSavedApps = {
                enableAppBlockingAfterSheet = false
                showAppBlockingSheet = false
                onManageBlockedApps()
            },
        )
    }
}
