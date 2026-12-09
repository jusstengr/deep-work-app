package com.deepwork.app.core.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.deepwork.app.core.ui.theme.Black
import com.deepwork.app.core.ui.theme.Graphite
import com.deepwork.app.domain.model.InstalledApp

@Composable
fun SelectableAppList(
    apps: List<InstalledApp>,
    selectedPackageNames: Set<String>,
    onToggleApp: (String) -> Unit,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = Black,
        shape = MaterialTheme.shapes.small,
        border = BorderStroke(1.dp, Graphite),
    ) {
        Column {
            apps.forEachIndexed { index, app ->
                SelectableAppRow(
                    app = app,
                    isSelected = app.packageName in selectedPackageNames,
                    onSelectedChange =
                        if (enabled) {
                            { onToggleApp(app.packageName) }
                        } else {
                            null
                        },
                )
                if (index < apps.lastIndex) {
                    HorizontalDivider(color = Graphite)
                }
            }
        }
    }
}
