package com.deepwork.app.feature.block

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.deepwork.app.core.ui.components.DeepWorkScreenHeader
import com.deepwork.app.core.ui.components.deepWorkScreenContentPadding
import com.deepwork.app.core.ui.theme.DeepWorkSpacing
import com.deepwork.app.core.ui.theme.Graphite
import com.deepwork.app.core.ui.theme.MutedGray
import com.deepwork.app.core.ui.theme.NearBlack
import com.deepwork.app.core.ui.theme.White

@Composable
fun BlocklistScreen(
    viewModel: BlocklistViewModel,
    onDone: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsState()
    var searchQuery by remember { mutableStateOf("") }
    val errorMessage = uiState.errorMessage
    val filteredApps =
        uiState.installedApps.filter { app ->
            app.label.contains(searchQuery, ignoreCase = true)
        }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = NearBlack,
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                modifier = Modifier.fillMaxSize().deepWorkScreenContentPadding(),
                contentPadding = PaddingValues(bottom = 72.dp),
            ) {
                item {
                    DeepWorkScreenHeader(featureName = "BLOCKED APPS")
                    Spacer(modifier = Modifier.height(DeepWorkSpacing.XLarge))
                    Text(
                        text = "Choose apps to block",
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Spacer(modifier = Modifier.height(DeepWorkSpacing.Small))
                    Text(
                        text = "Saved apps are ready for Deep Work and Quick Block.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    Spacer(modifier = Modifier.height(DeepWorkSpacing.Large))
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("SEARCH APPS") },
                        singleLine = true,
                        colors =
                            OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = White,
                                unfocusedBorderColor = Graphite,
                                focusedLabelColor = White,
                            ),
                    )
                    Spacer(modifier = Modifier.height(DeepWorkSpacing.Medium))
                }
                when {
                    uiState.isLoading -> {
                        item {
                            Text(
                                text = "Loading apps...",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodyLarge,
                            )
                        }
                    }

                    errorMessage != null -> {
                        item {
                            Text(
                                text = errorMessage,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodyLarge,
                            )
                        }
                    }

                    filteredApps.isEmpty() -> {
                        item {
                            Text(
                                text = "No apps found.",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodyLarge,
                            )
                        }
                    }

                    else -> {
                        items(
                            items = filteredApps,
                            key = { app -> app.packageName },
                        ) { app ->
                            val selected = app.packageName in uiState.savedPackageNames
                            Row(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .toggleable(
                                            value = selected,
                                            role = Role.Checkbox,
                                            onValueChange = { isSelected ->
                                                viewModel.setAppSelected(app.packageName, isSelected)
                                            },
                                        ),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(DeepWorkSpacing.Medium),
                            ) {
                                Text(
                                    text = app.label,
                                    modifier = Modifier.weight(1f),
                                    style = MaterialTheme.typography.bodyLarge,
                                )
                                Checkbox(
                                    checked = selected,
                                    onCheckedChange = null,
                                )
                            }
                            HorizontalDivider(color = Graphite)
                        }
                    }
                }
            }
            Button(
                onClick = onDone,
                enabled = uiState.savedPackageNames.isNotEmpty(),
                modifier =
                    Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(horizontal = DeepWorkSpacing.Large, vertical = DeepWorkSpacing.Small)
                        .height(56.dp),
                shape = MaterialTheme.shapes.small,
                colors =
                    ButtonDefaults.buttonColors(
                        containerColor = White,
                        contentColor = NearBlack,
                        disabledContainerColor = Graphite,
                        disabledContentColor = MutedGray,
                    ),
            ) {
                Text(
                    text = "DONE (${uiState.savedPackageNames.size})",
                    style = MaterialTheme.typography.labelMedium,
                )
            }
        }
    }
}
