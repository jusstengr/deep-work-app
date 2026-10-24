package com.deepwork.app.feature.block

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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

@Composable
fun ActiveQuickBlockList(
    quickBlocks: List<ActiveQuickBlockUiModel>,
    onOpenQuickBlock: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = Black,
        shape = MaterialTheme.shapes.small,
        border = BorderStroke(1.dp, Graphite),
    ) {
        Column {
            quickBlocks.forEachIndexed { index, quickBlock ->
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .heightIn(min = 64.dp)
                            .clickable { onOpenQuickBlock(quickBlock.id) }
                            .padding(horizontal = DeepWorkSpacing.Medium, vertical = DeepWorkSpacing.Small),
                    horizontalArrangement = Arrangement.spacedBy(DeepWorkSpacing.Medium),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text =
                                "${quickBlock.appCount} ${
                                    if (quickBlock.appCount == 1) "APP" else "APPS"
                                } BLOCKED",
                            style = MaterialTheme.typography.bodyLarge,
                        )
                        Text(
                            text = "ENDS ${quickBlock.endsAtLabel}",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }
                    Text(
                        text = quickBlock.remainingTime,
                        style = MaterialTheme.typography.labelMedium,
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "View Quick Block details",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (index < quickBlocks.lastIndex) {
                    HorizontalDivider(color = Graphite)
                }
            }
        }
    }
}
