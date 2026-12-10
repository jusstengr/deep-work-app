package com.deepwork.app.core.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import com.deepwork.app.core.ui.theme.DeepWorkSpacing

@Composable
fun DeepWorkPageTitle(
    title: String,
    modifier: Modifier = Modifier,
    supportingText: String? = null,
    titleStyle: TextStyle = MaterialTheme.typography.titleLarge,
) {
    Column(modifier = modifier) {
        Spacer(modifier = Modifier.height(DeepWorkSpacing.XLarge))
        Text(text = title, style = titleStyle)
        supportingText?.let { text ->
            Spacer(modifier = Modifier.height(DeepWorkSpacing.XSmall))
            Text(
                text = text,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyLarge,
            )
        }
        Spacer(modifier = Modifier.height(DeepWorkSpacing.Large))
    }
}
