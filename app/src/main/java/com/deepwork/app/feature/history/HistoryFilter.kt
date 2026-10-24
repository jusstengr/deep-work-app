package com.deepwork.app.feature.history

enum class HistoryFilter(
    val label: String,
) {
    TODAY("Today"),
    WEEK("Week"),
    MONTH("Month"),
    CUSTOM("Custom"),
}
