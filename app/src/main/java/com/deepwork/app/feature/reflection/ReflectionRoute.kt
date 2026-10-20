package com.deepwork.app.feature.reflection

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel

@Composable
fun ReflectionRoute(
    sessionId: String,
    onExitToFocus: () -> Unit,
    viewModel: ReflectionViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(sessionId) {
        viewModel.loadSession(sessionId)
    }
    LaunchedEffect(viewModel) {
        viewModel.exit.collect {
            onExitToFocus()
        }
    }

    BackHandler(enabled = !uiState.isLoading, onBack = viewModel::skipReflection)

    ReflectionScreen(
        uiState = uiState,
        onGoalOutcomeSelected = viewModel::selectGoalOutcome,
        onDistractionBucketSelected = viewModel::selectDistractionBucket,
        onDistractionCategoryToggled = viewModel::toggleDistractionCategory,
        onOtherDistractionChanged = viewModel::updateOtherDistraction,
        onSubmit = viewModel::submitReflection,
        onSkip = viewModel::skipReflection,
        onReturnToFocus = onExitToFocus,
    )
}
