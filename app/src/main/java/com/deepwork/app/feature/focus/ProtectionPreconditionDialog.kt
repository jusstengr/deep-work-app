package com.deepwork.app.feature.focus

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import com.deepwork.app.domain.model.HealthReason
import com.deepwork.app.domain.model.Mechanism
import com.deepwork.app.domain.usecase.ProtectionPrecondition

@Composable
fun ProtectionPreconditionDialog(
    preconditions: List<ProtectionPrecondition>,
    onContinueWithoutProtection: () -> Unit,
    onDismiss: () -> Unit,
    onOpenAppBlockingRepair: () -> Unit,
    onOpenDndAccess: () -> Unit,
    onRequestNotificationPermission: () -> Unit,
) {
    val needsAppBlockingRepair =
        preconditions.any { precondition ->
            precondition.mechanism == Mechanism.APP_BLOCKING &&
                precondition.reason != HealthReason.POST_NOTIFICATIONS_DENIED
        }
    val needsDndAccess =
        preconditions.any { precondition ->
            precondition.mechanism == Mechanism.NOTIFICATION &&
                precondition.reason == HealthReason.DND_ACCESS_MISSING
        }
    val needsNotificationPermission =
        preconditions.any { precondition ->
            precondition.reason == HealthReason.POST_NOTIFICATIONS_DENIED
        }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Protection needs attention",
                style = MaterialTheme.typography.titleLarge,
            )
        },
        text = {
            Column {
                preconditions.distinct().forEach { precondition ->
                    Text(
                        text = precondition.reason.message,
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
            }
        },
        confirmButton = {
            Column {
                Button(onClick = onContinueWithoutProtection) {
                    Text("CONTINUE WITHOUT UNAVAILABLE PROTECTION")
                }
                if (needsAppBlockingRepair) {
                    TextButton(onClick = onOpenAppBlockingRepair) {
                        Text("REPAIR APP BLOCKING")
                    }
                }
                if (needsDndAccess) {
                    TextButton(onClick = onOpenDndAccess) {
                        Text("OPEN DO NOT DISTURB ACCESS")
                    }
                }
                if (needsNotificationPermission) {
                    TextButton(onClick = onRequestNotificationPermission) {
                        Text("ALLOW PROTECTION NOTIFICATIONS")
                    }
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("ADJUST SESSION")
            }
        },
    )
}

private val HealthReason.message: String
    get() =
        when (this) {
            HealthReason.CONSENT_MISSING -> "App blocking needs your approval before this session starts."
            HealthReason.ACCESSIBILITY_DISABLED -> "App blocking is turned off in Android settings."
            HealthReason.ACCESSIBILITY_NOT_CONNECTED -> "Deep Work is still checking the app-blocking connection."
            HealthReason.ADVANCED_PROTECTION_ENABLED ->
                "Android Advanced Protection is preventing Deep Work from confirming app blocking."

            HealthReason.DND_ACCESS_MISSING ->
                "Notification protection needs Do Not Disturb access."

            HealthReason.POST_NOTIFICATIONS_DENIED ->
                "Deep Work needs notification permission to keep protection visible."

            HealthReason.DND_FILTER_CHANGED_BY_USER,
            HealthReason.FOREGROUND_SERVICE_NOT_RUNNING,
            HealthReason.PROCESS_RESTARTED,
            HealthReason.OK,
            -> "Protection is not currently confirmed."
        }
