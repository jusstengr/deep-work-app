package com.deepwork.app.feature.block

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.unit.dp
import com.deepwork.app.core.ui.components.DeepWorkScreenHeader
import com.deepwork.app.core.ui.components.ManageAppsButton
import com.deepwork.app.core.ui.components.ProtectionIndicatorTone
import com.deepwork.app.core.ui.components.SelectableAppList
import com.deepwork.app.core.ui.components.SlideToConfirm
import com.deepwork.app.core.ui.components.deepWorkScreenContentPadding
import com.deepwork.app.core.ui.theme.Black
import com.deepwork.app.core.ui.theme.DeepWorkSpacing
import com.deepwork.app.core.ui.theme.Graphite
import com.deepwork.app.core.ui.theme.NearBlack
import com.deepwork.app.core.ui.theme.White
import com.deepwork.app.domain.model.ProtectionHealth
import kotlinx.coroutines.flow.collect

@Composable
fun QuickBlockScreen(
    viewModel: QuickBlockViewModel,
    onManageApps: () -> Unit,
    onOpenAppBlockingRepair: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsState()
    val customDurationFocusRequester = remember { FocusRequester() }
    val customDurationBringIntoViewRequester = remember { BringIntoViewRequester() }
    var shouldFocusCustomDuration by rememberSaveable { mutableStateOf(false) }
    val hasActiveQuickBlock = uiState.activeQuickBlocks.isNotEmpty()
    val isBlockingReady = uiState.appBlockingHealth?.health == ProtectionHealth.ACTIVE
    val status =
        when {
            hasActiveQuickBlock && isBlockingReady -> "BLOCKING ACTIVE"
            isBlockingReady -> "BLOCKING READY"
            else -> "CHECK PROTECTION"
        }

    LaunchedEffect(viewModel) {
        viewModel.navigationEvents.collect { navigation ->
            when (navigation) {
                QuickBlockNavigation.ACCESSIBILITY_CONSENT -> onOpenAppBlockingRepair()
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
                    .verticalScroll(rememberScrollState())
                    .deepWorkScreenContentPadding(),
        ) {
            DeepWorkScreenHeader(
                featureName = "QUICK BLOCK",
                protectionStatus = status,
                protectionTone =
                    if (isBlockingReady) {
                        ProtectionIndicatorTone.PROTECTED
                    } else {
                        ProtectionIndicatorTone.UNPROTECTED
                    },
            )
            Spacer(modifier = Modifier.height(DeepWorkSpacing.XLarge))
            Text(
                text = "Block distractions for now.",
                style = MaterialTheme.typography.titleLarge,
            )
            Spacer(modifier = Modifier.height(DeepWorkSpacing.Large))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "BLOCKED APPS",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelMedium,
                )
                Text(
                    text = "${uiState.savedApps.size} SAVED",
                    style = MaterialTheme.typography.labelMedium,
                )
            }
            Spacer(modifier = Modifier.height(DeepWorkSpacing.Small))
            if (uiState.savedApps.isEmpty()) {
                Text(
                    text = "NO SAVED APPS YET",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelMedium,
                )
                Spacer(modifier = Modifier.height(DeepWorkSpacing.Small))
                ManageAppsButton(
                    onClick = onManageApps,
                    height = 48.dp,
                )
            } else {
                SelectableAppList(
                    apps = uiState.savedApps,
                    selectedPackageNames = uiState.selectedPackageNames,
                    onToggleApp = viewModel::toggleApp,
                    enabled = !hasActiveQuickBlock,
                )
                Spacer(modifier = Modifier.height(DeepWorkSpacing.Small))
                ManageAppsButton(onClick = onManageApps)
            }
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
                    text = "${uiState.durationMinutes ?: 0} MIN",
                    style = MaterialTheme.typography.labelMedium,
                )
            }
            Spacer(modifier = Modifier.height(DeepWorkSpacing.Small))
            Row(horizontalArrangement = Arrangement.spacedBy(DeepWorkSpacing.Small)) {
                QuickBlockDurationSelection.entries.forEach { selection ->
                    val isSelected = uiState.durationSelection == selection
                    OutlinedButton(
                        onClick = {
                            if (selection == QuickBlockDurationSelection.CUSTOM) {
                                shouldFocusCustomDuration = true
                            }
                            viewModel.selectDuration(selection)
                        },
                        enabled = !hasActiveQuickBlock,
                        modifier = Modifier.weight(1f),
                        shape = MaterialTheme.shapes.small,
                        border = BorderStroke(1.dp, if (isSelected) White else Graphite),
                        contentPadding = PaddingValues(horizontal = 2.dp, vertical = 0.dp),
                        colors =
                            ButtonDefaults.outlinedButtonColors(
                                containerColor = if (isSelected) White else Black,
                                contentColor = if (isSelected) Black else White,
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
            if (uiState.durationSelection == QuickBlockDurationSelection.CUSTOM && !hasActiveQuickBlock) {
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
            if (hasActiveQuickBlock) {
                Spacer(modifier = Modifier.height(DeepWorkSpacing.XLarge))
                Text(
                    text = "BLOCKING ACTIVE",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelMedium,
                )
                Spacer(modifier = Modifier.height(DeepWorkSpacing.Small))
                Text(
                    text = uiState.activeQuickBlockRemainingTime.orEmpty(),
                    style = MaterialTheme.typography.displayLarge,
                )
                Spacer(modifier = Modifier.height(DeepWorkSpacing.XSmall))
                Text(
                    text = "REMAINING",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelMedium,
                )
                Spacer(modifier = Modifier.height(DeepWorkSpacing.Large))
                val appCount = uiState.activeQuickBlockAppCount
                Text(
                    text = "$appCount ${if (appCount == 1) "APP" else "APPS"} BLOCKED",
                    style = MaterialTheme.typography.labelMedium,
                )
            } else {
                Spacer(modifier = Modifier.height(DeepWorkSpacing.Large))
                Text(
                    text = "Blocked apps stay blocked until the time ends.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyLarge,
                )
                Spacer(modifier = Modifier.height(DeepWorkSpacing.Medium))
                uiState.startError?.let { error ->
                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    Spacer(modifier = Modifier.height(DeepWorkSpacing.Medium))
                }
                SlideToConfirm(
                    label = if (uiState.isStarting) "STARTING QUICK BLOCK" else "SLIDE TO BLOCK",
                    onConfirmed = viewModel::startQuickBlock,
                    enabled =
                        !uiState.isStarting &&
                            uiState.selectedPackageNames.isNotEmpty() &&
                            (uiState.durationMinutes ?: 0) > 0,
                )
            }
        }
    }
}
