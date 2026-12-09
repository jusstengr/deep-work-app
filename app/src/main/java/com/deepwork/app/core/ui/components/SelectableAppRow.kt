package com.deepwork.app.core.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.deepwork.app.core.ui.theme.DeepWorkSpacing
import com.deepwork.app.domain.model.InstalledApp

@Composable
fun SelectableAppRow(
    app: InstalledApp,
    isSelected: Boolean,
    onSelectedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier =
            modifier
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
            checked = isSelected,
            onCheckedChange = onSelectedChange,
        )
    }
}
