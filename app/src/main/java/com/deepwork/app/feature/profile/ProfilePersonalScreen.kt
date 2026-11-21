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
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.deepwork.app.core.ui.components.CompactTextField
import com.deepwork.app.core.ui.components.DeepWorkScreenHeader
import com.deepwork.app.core.ui.components.deepWorkScreenContentPadding
import com.deepwork.app.core.ui.theme.DeepWorkSpacing
import com.deepwork.app.core.ui.theme.NearBlack
import com.deepwork.app.domain.model.ThemeMode

@Composable
fun ProfilePersonalScreen(viewModel: ProfileViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    val settings = uiState.settings
    var nameInput by remember(settings.userName) { mutableStateOf(settings.userName.orEmpty()) }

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
            Text(text = "Personal", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(DeepWorkSpacing.XSmall))
            Text(
                text = "A few details to make Deep Work feel like yours.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyLarge,
            )

            Spacer(modifier = Modifier.height(DeepWorkSpacing.XLarge))
            ProfileLabeledField(
                icon = Icons.Outlined.Person,
                label = "Your name",
                value = nameInput,
                placeholder = "Optional",
                onValueChange = { nameInput = it },
                onDone = { viewModel.updateName(nameInput) },
                keyboardType = KeyboardType.Text,
            )

            Spacer(modifier = Modifier.height(DeepWorkSpacing.XXLarge))
            Text(
                text = "APPEARANCE",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelMedium,
            )
            Spacer(modifier = Modifier.height(DeepWorkSpacing.Small))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(DeepWorkSpacing.Small),
            ) {
                ProfileThemeButton(
                    label = "Dark",
                    selected = settings.themeMode == ThemeMode.DARK,
                    onClick = { viewModel.updateTheme(ThemeMode.DARK) },
                    modifier = Modifier.weight(1f),
                    icon = Icons.Outlined.DarkMode,
                )
                ProfileThemeButton(
                    label = "System",
                    selected = settings.themeMode == ThemeMode.SYSTEM,
                    onClick = { viewModel.updateTheme(ThemeMode.SYSTEM) },
                    modifier = Modifier.weight(1f),
                    icon = Icons.Outlined.LightMode,
                )
            }
        }
    }
}

@Composable
private fun ProfileThemeButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
) {
    if (selected) {
        Button(
            onClick = onClick,
            modifier = modifier.height(52.dp),
            shape = MaterialTheme.shapes.small,
        ) {
            androidx.compose.material3.Icon(icon, contentDescription = null)
            Spacer(modifier = Modifier.height(0.dp))
            Text(label, modifier = Modifier.padding(start = DeepWorkSpacing.Small))
        }
    } else {
        OutlinedButton(
            onClick = onClick,
            modifier = modifier.height(52.dp),
            shape = MaterialTheme.shapes.small,
        ) {
            androidx.compose.material3.Icon(icon, contentDescription = null)
            Text(label, modifier = Modifier.padding(start = DeepWorkSpacing.Small))
        }
    }
}

@Composable
private fun ProfileLabeledField(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    placeholder: String,
    onValueChange: (String) -> Unit,
    onDone: () -> Unit,
    keyboardType: KeyboardType,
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
                placeholder = placeholder,
                keyboardType = keyboardType,
                onDone = onDone,
            )
        }
    }
}
