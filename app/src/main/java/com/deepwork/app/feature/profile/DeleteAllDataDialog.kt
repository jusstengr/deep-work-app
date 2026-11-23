package com.deepwork.app.feature.profile

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.deepwork.app.core.ui.components.TypedPhraseField
import com.deepwork.app.core.ui.theme.DeepWorkSpacing
import com.deepwork.app.core.ui.theme.MutedGray
import com.deepwork.app.core.ui.theme.ProtectionRed

@Composable
fun DeleteAllDataDialog(
    confirmationPhrase: String,
    onConfirmationPhraseChange: (String) -> Unit,
    isDeleting: Boolean,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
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
                    value = confirmationPhrase,
                    onValueChange = onConfirmationPhraseChange,
                    unfocusedBorderColor = MutedGray,
                )
            }
        },
        confirmButton = {
            Button(
                enabled = confirmationPhrase == DELETE_CONFIRMATION_PHRASE && !isDeleting,
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = ProtectionRed),
            ) {
                Text(if (isDeleting) "Deleting" else "Delete all data")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
    )
}

private const val DELETE_CONFIRMATION_PHRASE = "DELETE"
