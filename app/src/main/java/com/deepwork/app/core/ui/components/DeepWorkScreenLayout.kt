package com.deepwork.app.core.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import com.deepwork.app.core.ui.theme.DeepWorkSpacing

fun Modifier.deepWorkScreenContentPadding(): Modifier =
    padding(horizontal = DeepWorkSpacing.Large)
        .padding(top = DeepWorkSpacing.Medium, bottom = DeepWorkSpacing.XSmall)
