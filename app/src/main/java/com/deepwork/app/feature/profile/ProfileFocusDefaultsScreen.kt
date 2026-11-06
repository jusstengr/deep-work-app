package com.deepwork.app.feature.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.DoNotDisturbOn
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.deepwork.app.core.ui.components.CompactTextField
import com.deepwork.app.core.ui.components.CompactToggle
import com.deepwork.app.core.ui.components.DeepWorkScreenHeader
import com.deepwork.app.core.ui.components.deepWorkScreenContentPadding
import com.deepwork.app.core.ui.theme.DeepWorkSpacing
import com.deepwork.app.core.ui.theme.NearBlack

@Composable
fun ProfileFocusDefaultsScreen(viewModel: ProfileViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    val settings = uiState.settings
    var defaultDurationInput by remember(settings.defaultDurationMinutes) {
        mutableStateOf(settings.defaultDurationMinutes.toString())
    }
    var quickBlockDurationInput by remember(settings.quickBlockDefaultDurationMinutes) {
        mutableStateOf(settings.quickBlockDefaultDurationMinutes.toString())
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
            DeepWorkScreenHeader(featureName = "PROFILE")
            Spacer(modifier = Modifier.height(DeepWorkSpacing.XLarge))
            Text(text = "Focus defaults", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(DeepWorkSpacing.XSmall))
            Text(
                text = "Applied when you start a new session or Quick Block.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyLarge,
            )

            Spacer(modifier = Modifier.height(DeepWorkSpacing.XLarge))
            ProfileNumberField(
                icon = Icons.Outlined.Timer,
                label = "DEFAULT DEEP WORK MINUTES",
                value = defaultDurationInput,
                onValueChange = { value ->
                    defaultDurationInput = value.filter(Char::isDigit).take(MAX_DURATION_DIGITS)
                    defaultDurationInput.toIntOrNull()?.takeIf(::isValidDuration)?.let(viewModel::updateDefaultDuration)
                },
            )
            Spacer(modifier = Modifier.height(DeepWorkSpacing.Large))
            ProfileNumberField(
                icon = Icons.Outlined.Bolt,
                label = "DEFAULT QUICK BLOCK MINUTES",
                value = quickBlockDurationInput,
                onValueChange = { value ->
                    quickBlockDurationInput = value.filter(Char::isDigit).take(MAX_DURATION_DIGITS)
                    quickBlockDurationInput
                        .toIntOrNull()
                        ?.takeIf(::isValidDuration)
                        ?.let(viewModel::updateQuickBlockDefaultDuration)
                },
            )

            Spacer(modifier = Modifier.height(DeepWorkSpacing.XXLarge))
            ProfileToggleRow(
                icon = Icons.Outlined.DoNotDisturbOn,
                title = "DO NOT DISTURB BY DEFAULT",
                subtitle = "Use your phone's Do Not Disturb preferences for new sessions.",
                checked = settings.notificationProtectionDefault,
                onCheckedChange = viewModel::updateNotificationProtectionDefault,
            )
        }
    }
}

@Composable
private fun ProfileNumberField(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(DeepWorkSpacing.Medium)) {
        androidx.compose.material3.Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.height(24.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelMedium,
            )
            Spacer(modifier = Modifier.height(DeepWorkSpacing.Small))
            CompactTextField(
                value = value,
                onValueChange = onValueChange,
                placeholder = label,
                keyboardType = KeyboardType.Number,
                trailingText = "MIN",
            )
        }
    }
}

@Composable
private fun ProfileToggleRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        androidx.compose.material3.Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.height(24.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Column(
            modifier = Modifier.weight(1f).padding(start = DeepWorkSpacing.Medium),
            verticalArrangement = Arrangement.spacedBy(DeepWorkSpacing.XSmall),
        ) {
            Text(text = title, style = MaterialTheme.typography.labelMedium)
            Text(
                text = subtitle,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        CompactToggle(checked = checked, onCheckedChange = onCheckedChange)
    }
}

private fun isValidDuration(minutes: Int): Boolean = minutes in MIN_DURATION_MINUTES..MAX_DURATION_MINUTES

private const val MAX_DURATION_DIGITS = 4
private const val MIN_DURATION_MINUTES = 1
private const val MAX_DURATION_MINUTES = 24 * 60
