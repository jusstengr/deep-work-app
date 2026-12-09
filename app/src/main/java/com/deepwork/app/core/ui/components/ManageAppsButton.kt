package com.deepwork.app.core.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.height
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.deepwork.app.core.ui.theme.MutedGray
import com.deepwork.app.core.ui.theme.White

@Composable
fun ManageAppsButton(
    onClick: () -> Unit,
    height: Dp = 44.dp,
    modifier: Modifier = Modifier,
    label: String = "Manage apps",
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(height),
        shape = MaterialTheme.shapes.small,
        border = BorderStroke(1.dp, MutedGray),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = White),
    ) {
        Text(label, style = MaterialTheme.typography.labelMedium)
    }
}
