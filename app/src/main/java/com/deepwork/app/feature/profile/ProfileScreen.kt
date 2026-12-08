package com.deepwork.app.feature.profile

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.deepwork.app.core.ui.components.DeepWorkScreenHeader
import com.deepwork.app.core.ui.components.DeepWorkSectionDivider
import com.deepwork.app.core.ui.theme.DeepWorkSpacing
import com.deepwork.app.core.ui.theme.Graphite
import com.deepwork.app.core.ui.theme.NearBlack
import com.deepwork.app.core.ui.theme.ProtectionRed

@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel,
    onOpenPersonal: () -> Unit,
    onOpenFocusDefaults: () -> Unit,
    onOpenProtection: () -> Unit,
    onManageApps: () -> Unit,
    appVersion: String,
    onExportDiagnostics: () -> Unit,
    onOpenPrivacy: () -> Unit,
    onOpenTerms: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsState()
    val lifecycleOwner = LocalLifecycleOwner.current
    val name = uiState.settings.userName?.takeIf(String::isNotBlank) ?: "Your profile"
    var showDeleteConfirmation by rememberSaveable { mutableStateOf(false) }
    var showDataDeletedConfirmation by rememberSaveable { mutableStateOf(false) }
    var deleteConfirmationPhrase by rememberSaveable { mutableStateOf("") }
    val protectionNeedsAttention = !uiState.accessibilityAccessGranted || !uiState.dndAccessGranted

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
        Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = DeepWorkSpacing.Large)
                        .padding(top = DeepWorkSpacing.Medium),
            ) {
                DeepWorkScreenHeader(featureName = "PROFILE")
                Spacer(modifier = Modifier.height(DeepWorkSpacing.Large))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.Person,
                        contentDescription = null,
                        modifier =
                            Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Graphite)
                                .padding(13.dp),
                        tint = MaterialTheme.colorScheme.onSurface,
                    )
                    Column(modifier = Modifier.padding(start = DeepWorkSpacing.Medium)) {
                        Text(text = name, style = MaterialTheme.typography.titleLarge)
                    }
                }

                Spacer(modifier = Modifier.height(DeepWorkSpacing.Medium))
                Text(
                    text = "Personal",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelMedium,
                )
                Spacer(modifier = Modifier.height(DeepWorkSpacing.Small))
                ProfileSettingsRow(
                    icon = Icons.Outlined.Person,
                    title = "Name & appearance",
                    showIconContainer = false,
                    showDivider = false,
                    verticalPadding = DeepWorkSpacing.Small,
                    onClick = onOpenPersonal,
                )
                Spacer(modifier = Modifier.height(DeepWorkSpacing.Medium))
            }

            DeepWorkSectionDivider()

            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = DeepWorkSpacing.Large, vertical = DeepWorkSpacing.Medium),
            ) {
                Text(
                    text = "Focus support",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelMedium,
                )
                Spacer(modifier = Modifier.height(DeepWorkSpacing.Small))
                ProfileSettingsRow(
                    icon = Icons.Outlined.Tune,
                    title = "Focus defaults",
                    showIconContainer = false,
                    showDivider = false,
                    verticalPadding = DeepWorkSpacing.Small,
                    onClick = onOpenFocusDefaults,
                )
                Spacer(modifier = Modifier.height(2.dp))
                ProfileSettingsRow(
                    icon = Icons.Outlined.Security,
                    title = "Protection",
                    trailingStatusColor = if (protectionNeedsAttention) ProtectionRed else null,
                    trailingStatusDescription =
                        if (protectionNeedsAttention) "Protection needs attention" else null,
                    showIconContainer = false,
                    showDivider = false,
                    verticalPadding = DeepWorkSpacing.Small,
                    onClick = onOpenProtection,
                )
                Spacer(modifier = Modifier.height(2.dp))
                ProfileSettingsRow(
                    icon = Icons.Outlined.Apps,
                    title = "Blocked apps",
                    showIconContainer = false,
                    showDivider = false,
                    verticalPadding = DeepWorkSpacing.Small,
                    onClick = onManageApps,
                )
            }

            DeepWorkSectionDivider()

            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = DeepWorkSpacing.Large)
                        .padding(vertical = DeepWorkSpacing.Medium),
            ) {
                Text(
                    text = "Data & privacy",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelMedium,
                )
                Spacer(modifier = Modifier.height(DeepWorkSpacing.Small))
                ProfileSettingsRow(
                    icon = Icons.Outlined.FileUpload,
                    title = "Export diagnostics",
                    showIconContainer = false,
                    showDivider = false,
                    verticalPadding = DeepWorkSpacing.Small,
                    onClick = onExportDiagnostics,
                )
                Spacer(modifier = Modifier.height(2.dp))
                ProfileSettingsRow(
                    icon = Icons.Outlined.PrivacyTip,
                    title = "Privacy policy",
                    showIconContainer = false,
                    showDivider = false,
                    verticalPadding = DeepWorkSpacing.Small,
                    onClick = onOpenPrivacy,
                )
                Spacer(modifier = Modifier.height(2.dp))
                ProfileSettingsRow(
                    icon = Icons.Outlined.Gavel,
                    title = "Terms",
                    showIconContainer = false,
                    showDivider = false,
                    verticalPadding = DeepWorkSpacing.Small,
                    onClick = onOpenTerms,
                )
            }

            DeepWorkSectionDivider()

            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = DeepWorkSpacing.Large)
                        .padding(vertical = DeepWorkSpacing.Medium),
            ) {
                Text(
                    text = "Danger zone",
                    color = ProtectionRed,
                    style = MaterialTheme.typography.labelMedium,
                )
                Spacer(modifier = Modifier.height(DeepWorkSpacing.Small))
                ProfileSettingsRow(
                    icon = Icons.Outlined.DeleteOutline,
                    title = "Delete all data",
                    showIconContainer = false,
                    showDivider = false,
                    verticalPadding = DeepWorkSpacing.Small,
                    onClick = {
                        deleteConfirmationPhrase = ""
                        showDeleteConfirmation = true
                    },
                )
                Spacer(modifier = Modifier.height(DeepWorkSpacing.Large))
                Text(
                    text = "Version $appVersion",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelMedium,
                )
            }
        }
    }

    if (showDeleteConfirmation) {
        DeleteAllDataDialog(
            confirmationPhrase = deleteConfirmationPhrase,
            onConfirmationPhraseChange = { deleteConfirmationPhrase = it },
            isDeleting = uiState.isDeletingData,
            onConfirm = {
                showDeleteConfirmation = false
                deleteConfirmationPhrase = ""
                viewModel.deleteAllData {
                    showDataDeletedConfirmation = true
                }
            },
            onDismiss = {
                showDeleteConfirmation = false
                deleteConfirmationPhrase = ""
            },
        )
    }

    if (showDataDeletedConfirmation) {
        DataDeletedDialog(
            onDismiss = { showDataDeletedConfirmation = false },
        )
    }
}
