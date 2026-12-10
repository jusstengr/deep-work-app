package com.deepwork.app.core.ui.components

fun formatDurationMinutes(minutes: Int): String {
    val safeMinutes = minutes.coerceAtLeast(0)
    val hours = safeMinutes / MINUTES_PER_HOUR
    val remainingMinutes = safeMinutes % MINUTES_PER_HOUR

    return when {
        hours == 0 -> "${safeMinutes}m"
        remainingMinutes == 0 -> "${hours}h"
        else -> "${hours}h ${remainingMinutes}m"
    }
}

private const val MINUTES_PER_HOUR = 60
