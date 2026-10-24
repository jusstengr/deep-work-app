package com.deepwork.app.feature.block

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

object QuickBlockTimeFormatter {
    fun formatRemaining(durationMs: Long): String {
        val totalSeconds = (durationMs.coerceAtLeast(0) / MILLIS_PER_SECOND).toInt()
        val hours = totalSeconds / SECONDS_PER_HOUR
        val minutes = (totalSeconds % SECONDS_PER_HOUR) / SECONDS_PER_MINUTE
        val seconds = totalSeconds % SECONDS_PER_MINUTE

        return if (hours > 0) {
            "%d:%02d:%02d".format(hours, minutes, seconds)
        } else {
            "%d:%02d".format(minutes, seconds)
        }
    }

    fun formatEndsAt(
        epochMs: Long,
        zoneId: ZoneId,
    ): String =
        DateTimeFormatter
            .ofPattern("h:mm a", Locale.getDefault())
            .format(Instant.ofEpochMilli(epochMs).atZone(zoneId))

    private const val MILLIS_PER_SECOND = 1_000L
    private const val SECONDS_PER_MINUTE = 60
    private const val SECONDS_PER_HOUR = 60 * SECONDS_PER_MINUTE
}
