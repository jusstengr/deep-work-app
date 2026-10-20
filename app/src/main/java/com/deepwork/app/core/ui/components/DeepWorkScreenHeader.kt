package com.deepwork.app.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.deepwork.app.core.ui.theme.DeepWorkSpacing
import com.deepwork.app.core.ui.theme.ProtectionGreen
import com.deepwork.app.core.ui.theme.ProtectionOrange
import com.deepwork.app.core.ui.theme.ProtectionRed

@Composable
fun DeepWorkScreenHeader(
    featureName: String,
    protectionStatus: String? = null,
    protectionTone: ProtectionIndicatorTone? = null,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = featureName,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelMedium,
        )
        protectionStatus?.let { status ->
            val statusColor =
                when (protectionTone) {
                    ProtectionIndicatorTone.PROTECTED -> ProtectionGreen
                    ProtectionIndicatorTone.PARTIALLY_PROTECTED -> ProtectionOrange
                    ProtectionIndicatorTone.UNPROTECTED,
                    null,
                    -> ProtectionRed
                }
            Row(
                horizontalArrangement = Arrangement.spacedBy(DeepWorkSpacing.Small),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Spacer(
                    modifier =
                        Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(statusColor),
                )
                Text(
                    text = status,
                    color = statusColor,
                    style = MaterialTheme.typography.labelMedium,
                )
            }
        }
    }
}
