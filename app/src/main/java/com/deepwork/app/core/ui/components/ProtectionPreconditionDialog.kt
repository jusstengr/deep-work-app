package com.deepwork.app.core.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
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
    dismissLabel: String = "ADJUST SESSION",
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
    val primaryActions =
        buildList<Pair<String, () -> Unit>> {
            if (needsDndAccess) {
                add("OPEN DO NOT DISTURB ACCESS" to onOpenDndAccess)
            }
            if (needsAppBlockingRepair) {
                add("REPAIR APP BLOCKING" to onOpenAppBlockingRepair)
            }
            if (needsNotificationPermission) {
                add("ALLOW PROTECTION NOTIFICATIONS" to onRequestNotificationPermission)
            }
        }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = preconditions.title(),
                style = MaterialTheme.typography.titleLarge,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                preconditions.messages().forEach { message ->
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
            }
        },
        confirmButton = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                primaryActions.forEach { (label, onClick) ->
                    Button(
                        onClick = onClick,
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.small,
                    ) {
                        Text(label, style = MaterialTheme.typography.labelMedium)
                    }
                }
                TextButton(
                    onClick = onContinueWithoutProtection,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = preconditions.continueWithoutLabel(),
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(dismissLabel, style = MaterialTheme.typography.labelMedium)
                }
            }
        },
    )
}

private fun List<ProtectionPrecondition>.title(): String =
    when {
        hasOnly(Mechanism.NOTIFICATION, HealthReason.DND_ACCESS_MISSING) ->
            "Do Not Disturb access needed"

        hasOnly(Mechanism.APP_BLOCKING, HealthReason.CONSENT_MISSING) ->
            "App-blocking approval needed"

        hasOnly(Mechanism.APP_BLOCKING, HealthReason.ACCESSIBILITY_DISABLED) ->
            "App blocking is turned off"

        hasOnly(Mechanism.APP_BLOCKING, HealthReason.ACCESSIBILITY_NOT_CONNECTED) ->
            "App blocking is not connected"

        hasOnly(Mechanism.APP_BLOCKING, HealthReason.ADVANCED_PROTECTION_ENABLED) ->
            "App blocking is unavailable"

        hasOnly(Mechanism.NOTIFICATION, HealthReason.POST_NOTIFICATIONS_DENIED) ->
            "Notification permission needed"

        else -> "Selected protection is unavailable"
    }

private fun List<ProtectionPrecondition>.messages(): List<String> =
    if (hasOnly(Mechanism.NOTIFICATION, HealthReason.DND_ACCESS_MISSING)) {
        listOf("Allow access to silence notifications.")
    } else {
        distinct().map { precondition -> precondition.reason.message }
    }

private fun List<ProtectionPrecondition>.continueWithoutLabel(): String =
    when {
        hasOnly(Mechanism.NOTIFICATION, HealthReason.DND_ACCESS_MISSING) ->
            "CONTINUE WITHOUT DO NOT DISTURB"

        hasOnly(Mechanism.APP_BLOCKING, HealthReason.CONSENT_MISSING) ||
            hasOnly(Mechanism.APP_BLOCKING, HealthReason.ACCESSIBILITY_DISABLED) ||
            hasOnly(Mechanism.APP_BLOCKING, HealthReason.ACCESSIBILITY_NOT_CONNECTED) ||
            hasOnly(Mechanism.APP_BLOCKING, HealthReason.ADVANCED_PROTECTION_ENABLED) ->
            "CONTINUE WITHOUT APP BLOCKING"

        hasOnly(Mechanism.NOTIFICATION, HealthReason.POST_NOTIFICATIONS_DENIED) ->
            "CONTINUE WITHOUT SESSION NOTIFICATIONS"

        else -> "CONTINUE WITHOUT PROTECTION"
    }

private fun List<ProtectionPrecondition>.hasOnly(
    mechanism: Mechanism,
    reason: HealthReason,
): Boolean = size == 1 && single().mechanism == mechanism && single().reason == reason

private val HealthReason.message: String
    get() =
        when (this) {
            HealthReason.CONSENT_MISSING -> "App blocking needs your approval before this session starts."
            HealthReason.ACCESSIBILITY_DISABLED -> "App blocking is turned off in Android settings."
            HealthReason.ACCESSIBILITY_NOT_CONNECTED ->
                "Deep Work is still checking the app-blocking connection."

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
