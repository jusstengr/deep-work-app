package com.deepwork.app.core.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun DurationPresetSelector(
    presetMinutes: List<Int>,
    selectedPresetIndex: Int?,
    isCustomDurationSelected: Boolean,
    onPresetSelected: (Int) -> Unit,
    onCustomSelected: () -> Unit,
    modifier: Modifier = Modifier,
    showCustomOption: Boolean = true,
) {
    val customOptionIndex = presetMinutes.size
    val options = presetMinutes.indices.toList() + if (showCustomOption) listOf(customOptionIndex) else emptyList()
    val selectedOption =
        when {
            isCustomDurationSelected && showCustomOption -> customOptionIndex
            selectedPresetIndex in presetMinutes.indices -> selectedPresetIndex
            else -> null
        }

    SelectableOptionRow(
        options = options,
        selectedOption = selectedOption,
        optionLabel = { option ->
            if (option == customOptionIndex) {
                "Custom"
            } else {
                formatDurationMinutes(presetMinutes[option])
            }
        },
        onOptionSelected = { option ->
            if (option == customOptionIndex && showCustomOption) {
                onCustomSelected()
            } else {
                onPresetSelected(option)
            }
        },
        modifier = modifier,
    )
}
