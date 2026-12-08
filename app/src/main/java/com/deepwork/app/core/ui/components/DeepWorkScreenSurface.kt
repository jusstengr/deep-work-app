package com.deepwork.app.core.ui.components

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.deepwork.app.core.ui.theme.NearBlack

@Composable
fun DeepWorkScreenSurface(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxSize(),
        color = NearBlack,
        content = content,
    )
}
