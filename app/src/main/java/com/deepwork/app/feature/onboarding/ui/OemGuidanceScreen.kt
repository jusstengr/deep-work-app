package com.deepwork.app.feature.onboarding.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.deepwork.app.core.ui.components.DeepWorkScreenHeader
import com.deepwork.app.core.ui.components.deepWorkScreenContentPadding
import com.deepwork.app.core.ui.theme.DeepWorkSpacing
import com.deepwork.app.core.ui.theme.NearBlack
import com.deepwork.app.domain.model.OemGuidance

@Composable
fun OemGuidanceScreen(
    guidance: OemGuidance,
    onOpenAppSettings: () -> Unit,
    onAcknowledge: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = NearBlack,
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .deepWorkScreenContentPadding(),
        ) {
            DeepWorkScreenHeader(featureName = "DEVICE GUIDANCE")
            Column(
                modifier =
                    Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
            ) {
                Spacer(modifier = Modifier.height(DeepWorkSpacing.XXLarge))
                Text(
                    text = "Help Deep Work\nstay available.",
                    style = MaterialTheme.typography.headlineLarge,
                )
                Spacer(modifier = Modifier.height(DeepWorkSpacing.Large))
                Text(
                    text = guidance.summary,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyLarge,
                )
                Spacer(modifier = Modifier.height(DeepWorkSpacing.XXLarge))
                Text(
                    text = "FOR ${guidance.deviceLabel.uppercase()}",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelMedium,
                )
                Spacer(modifier = Modifier.height(DeepWorkSpacing.Medium))
                guidance.steps.forEachIndexed { index, step ->
                    Row(
                        modifier = Modifier.padding(bottom = DeepWorkSpacing.Medium),
                        horizontalArrangement = Arrangement.spacedBy(DeepWorkSpacing.Medium),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Text(
                            text = "${index + 1}",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.labelMedium,
                        )
                        Text(
                            text = step,
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.bodyLarge,
                        )
                    }
                }
                if (guidance.isGenericFallback) {
                    Text(
                        text =
                            "These are general steps, not a confirmation that your device will keep " +
                                "Deep Work running.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
                Spacer(modifier = Modifier.height(DeepWorkSpacing.XLarge))
            }
            Button(
                onClick = onOpenAppSettings,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = MaterialTheme.shapes.small,
                colors =
                    ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
            ) {
                Text(
                    text = "Open Deep Work settings",
                    style = MaterialTheme.typography.labelMedium,
                )
            }
            TextButton(
                onClick = onAcknowledge,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            ) {
                Text(text = "I've reviewed this")
            }
        }
    }
}
