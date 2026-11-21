package com.deepwork.app.core.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap

@Composable
fun InstalledAppIcon(
    packageName: String,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val iconSizePx = with(LocalDensity.current) { APP_ICON_SIZE.roundToPx() }
    val icon =
        remember(packageName, iconSizePx) {
            runCatching {
                context.packageManager
                    .getApplicationIcon(packageName)
                    .toBitmap(width = iconSizePx, height = iconSizePx)
                    .asImageBitmap()
            }.getOrNull()
        }

    if (icon != null) {
        Image(
            bitmap = icon,
            contentDescription = null,
            modifier = modifier.size(APP_ICON_SIZE),
            contentScale = ContentScale.Fit,
        )
    } else {
        Icon(
            imageVector = Icons.Outlined.Apps,
            contentDescription = null,
            modifier = modifier.size(APP_ICON_SIZE),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

private val APP_ICON_SIZE = 28.dp
