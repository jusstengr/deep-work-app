package com.deepwork.app.feature.profile

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.deepwork.app.core.ui.components.DeepWorkScreenHeader
import com.deepwork.app.core.ui.components.TypedPhraseField
import com.deepwork.app.core.ui.components.deepWorkScreenContentPadding
import com.deepwork.app.core.ui.theme.DeepWorkSpacing
import com.deepwork.app.core.ui.theme.MutedGray
import com.deepwork.app.core.ui.theme.NearBlack
import com.deepwork.app.core.ui.theme.ProtectionRed

@Composable
fun ProfileDataAndPrivacyScreen(
    viewModel: ProfileViewModel,
    appVersion: String,
    onExportDiagnostics: () -> Unit,
    onOpenPrivacy: () -> Unit,
    onOpenTerms: () -> Unit,
    onDataDeleted: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsState()
    var showDeleteConfirmation by rememberSaveable { mutableStateOf(false) }
    var deleteConfirmationPhrase by rememberSaveable { mutableStateOf("") }
    val dismissDeleteConfirmation = {
        showDeleteConfirmation = false
        deleteConfirmationPhrase = ""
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
            Text(text = "Data & privacy", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(DeepWorkSpacing.XSmall))
            Text(
                text = "Everything stays on this device unless you choose to share diagnostics.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyLarge,
            )

            Spacer(modifier = Modifier.height(DeepWorkSpacing.XXLarge))
            Text(
                text = "YOUR DATA",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelMedium,
            )
            Spacer(modifier = Modifier.height(DeepWorkSpacing.Small))
            ProfileSettingsRow(
                icon = Icons.Outlined.FileUpload,
                title = "Export diagnostics",
                subtitle = "Create a local support log to share manually",
                onClick = onExportDiagnostics,
            )

            Spacer(modifier = Modifier.height(DeepWorkSpacing.XLarge))
            Text(
                text = "LEGAL",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelMedium,
            )
            Spacer(modifier = Modifier.height(DeepWorkSpacing.Small))
            ProfileSettingsRow(
                icon = Icons.Outlined.PrivacyTip,
                title = "Privacy policy",
                subtitle = "How Deep Work handles local data and accessibility",
                onClick = onOpenPrivacy,
            )
            ProfileSettingsRow(
                icon = Icons.Outlined.Gavel,
                title = "Terms",
                subtitle = "How focus support works on your device",
                onClick = onOpenTerms,
            )

            Spacer(modifier = Modifier.height(DeepWorkSpacing.XLarge))
            Text(
                text = "DANGER ZONE",
                color = ProtectionRed,
                style = MaterialTheme.typography.labelMedium,
            )
            Spacer(modifier = Modifier.height(DeepWorkSpacing.Small))
            ProfileSettingsRow(
                icon = Icons.Outlined.DeleteOutline,
                title = "Delete all data",
                subtitle = "Remove your sessions, apps, diagnostics, and settings from this device",
                onClick = {
                    deleteConfirmationPhrase = ""
                    showDeleteConfirmation = true
                },
            )
            Spacer(modifier = Modifier.height(DeepWorkSpacing.Large))
            Text(
                text = "VERSION $appVersion",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelMedium,
            )
        }
    }

    if (showDeleteConfirmation) {
        AlertDialog(
            onDismissRequest = dismissDeleteConfirmation,
            title = { Text("Delete all local data?") },
            text = {
                Column {
                    Text(
                        "This removes your sessions, reflections, saved apps, diagnostics, and settings. " +
                            "Any active focus protection will stop.",
                    )
                    Spacer(modifier = Modifier.height(DeepWorkSpacing.Medium))
                    Text(
                        text = "Type DELETE to continue.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    Spacer(modifier = Modifier.height(DeepWorkSpacing.Small))
                    TypedPhraseField(
                        value = deleteConfirmationPhrase,
                        onValueChange = { deleteConfirmationPhrase = it },
                        unfocusedBorderColor = MutedGray,
                    )
                }
            },
            confirmButton = {
                Button(
                    enabled =
                        deleteConfirmationPhrase == DELETE_CONFIRMATION_PHRASE && !uiState.isDeletingData,
                    onClick = {
                        dismissDeleteConfirmation()
                        viewModel.deleteAllData(onDataDeleted)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ProtectionRed),
                ) {
                    Text(if (uiState.isDeletingData) "DELETING" else "DELETE ALL DATA")
                }
            },
            dismissButton = {
                TextButton(onClick = dismissDeleteConfirmation) {
                    Text("CANCEL")
                }
            },
        )
    }
}

private const val DELETE_CONFIRMATION_PHRASE = "DELETE"
