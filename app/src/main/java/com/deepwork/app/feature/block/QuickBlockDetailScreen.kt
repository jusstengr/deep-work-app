package com.deepwork.app.feature.block

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.deepwork.app.core.ui.components.DeepWorkScreenHeader
import com.deepwork.app.core.ui.components.DeepWorkScreenSurface
import com.deepwork.app.core.ui.components.InstalledAppIcon
import com.deepwork.app.core.ui.components.deepWorkScreenContentPadding
import com.deepwork.app.core.ui.theme.Black
import com.deepwork.app.core.ui.theme.DeepWorkSpacing
import com.deepwork.app.core.ui.theme.Graphite

@Composable
fun QuickBlockDetailScreen(
    quickBlockId: String,
    viewModel: QuickBlockDetailViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(quickBlockId) {
        viewModel.loadQuickBlock(quickBlockId)
    }

    DeepWorkScreenSurface {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .deepWorkScreenContentPadding(),
        ) {
            DeepWorkScreenHeader(featureName = "QUICK BLOCK")
            Spacer(modifier = Modifier.height(DeepWorkSpacing.XLarge))
            when {
                uiState.isLoading ->
                    Text(
                        text = "Loading Quick Block...",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyLarge,
                    )

                !uiState.isAvailable ->
                    Text(
                        text = "This Quick Block is no longer available.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyLarge,
                    )

                else -> {
                    Text(
                        text = if (uiState.isActive) "BLOCKING ACTIVE" else "BLOCK ENDED",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.labelMedium,
                    )
                    Spacer(modifier = Modifier.height(DeepWorkSpacing.Small))
                    Text(
                        text = uiState.remainingTime,
                        style = MaterialTheme.typography.displayLarge,
                    )
                    Spacer(modifier = Modifier.height(DeepWorkSpacing.XSmall))
                    Text(
                        text = if (uiState.isActive) "REMAINING" else "ENDED",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.labelMedium,
                    )
                    Spacer(modifier = Modifier.height(DeepWorkSpacing.Large))
                    Text(
                        text = "SCHEDULED TO END ${uiState.endsAtLabel}",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    Spacer(modifier = Modifier.height(DeepWorkSpacing.XLarge))
                    Text(
                        text = "APPS IN THIS BLOCK",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.labelMedium,
                    )
                    Spacer(modifier = Modifier.height(DeepWorkSpacing.Small))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = Black,
                        shape = MaterialTheme.shapes.small,
                        border = BorderStroke(1.dp, Graphite),
                    ) {
                        Column {
                            uiState.apps.forEachIndexed { index, app ->
                                Row(
                                    modifier =
                                        Modifier
                                            .fillMaxWidth()
                                            .padding(
                                                horizontal = DeepWorkSpacing.Medium,
                                                vertical = DeepWorkSpacing.Small,
                                            ),
                                    horizontalArrangement = Arrangement.spacedBy(DeepWorkSpacing.Medium),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    InstalledAppIcon(packageName = app.packageName)
                                    Text(
                                        text = app.label,
                                        style = MaterialTheme.typography.bodyLarge,
                                    )
                                }
                                if (index < uiState.apps.lastIndex) {
                                    HorizontalDivider(color = Graphite)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
