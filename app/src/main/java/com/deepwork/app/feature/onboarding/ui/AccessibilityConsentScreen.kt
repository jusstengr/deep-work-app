package com.deepwork.app.feature.onboarding.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.deepwork.app.core.ui.components.DeepWorkScreenHeader
import com.deepwork.app.core.ui.components.deepWorkScreenContentPadding
import com.deepwork.app.core.ui.theme.NearBlack

@Composable
fun AccessibilityConsentScreen(
    uiState: AccessibilityConsentUiState,
    onContinueToSettings: () -> Unit,
    onDone: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = NearBlack,
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .deepWorkScreenContentPadding(),
        ) {
            DeepWorkScreenHeader(featureName = "DEEP WORK")
            Column(
                modifier =
                    Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
            ) {
                Spacer(modifier = Modifier.height(32.dp))
                when (uiState.stage) {
                    AccessibilityConsentStage.VERIFYING -> VerifyingContent()
                    AccessibilityConsentStage.AVAILABLE -> AvailableContent()
                    AccessibilityConsentStage.UNAVAILABLE -> UnavailableContent(uiState.unavailableReason)
                }
                Spacer(modifier = Modifier.height(32.dp))
            }
            when (uiState.stage) {
                AccessibilityConsentStage.VERIFYING -> Unit
                AccessibilityConsentStage.AVAILABLE ->
                    PrimaryActionButton(
                        text = "DONE",
                        onClick = onDone,
                    )

                AccessibilityConsentStage.UNAVAILABLE -> {
                    PrimaryActionButton(
                        text = "OPEN ACCESSIBILITY SETTINGS",
                        onClick = onContinueToSettings,
                    )
                    TextButton(
                        onClick = onDone,
                        modifier = Modifier.align(Alignment.CenterHorizontally),
                    ) {
                        Text(text = "Not now")
                    }
                }
            }
        }
    }
}
