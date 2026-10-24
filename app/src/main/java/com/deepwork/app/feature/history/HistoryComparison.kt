package com.deepwork.app.feature.history

data class HistoryComparison(
    val label: String,
    val direction: HistoryComparisonDirection,
)

enum class HistoryComparisonDirection {
    UP,
    DOWN,
    SAME,
}
