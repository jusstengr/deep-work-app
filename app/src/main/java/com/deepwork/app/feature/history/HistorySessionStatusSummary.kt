package com.deepwork.app.feature.history

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.deepwork.app.core.ui.theme.DeepWorkSpacing
import com.deepwork.app.domain.model.Session

@Composable
fun HistorySessionStatusSummary(
    session: Session,
    modifier: Modifier = Modifier,
) {
    val integrity = session.historyIntegrityLabel()

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = session.historyStatusLabel(),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelMedium,
        )
        Spacer(modifier = Modifier.width(DeepWorkSpacing.XSmall))
        Box(
            modifier =
                Modifier
                    .size(6.dp)
                    .background(integrity.color, CircleShape),
        )
        Spacer(modifier = Modifier.width(DeepWorkSpacing.XSmall))
        Text(
            text = integrity.text,
            color = integrity.color,
            style = MaterialTheme.typography.labelMedium,
        )
    }
}
