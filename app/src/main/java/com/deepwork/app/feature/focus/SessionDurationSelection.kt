package com.deepwork.app.feature.focus

enum class SessionDurationSelection(
    val minutes: Int?,
    val label: String,
) {
    TWENTY_FIVE(minutes = 25, label = "25m"),
    FIFTY(minutes = 50, label = "50m"),
    NINETY(minutes = 90, label = "1h 30m"),
    CUSTOM(minutes = null, label = "Custom"),
}
