package com.deepwork.app.feature.focus

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.deepwork.app.core.ui.components.ManageAppsButton
import com.deepwork.app.core.ui.components.SelectableAppRow
import com.deepwork.app.core.ui.theme.Black
import com.deepwork.app.core.ui.theme.Charcoal
import com.deepwork.app.core.ui.theme.DeepWorkSpacing
import com.deepwork.app.core.ui.theme.Graphite
import com.deepwork.app.core.ui.theme.White
import com.deepwork.app.domain.model.InstalledApp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SessionAppBlockingSheet(
    apps: List<InstalledApp>,
    selectedPackageNames: Set<String>,
    onDismiss: () -> Unit,
    onApplySelection: (Set<String>) -> Unit,
    onManageSavedApps: () -> Unit,
) {
    var draftSelection by remember(selectedPackageNames, apps) {
        mutableStateOf(selectedPackageNames.intersect(apps.mapTo(linkedSetOf()) { it.packageName }))
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Charcoal,
        contentColor = White,
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(
                        start = DeepWorkSpacing.Large,
                        end = DeepWorkSpacing.Large,
                        bottom = DeepWorkSpacing.Large,
                    ),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Block for this session",
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium,
                )
                IconButton(
                    onClick = { onApplySelection(draftSelection) },
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Check,
                        contentDescription = "Apply app selection",
                    )
                }
            }
            Spacer(modifier = Modifier.height(DeepWorkSpacing.Small))
            if (apps.isEmpty()) {
                Text(
                    text = "No saved apps yet.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyLarge,
                )
                Spacer(modifier = Modifier.height(DeepWorkSpacing.Medium))
            } else {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = Black,
                    shape = MaterialTheme.shapes.small,
                    border = BorderStroke(1.dp, Graphite),
                ) {
                    LazyColumn(modifier = Modifier.heightIn(max = 384.dp)) {
                        itemsIndexed(
                            items = apps,
                            key = { _, app -> app.packageName },
                        ) { index, app ->
                            SelectableAppRow(
                                app = app,
                                isSelected = app.packageName in draftSelection,
                                onSelectedChange = { isSelected ->
                                    draftSelection =
                                        if (isSelected) {
                                            draftSelection + app.packageName
                                        } else {
                                            draftSelection - app.packageName
                                        }
                                },
                            )
                            if (index < apps.lastIndex) {
                                HorizontalDivider(color = Graphite)
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(DeepWorkSpacing.Medium))
            }
            ManageAppsButton(
                onClick = onManageSavedApps,
                label = "Manage saved apps",
            )
        }
    }
}
