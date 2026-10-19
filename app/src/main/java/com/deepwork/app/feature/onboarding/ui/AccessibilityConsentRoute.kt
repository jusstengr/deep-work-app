package com.deepwork.app.feature.onboarding.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.flow.collect

@Composable
fun AccessibilityConsentRoute(
    viewModel: AccessibilityConsentViewModel,
    onOpenAccessibilitySettings: () -> Unit,
    onDone: () -> Unit,
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val uiState by viewModel.uiState.collectAsState()
    var openingSettings by remember { mutableStateOf(false) }
    var leftForSettings by remember { mutableStateOf(false) }

    LaunchedEffect(viewModel) {
        viewModel.openAccessibilitySettings.collect {
            openingSettings = true
            onOpenAccessibilitySettings()
        }
    }

    DisposableEffect(lifecycleOwner, viewModel) {
        val observer =
            LifecycleEventObserver { _, event ->
                when (event) {
                    Lifecycle.Event.ON_PAUSE -> {
                        if (openingSettings) {
                            leftForSettings = true
                        }
                    }

                    Lifecycle.Event.ON_RESUME -> {
                        if (leftForSettings) {
                            openingSettings = false
                            leftForSettings = false
                            viewModel.onReturnedFromAccessibilitySettings()
                        }
                    }

                    else -> Unit
                }
            }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    AccessibilityConsentScreen(
        uiState = uiState,
        onContinueToSettings = viewModel::continueToAccessibilitySettings,
        onDecline = viewModel::declineAccessibilityConsent,
        onReviewDisclosure = viewModel::reviewDisclosure,
        onDone = onDone,
    )
}
