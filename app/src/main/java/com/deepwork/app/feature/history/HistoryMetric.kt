package com.deepwork.app.feature.history

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import com.deepwork.app.core.ui.theme.DeepWorkSpacing

@Composable
fun HistoryMetric(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    valueStyle: TextStyle? = null,
    valueMaxLines: Int = 1,
    valueOverflow: TextOverflow = TextOverflow.Ellipsis,
) {
    Column(modifier = modifier) {
        Text(
            text = value,
            maxLines = valueMaxLines,
            overflow = valueOverflow,
            style = valueStyle ?: MaterialTheme.typography.titleLarge,
        )
        Spacer(modifier = Modifier.height(DeepWorkSpacing.XSmall))
        Text(
            text = label,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelMedium,
        )
    }
}
