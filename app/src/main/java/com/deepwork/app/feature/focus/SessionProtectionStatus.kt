package com.deepwork.app.feature.focus

import com.deepwork.app.core.ui.components.ProtectionIndicatorTone

data class SessionProtectionStatus(
    val label: String,
    val detail: String?,
    val indicatorTone: ProtectionIndicatorTone,
)
