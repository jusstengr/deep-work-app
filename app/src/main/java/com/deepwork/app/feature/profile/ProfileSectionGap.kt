package com.deepwork.app.feature.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.deepwork.app.core.ui.theme.Graphite

@Composable
fun ProfileSectionGap() {
    Spacer(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(5.dp)
                .background(Graphite),
    )
}
