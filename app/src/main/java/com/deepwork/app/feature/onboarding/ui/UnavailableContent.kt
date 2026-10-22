package com.deepwork.app.feature.onboarding.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.deepwork.app.core.ui.theme.DeepWorkSpacing
import com.deepwork.app.domain.model.HealthReason

@Composable
fun UnavailableContent(reason: HealthReason?) {
    Column(verticalArrangement = Arrangement.spacedBy(DeepWorkSpacing.Large)) {
        Text(
            text = "App blocking is unavailable.",
            style = MaterialTheme.typography.headlineLarge,
        )
        Text(
            text = unavailableDescription(reason),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyLarge,
        )
        Text(
            text =
                "We use Accessibility access only to detect when a selected distracting app is " +
                    "opened during an active session, and to return you to your Home screen. We do " +
                    "not read screen content, messages, or anything you type.",
            style = MaterialTheme.typography.bodyLarge,
        )
    }
}

private fun unavailableDescription(reason: HealthReason?): String =
    when (reason) {
        HealthReason.ADVANCED_PROTECTION_ENABLED ->
            "Android Advanced Protection is on and Deep Work's Accessibility service is not " +
                "available. Deep Work cannot change this device security setting for you."

        HealthReason.ACCESSIBILITY_DISABLED ->
            "Accessibility access is off. Turn on Deep Work focus support in Android Settings, " +
                "then return here so Deep Work can verify the connection."

        HealthReason.ACCESSIBILITY_NOT_CONNECTED ->
            "Android has not confirmed the Accessibility service connection yet. Open Settings, " +
                "check Deep Work focus support, then return here."

        HealthReason.POST_NOTIFICATIONS_DENIED ->
            "Deep Work needs its visible protection notification while a protected session is active. " +
                "Allow notifications, then try again."

        else ->
            "Accessibility access is off. Turn on Deep Work focus support in Android Settings, " +
                "then return here so Deep Work can verify the connection."
    }
