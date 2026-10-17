package com.deepwork.app.feature.onboarding.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.deepwork.app.core.ui.theme.DeepWorkSpacing

@Composable
fun AvailableContent() {
    Column(verticalArrangement = Arrangement.spacedBy(DeepWorkSpacing.Large)) {
        Text(
            text = "App blocking\nis ready.",
            style = MaterialTheme.typography.headlineLarge,
        )
        Text(
            text =
                "Deep Work has confirmed its Accessibility service is connected. You can use app " +
                    "blocking when you choose it for a focus commitment.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyLarge,
        )
    }
}
