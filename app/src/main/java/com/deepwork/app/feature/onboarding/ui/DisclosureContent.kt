package com.deepwork.app.feature.onboarding.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.deepwork.app.core.ui.theme.DeepWorkSpacing

@Composable
fun DisclosureContent() {
    Column(verticalArrangement = Arrangement.spacedBy(DeepWorkSpacing.Large)) {
        Text(
            text = "Protect your\nattention.",
            style = MaterialTheme.typography.headlineLarge,
        )
        Text(
            text =
                "App blocking is optional. It helps you return to your work when you open an app " +
                    "you chose to block.",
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
        Text(
            text =
                "This is focus support, not an unbreakable lock. A selected app may appear briefly " +
                    "before Android returns you Home.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyLarge,
        )
    }
}
