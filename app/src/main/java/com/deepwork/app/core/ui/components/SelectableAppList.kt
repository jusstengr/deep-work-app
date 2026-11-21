package com.deepwork.app.core.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.deepwork.app.core.ui.theme.Black
import com.deepwork.app.core.ui.theme.DeepWorkSpacing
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
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .padding(horizontal = DeepWorkSpacing.Medium),
                    horizontalArrangement = Arrangement.spacedBy(DeepWorkSpacing.Medium),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    InstalledAppIcon(packageName = app.packageName)
                    Text(
                        text = app.label,
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    CompactToggle(
                        checked = app.packageName in selectedPackageNames,
                        onCheckedChange =
                            if (enabled) {
                                { onToggleApp(app.packageName) }
                            } else {
                                null
                            },
                    )
                }
                if (index < apps.lastIndex) {
                    HorizontalDivider(color = Graphite)
                }
            }
        }
    }
}
