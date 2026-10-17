package com.deepwork.app.feature.onboarding.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.deepwork.app.core.ui.theme.DeepWorkSpacing
import com.deepwork.app.core.ui.theme.NearBlack

@Composable
fun AccessibilityConsentScreen(
    uiState: AccessibilityConsentUiState,
    onContinueToSettings: () -> Unit,
    onDecline: () -> Unit,
    onReviewDisclosure: () -> Unit,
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
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = DeepWorkSpacing.Large, vertical = DeepWorkSpacing.XLarge),
        ) {
            Text(
                text = "DEEP WORK",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelMedium,
            )
            Spacer(modifier = Modifier.height(80.dp))
            when (uiState.stage) {
                AccessibilityConsentStage.DISCLOSURE -> DisclosureContent()
                AccessibilityConsentStage.VERIFYING -> VerifyingContent()
                AccessibilityConsentStage.AVAILABLE -> AvailableContent()
                AccessibilityConsentStage.UNAVAILABLE -> UnavailableContent(uiState.unavailableReason)
                AccessibilityConsentStage.DECLINED -> DeclinedContent()
            }
            Spacer(modifier = Modifier.weight(1f))
            when (uiState.stage) {
                AccessibilityConsentStage.DISCLOSURE -> {
                    PrimaryActionButton(
                        text = "CONTINUE TO SETTINGS",
                        onClick = onContinueToSettings,
                    )
                    TextButton(
                        onClick = onDecline,
                        modifier = Modifier.align(Alignment.CenterHorizontally),
                    ) {
                        Text(text = "Not now")
                    }
                }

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
                        onClick = onReviewDisclosure,
                        modifier = Modifier.align(Alignment.CenterHorizontally),
                    ) {
                        Text(text = "Review what Deep Work accesses")
                    }
                }

                AccessibilityConsentStage.DECLINED -> {
                    PrimaryActionButton(
                        text = "REVIEW ACCESS",
                        onClick = onReviewDisclosure,
                    )
                    TextButton(
                        onClick = onDone,
                        modifier = Modifier.align(Alignment.CenterHorizontally),
                    ) {
                        Text(text = "Done")
                    }
                }
            }
        }
    }
}
