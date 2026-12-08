package com.deepwork.app.feature.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DoNotDisturbOn
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.deepwork.app.core.ui.components.DeepWorkScreenHeader
import com.deepwork.app.core.ui.components.DeepWorkSectionDivider
import com.deepwork.app.core.ui.theme.DeepWorkSpacing
import com.deepwork.app.core.ui.theme.NearBlack
import com.deepwork.app.core.ui.theme.ProtectionGreen
import com.deepwork.app.core.ui.theme.ProtectionRed

@Composable
fun ProfileProtectionScreen(
    viewModel: ProfileViewModel,
    onOpenAccessibilityConsent: () -> Unit,
    onOpenDndAccess: () -> Unit,
    onOpenOemGuidance: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsState()
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer =
            LifecycleEventObserver { _, event ->
                if (event == Lifecycle.Event.ON_RESUME) {
                    viewModel.refreshProtectionStatus()
                }
            }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = NearBlack,
    ) {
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
                        .padding(horizontal = DeepWorkSpacing.Large)
                        .padding(top = DeepWorkSpacing.Medium),
            ) {
                DeepWorkScreenHeader(featureName = "PROFILE")
                Spacer(modifier = Modifier.height(DeepWorkSpacing.XLarge))
                Text(text = "Set up focus support", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(DeepWorkSpacing.XLarge))
            }

            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = DeepWorkSpacing.Large, vertical = DeepWorkSpacing.Medium),
            ) {
                Text(
                    text = "Permissions",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelMedium,
                )
                Spacer(modifier = Modifier.height(DeepWorkSpacing.Small))
                ProfileProtectionStatusRow(
                    icon = Icons.Outlined.Security,
                    title = "App blocking",
                    available = uiState.accessibilityAccessGranted,
                    onAction = onOpenAccessibilityConsent,
                )
                Spacer(modifier = Modifier.height(2.dp))
                ProfileProtectionStatusRow(
                    icon = Icons.Outlined.DoNotDisturbOn,
                    title = "Do Not Disturb",
                    available = uiState.dndAccessGranted,
                    onAction = onOpenDndAccess,
                )
            }

            DeepWorkSectionDivider()

            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = DeepWorkSpacing.Large, vertical = DeepWorkSpacing.Medium),
            ) {
                Text(
                    text = "Device guidance",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelMedium,
                )
                Spacer(modifier = Modifier.height(DeepWorkSpacing.Small))
                ProfileSettingsRow(
                    icon = Icons.Outlined.Settings,
                    title = "Improve reliability",
                    showIconContainer = false,
                    showDivider = false,
                    verticalPadding = DeepWorkSpacing.Small,
                    onClick = onOpenOemGuidance,
                )
            }
        }
    }
}

@Composable
private fun ProfileProtectionStatusRow(
    icon: ImageVector,
    title: String,
    available: Boolean,
    onAction: () -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .then(
                    if (available) {
                        Modifier
                    } else {
                        Modifier.clickable(role = Role.Button, onClick = onAction)
                    },
                ).padding(vertical = DeepWorkSpacing.Small),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = title,
            modifier = Modifier.weight(1f).padding(start = DeepWorkSpacing.Medium),
            style = MaterialTheme.typography.titleMedium,
        )
        if (available) {
            Box(
                modifier =
                    Modifier
                        .size(8.dp)
                        .background(ProtectionGreen, CircleShape)
                        .semantics { contentDescription = "$title ready" },
            )
        } else {
            Text(
                text = "Grant access",
                color = ProtectionRed,
                style = MaterialTheme.typography.labelMedium,
            )
        }
    }
}
