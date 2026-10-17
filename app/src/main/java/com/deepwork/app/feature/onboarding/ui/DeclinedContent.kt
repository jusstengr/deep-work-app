package com.deepwork.app.feature.onboarding.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.deepwork.app.core.ui.theme.DeepWorkSpacing

@Composable
fun DeclinedContent() {
    Column(verticalArrangement = Arrangement.spacedBy(DeepWorkSpacing.Large)) {
        Text(
            text = "App blocking\nremains optional.",
            style = MaterialTheme.typography.headlineLarge,
        )
        Text(
            text =
                "You can still use Deep Work for timers, goals, and reflection. You can review this " +
                    "access whenever you want to enable app blocking.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyLarge,
        )
    }
}
