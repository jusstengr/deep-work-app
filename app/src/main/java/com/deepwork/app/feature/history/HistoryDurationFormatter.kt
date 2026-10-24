package com.deepwork.app.feature.history

object HistoryDurationFormatter {
    fun format(durationMs: Long): String {
        val totalMinutes = (durationMs.coerceAtLeast(0) / MILLIS_PER_MINUTE).toInt()
        val hours = totalMinutes / MINUTES_PER_HOUR
        val minutes = totalMinutes % MINUTES_PER_HOUR
        return when {
            hours == 0 -> "${minutes}m"
            minutes == 0 -> "${hours}h"
            else -> "${hours}h ${minutes}m"
        }
    }

    private const val MILLIS_PER_MINUTE = 60_000L
    private const val MINUTES_PER_HOUR = 60
}
