package com.deepwork.app.feature.focus

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.deepwork.app.core.ui.components.DeepWorkScreenHeader
import com.deepwork.app.core.ui.components.deepWorkScreenContentPadding
import com.deepwork.app.core.ui.theme.DeepWorkSpacing
import com.deepwork.app.core.ui.theme.NearBlack

@Composable
fun FocusHomeScreen(
    viewModel: FocusHomeViewModel,
    onStartDeepWork: () -> Unit,
    onOpenActiveSession: () -> Unit,
    onOpenReflection: (String) -> Unit,
) {
    val uiState by viewModel.uiState.collectAsState()
    val pendingReflectionSessionId = uiState.pendingReflectionSessionId

    LaunchedEffect(uiState.hasLiveSession, pendingReflectionSessionId) {
        when {
            uiState.hasLiveSession -> onOpenActiveSession()
            pendingReflectionSessionId != null -> {
                viewModel.consumeReflectionPrompt(pendingReflectionSessionId)
                onOpenReflection(pendingReflectionSessionId)
            }
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = NearBlack,
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .deepWorkScreenContentPadding(),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            DeepWorkScreenHeader(featureName = "DEEP WORK")
            Column {
                Text(
                    text = "Make room for\nmeaningful work.",
                    style = MaterialTheme.typography.headlineLarge,
                )
                Spacer(modifier = Modifier.padding(top = DeepWorkSpacing.Large))
                Text(
                    text = "Choose one clear outcome, then give it your attention.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
            Button(
                onClick = onStartDeepWork,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = MaterialTheme.shapes.small,
                colors =
                    ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
            ) {
                Text(
                    text = "START DEEP WORK",
                    style = MaterialTheme.typography.labelMedium,
                )
            }
        }
    }
}
