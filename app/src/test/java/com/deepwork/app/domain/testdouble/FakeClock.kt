package com.deepwork.app.domain.testdouble

import com.deepwork.app.core.time.Clock
import java.time.ZoneId

class FakeClock(
    private var epochMs: Long = 1_000,
    private var elapsedRealtimeMs: Long = 500,
    private var currentZoneId: ZoneId = ZoneId.of("UTC"),
) : Clock {
    override fun currentTimeMillis(): Long = epochMs

    override fun elapsedRealtimeMillis(): Long = elapsedRealtimeMs

    override fun zoneId(): ZoneId = currentZoneId

    fun advanceBy(durationMs: Long) {
        epochMs += durationMs
        elapsedRealtimeMs += durationMs
    }

    fun setEpochMs(value: Long) {
        epochMs = value
    }

    fun setElapsedRealtimeMs(value: Long) {
        elapsedRealtimeMs = value
    }
}
