package com.deepwork.app.feature.block

enum class QuickBlockDurationSelection(
    val minutes: Int?,
    val label: String,
) {
    THIRTY(minutes = 30, label = "30m"),
    SIXTY(minutes = 60, label = "1h"),
    ONE_TWENTY(minutes = 120, label = "2h"),
    CUSTOM(minutes = null, label = "Custom"),
}
