package com.deepwork.app.feature.profile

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
import androidx.compose.material.icons.outlined.DoNotDisturbOn
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.deepwork.app.core.ui.components.DeepWorkScreenHeader
import com.deepwork.app.core.ui.components.deepWorkScreenContentPadding
import com.deepwork.app.core.ui.theme.DeepWorkSpacing
import com.deepwork.app.core.ui.theme.MutedGray
import com.deepwork.app.core.ui.theme.NearBlack
import com.deepwork.app.core.ui.theme.ProtectionGreen
import com.deepwork.app.core.ui.theme.ProtectionRed
import com.deepwork.app.domain.model.HealthReason
import com.deepwork.app.domain.model.ProtectionHealth

@Composable
fun ProfileProtectionScreen(
    viewModel: ProfileViewModel,
    onOpenAccessibilitySettings: () -> Unit,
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
                    .verticalScroll(rememberScrollState())
                    .deepWorkScreenContentPadding(),
        ) {
            DeepWorkScreenHeader(featureName = "PROFILE")
            Spacer(modifier = Modifier.height(DeepWorkSpacing.XLarge))
            Text(text = "Protection", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(DeepWorkSpacing.XSmall))
            Text(
                text = "Check the Android access Deep Work needs to support your focus.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyLarge,
            )

            Spacer(modifier = Modifier.height(DeepWorkSpacing.XXLarge))
            ProfileProtectionStatusRow(
                icon = Icons.Outlined.Security,
                title = "App blocking",
                detail = uiState.appBlockingHealth.profileDetail(),
                available = uiState.appBlockingHealth?.health == ProtectionHealth.ACTIVE,
                actionLabel = "Open accessibility settings",
                onAction = onOpenAccessibilitySettings,
            )
            Spacer(modifier = Modifier.height(DeepWorkSpacing.Large))
            ProfileProtectionStatusRow(
                icon = Icons.Outlined.DoNotDisturbOn,
                title = "Do Not Disturb",
                detail =
                    if (uiState.dndAccessGranted) {
                        "Permission ready for sessions that use Do Not Disturb."
                    } else {
                        "Optional. Allow access to silence notifications in sessions that use Do Not Disturb."
                    },
                available = uiState.dndAccessGranted,
                unavailableStatusLabel = "OPTIONAL",
                unavailableStatusColor = MutedGray,
                actionLabel = "Open Do Not Disturb access",
                onAction = onOpenDndAccess,
            )
            Spacer(modifier = Modifier.height(DeepWorkSpacing.Large))
            ProfileSettingsRow(
                icon = Icons.Outlined.Settings,
                title = "Device guidance",
                subtitle = "Helpful Android settings for keeping focus support reliable",
                onClick = onOpenOemGuidance,
            )
        }
    }
}

@Composable
private fun ProfileProtectionStatusRow(
    icon: ImageVector,
    title: String,
    detail: String,
    available: Boolean,
    unavailableStatusLabel: String = "NEEDS ACCESS",
    unavailableStatusColor: Color = ProtectionRed,
    actionLabel: String,
    onAction: () -> Unit,
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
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
                style = MaterialTheme.typography.labelMedium,
            )
            Text(
                text = if (available) "READY" else unavailableStatusLabel,
                color = if (available) ProtectionGreen else unavailableStatusColor,
                style = MaterialTheme.typography.labelMedium,
            )
        }
        Spacer(modifier = Modifier.height(DeepWorkSpacing.Small))
        Text(
            text = detail,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium,
        )
        if (!available) {
            Spacer(modifier = Modifier.height(DeepWorkSpacing.Medium))
            Button(
                onClick = onAction,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = MaterialTheme.shapes.small,
                colors = ButtonDefaults.buttonColors(),
            ) {
                Text(text = actionLabel, style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

private fun com.deepwork.app.domain.model.HealthSnapshot?.profileDetail(): String =
    when (this?.reason) {
        HealthReason.OK -> "Accessibility is connected and ready to block selected apps."
        HealthReason.ACCESSIBILITY_DISABLED -> "Accessibility access is turned off in Android Settings."
        HealthReason.ACCESSIBILITY_NOT_CONNECTED -> "Accessibility is enabled but Deep Work is not connected yet."
        HealthReason.CONSENT_MISSING -> "Accessibility access has not been confirmed for Deep Work."
        HealthReason.ADVANCED_PROTECTION_ENABLED ->
            "Android Advanced Protection is preventing Deep Work from confirming app blocking."

        HealthReason.FOREGROUND_SERVICE_NOT_RUNNING ->
            "Deep Work is checking the protection service before confirming availability."

        HealthReason.PROCESS_RESTARTED -> "Deep Work restarted and is checking app blocking."
        HealthReason.DND_ACCESS_MISSING,
        HealthReason.DND_FILTER_CHANGED_BY_USER,
        HealthReason.POST_NOTIFICATIONS_DENIED,
        null,
        -> "Accessibility availability is being checked."
    }
