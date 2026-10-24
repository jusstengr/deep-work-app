package com.deepwork.app.feature.history

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.deepwork.app.core.ui.theme.DeepWorkSpacing
import com.deepwork.app.domain.model.Session

@Composable
fun HistorySessionRow(
    session: Session,
    onClick: () -> Unit,
) {
    val integrity = session.historyIntegrityLabel()
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onClick)
                    .padding(vertical = DeepWorkSpacing.Small),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = session.goal.ifBlank { "Untitled focus session" },
                    maxLines = 2,
                    style = MaterialTheme.typography.bodyLarge,
                )
                Spacer(modifier = Modifier.height(DeepWorkSpacing.XSmall))
                Text(
                    text = session.historySessionDetails(),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelMedium,
                )
            }
            Spacer(modifier = Modifier.width(DeepWorkSpacing.Medium))
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = session.historyStatusLabel(),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelMedium,
                )
                Spacer(modifier = Modifier.height(DeepWorkSpacing.XSmall))
                Text(
                    text = integrity.text,
                    color = integrity.color,
                    style = MaterialTheme.typography.labelMedium,
                )
            }
        }
        Spacer(modifier = Modifier.height(DeepWorkSpacing.XSmall))
        HorizontalDivider()
        Spacer(modifier = Modifier.height(DeepWorkSpacing.Medium))
    }
}
