package com.deepwork.app.core.ui.components

import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import com.deepwork.app.core.ui.theme.Black
import com.deepwork.app.core.ui.theme.Graphite
import com.deepwork.app.core.ui.theme.MutedGray
import com.deepwork.app.core.ui.theme.White

@Composable
fun CompactToggle(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
) {
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        modifier = modifier.scale(TOGGLE_SCALE),
        colors =
            SwitchDefaults.colors(
                checkedThumbColor = Black,
                checkedTrackColor = White,
                uncheckedThumbColor = White,
                uncheckedTrackColor = Graphite,
                uncheckedBorderColor = MutedGray,
                disabledCheckedThumbColor = Black,
                disabledCheckedTrackColor = White,
                disabledUncheckedThumbColor = White,
                disabledUncheckedTrackColor = Graphite,
            ),
    )
}

private const val TOGGLE_SCALE = 0.75f
