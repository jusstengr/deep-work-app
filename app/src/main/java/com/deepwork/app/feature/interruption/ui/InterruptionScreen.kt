package com.deepwork.app.feature.interruption.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.deepwork.app.core.ui.components.DeepWorkPrimaryButton
import com.deepwork.app.core.ui.components.DeepWorkScreenHeader
import com.deepwork.app.core.ui.components.DeepWorkScreenSurface
import com.deepwork.app.core.ui.components.deepWorkScreenContentPadding
import com.deepwork.app.core.ui.theme.DeepWorkSpacing
import com.deepwork.app.feature.interruption.InterruptionContent

@Composable
fun InterruptionScreen(
    content: InterruptionContent,
    onAction: () -> Unit,
) {
    DeepWorkScreenSurface {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .deepWorkScreenContentPadding(),
        ) {
            DeepWorkScreenHeader(featureName = "DEEP WORK")
            Column(
                modifier =
                    Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
            ) {
                Spacer(modifier = Modifier.height(DeepWorkSpacing.XXLarge))
                Text(
                    text = content.title,
                    style = MaterialTheme.typography.headlineLarge,
                )
                Spacer(modifier = Modifier.height(DeepWorkSpacing.Large))
                Text(
                    text = content.message,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyLarge,
                )
                Spacer(modifier = Modifier.height(DeepWorkSpacing.XLarge))
            }
            DeepWorkPrimaryButton(
                onClick = onAction,
                text = content.actionLabel,
            )
        }
    }
}
