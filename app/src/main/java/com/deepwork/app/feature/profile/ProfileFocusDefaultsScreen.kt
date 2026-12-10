package com.deepwork.app.feature.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.deepwork.app.core.ui.components.CompactToggle
import com.deepwork.app.core.ui.components.DeepWorkScreenHeader
import com.deepwork.app.core.ui.components.DeepWorkScreenSurface
import com.deepwork.app.core.ui.components.DeepWorkSectionDivider
import com.deepwork.app.core.ui.components.DurationPickerBottomSheet
import com.deepwork.app.core.ui.components.DurationPresetSelector
import com.deepwork.app.core.ui.components.deepWorkScreenContentPadding
import com.deepwork.app.core.ui.theme.Black
import com.deepwork.app.core.ui.theme.DeepWorkSpacing
import com.deepwork.app.core.ui.theme.Graphite

@Composable
fun ProfileFocusDefaultsScreen(viewModel: ProfileViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    val settings = uiState.settings
    var editingPresetIndex by rememberSaveable { mutableIntStateOf(NO_PRESET_SELECTED) }
    var editingQuickBlockPreset by rememberSaveable { mutableStateOf(false) }

    DeepWorkScreenSurface {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
        ) {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .deepWorkScreenContentPadding(),
            ) {
                DeepWorkScreenHeader(featureName = "PROFILE")
                Spacer(modifier = Modifier.height(DeepWorkSpacing.XLarge))
                Text(text = "Focus defaults", style = MaterialTheme.typography.titleLarge)

                Spacer(modifier = Modifier.height(DeepWorkSpacing.XLarge))
                DurationPresetGroup(
                    title = "Deep Work",
                    presetMinutes = settings.deepWorkPresetMinutes,
                    onPresetSelected = { index ->
                        editingQuickBlockPreset = false
                        editingPresetIndex = index
                    },
                )
                Spacer(modifier = Modifier.height(DeepWorkSpacing.Large))
                DurationPresetGroup(
                    title = "Quick Block",
                    presetMinutes = settings.quickBlockPresetMinutes,
                    onPresetSelected = { index ->
                        editingQuickBlockPreset = true
                        editingPresetIndex = index
                    },
                )
                Spacer(modifier = Modifier.height(DeepWorkSpacing.Large))
            }

            DeepWorkSectionDivider()

            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = DeepWorkSpacing.Large,
                            vertical = DeepWorkSpacing.Large,
                        ),
            ) {
                Text(
                    text = "Focus support",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelMedium,
                )
                Spacer(modifier = Modifier.height(DeepWorkSpacing.Small))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = Black,
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(1.dp, Graphite),
                ) {
                    Column {
                        FocusSupportDefaultRow(
                            title = "App blocking by default",
                            checked = settings.appBlockingDefault,
                            onCheckedChange = viewModel::updateAppBlockingDefault,
                        )
                        androidx.compose.material3.HorizontalDivider(color = Graphite)
                        FocusSupportDefaultRow(
                            title = "Do Not Disturb by default",
                            checked = settings.notificationProtectionDefault,
                            onCheckedChange = viewModel::updateNotificationProtectionDefault,
                        )
                    }
                }
            }
        }
    }

    if (editingPresetIndex != NO_PRESET_SELECTED) {
        val presetMinutes =
            if (editingQuickBlockPreset) {
                settings.quickBlockPresetMinutes
            } else {
                settings.deepWorkPresetMinutes
            }
        val initialDurationMinutes = presetMinutes.getOrElse(editingPresetIndex) { MIN_DURATION_MINUTES }
        DurationPickerBottomSheet(
            initialDurationMinutes = initialDurationMinutes,
            title = if (editingQuickBlockPreset) "Quick Block preset" else "Deep Work preset",
            onDismiss = { editingPresetIndex = NO_PRESET_SELECTED },
            onDurationSelected = { minutes ->
                if (editingQuickBlockPreset) {
                    viewModel.updateQuickBlockPreset(editingPresetIndex, minutes)
                } else {
                    viewModel.updateDeepWorkPreset(editingPresetIndex, minutes)
                }
                editingPresetIndex = NO_PRESET_SELECTED
            },
        )
    }
}

@Composable
private fun DurationPresetGroup(
    title: String,
    presetMinutes: List<Int>,
    onPresetSelected: (Int) -> Unit,
) {
    Text(
        text = title,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.labelMedium,
    )
    Spacer(modifier = Modifier.height(DeepWorkSpacing.Small))
    DurationPresetSelector(
        presetMinutes = presetMinutes,
        selectedPresetIndex = null,
        isCustomDurationSelected = false,
        onPresetSelected = onPresetSelected,
        onCustomSelected = {},
        showCustomOption = false,
    )
}

@Composable
private fun FocusSupportDefaultRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(horizontal = DeepWorkSpacing.Medium),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyLarge,
        )
        CompactToggle(checked = checked, onCheckedChange = onCheckedChange)
    }
}

private const val NO_PRESET_SELECTED = -1
private const val MIN_DURATION_MINUTES = 5
