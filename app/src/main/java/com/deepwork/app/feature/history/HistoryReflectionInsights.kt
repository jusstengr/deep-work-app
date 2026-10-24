package com.deepwork.app.feature.history

data class HistoryReflectionInsights(
    val zeroDistractionCount: Int = 0,
    val oneDistractionCount: Int = 0,
    val twoToThreeDistractionCount: Int = 0,
    val fourPlusDistractionCount: Int = 0,
    val mostCommonDistraction: String? = null,
    val mostCommonDistractionCount: Int = 0,
)
