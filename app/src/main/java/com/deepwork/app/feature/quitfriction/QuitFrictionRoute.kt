package com.deepwork.app.feature.quitfriction

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import kotlinx.coroutines.flow.collect

@Composable
fun QuitFrictionRoute(
    sessionId: String,
    onReturnToSession: () -> Unit,
    onSessionQuit: (String) -> Unit,
    viewModel: QuitFrictionViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(sessionId) {
        viewModel.loadSession(sessionId)
    }
    LaunchedEffect(viewModel) {
        viewModel.navigation.collect { navigation ->
            if (navigation == QuitFrictionNavigation.SessionQuit) {
                onSessionQuit(sessionId)
            }
        }
    }

    val leaveFlow = {
        viewModel.leaveFlow()
        onReturnToSession()
    }
    BackHandler(onBack = leaveFlow)

    QuitFrictionScreen(
        uiState = uiState,
        onReasonChange = viewModel::updateReason,
        onContinueFromReason = viewModel::continueFromReason,
        onConfirmationPhraseChange = viewModel::updateConfirmationPhrase,
        onBeginCountdown = viewModel::beginCountdown,
        onQuitSession = viewModel::quitSession,
        onReturnToSession = leaveFlow,
    )
}
