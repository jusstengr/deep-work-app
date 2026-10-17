package com.deepwork.app.feature.onboarding.debug

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.deepwork.app.core.ui.theme.DeepWorkTheme
import com.deepwork.app.domain.repository.AccessibilitySettingsNavigator
import com.deepwork.app.feature.onboarding.ui.AccessibilityConsentScreen
import com.deepwork.app.feature.onboarding.ui.AccessibilityConsentViewModel
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class M6ConsentVerificationActivity : ComponentActivity() {
    @Inject
    lateinit var accessibilitySettingsNavigator: AccessibilitySettingsNavigator

    private val viewModel: AccessibilityConsentViewModel by viewModels()
    private var openingAccessibilitySettings = false
    private var leftForAccessibilitySettings = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            DeepWorkTheme {
                val uiState by viewModel.uiState.collectAsState()

                LaunchedEffect(Unit) {
                    viewModel.openAccessibilitySettings.collect {
                        openingAccessibilitySettings = true
                        accessibilitySettingsNavigator.openAccessibilitySettings()
                    }
                }

                AccessibilityConsentScreen(
                    uiState = uiState,
                    onContinueToSettings = viewModel::continueToAccessibilitySettings,
                    onDecline = viewModel::declineAccessibilityConsent,
                    onReviewDisclosure = viewModel::reviewDisclosure,
                    onDone = ::finish,
                )
            }
        }
    }

    override fun onPause() {
        if (openingAccessibilitySettings) {
            leftForAccessibilitySettings = true
        }
        super.onPause()
    }

    override fun onResume() {
        super.onResume()
        if (leftForAccessibilitySettings) {
            openingAccessibilitySettings = false
            leftForAccessibilitySettings = false
            viewModel.onReturnedFromAccessibilitySettings()
        }
    }
}
