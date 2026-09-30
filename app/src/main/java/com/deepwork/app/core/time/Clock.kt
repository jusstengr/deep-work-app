package com.deepwork.app.core.time

import java.time.ZoneId

interface Clock {
    fun currentTimeMillis(): Long

    fun elapsedRealtimeMillis(): Long

    fun zoneId(): ZoneId
}
