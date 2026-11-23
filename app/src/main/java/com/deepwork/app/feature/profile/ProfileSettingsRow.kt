package com.deepwork.app.feature.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForwardIos
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.deepwork.app.core.ui.theme.DeepWorkSpacing
import com.deepwork.app.core.ui.theme.Graphite
import com.deepwork.app.core.ui.theme.MutedGray

@Composable
fun ProfileSettingsRow(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    trailingLabel: String? = null,
    trailingLabelColor: Color = MutedGray,
    trailingStatusColor: Color? = null,
    trailingStatusDescription: String? = null,
    showIconContainer: Boolean = true,
    showDivider: Boolean = true,
    verticalPadding: Dp = DeepWorkSpacing.Medium,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onClick)
                    .padding(vertical = verticalPadding),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (showIconContainer) {
                Box(
                    modifier =
                        Modifier
                            .size(40.dp)
                            .background(Graphite, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        modifier = Modifier.size(21.dp),
                        tint = MaterialTheme.colorScheme.onSurface,
                    )
                }
            } else {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(24.dp),
                    tint = MaterialTheme.colorScheme.onSurface,
                )
            }
            Column(
                modifier = Modifier.weight(1f).padding(start = DeepWorkSpacing.Medium),
                verticalArrangement = Arrangement.spacedBy(DeepWorkSpacing.XSmall),
            ) {
                Text(text = title, style = MaterialTheme.typography.titleMedium)
                subtitle?.let {
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
            trailingLabel?.let {
                Text(
                    text = it,
                    modifier = Modifier.padding(start = DeepWorkSpacing.Small),
                    color = trailingLabelColor,
                    style = MaterialTheme.typography.labelMedium,
                )
            }
            trailingStatusColor?.let { statusColor ->
                Box(
                    modifier =
                        Modifier
                            .padding(start = DeepWorkSpacing.Small)
                            .size(8.dp)
                            .background(statusColor, CircleShape)
                            .semantics {
                                trailingStatusDescription?.let { contentDescription = it }
                            },
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.ArrowForwardIos,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (showDivider) {
            HorizontalDivider(color = Graphite)
            Spacer(modifier = Modifier.height(DeepWorkSpacing.XSmall))
        }
    }
}
