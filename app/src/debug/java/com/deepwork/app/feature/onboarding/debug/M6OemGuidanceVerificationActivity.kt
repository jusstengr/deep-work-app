package com.deepwork.app.feature.onboarding.debug

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.deepwork.app.core.ui.theme.DeepWorkTheme
import com.deepwork.app.domain.repository.OemGuidanceSettingsNavigator
import com.deepwork.app.feature.onboarding.ui.OemGuidanceScreen
import com.deepwork.app.feature.onboarding.ui.OemGuidanceViewModel
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class M6OemGuidanceVerificationActivity : ComponentActivity() {
    @Inject
    lateinit var oemGuidanceSettingsNavigator: OemGuidanceSettingsNavigator

    private val viewModel: OemGuidanceViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            DeepWorkTheme {
                val guidance by viewModel.guidance.collectAsState()
                OemGuidanceScreen(
                    guidance = guidance,
                    onOpenAppSettings = oemGuidanceSettingsNavigator::openAppSettings,
                    onAcknowledge = { viewModel.acknowledgeGuidance(::finish) },
                )
            }
        }
    }
}
