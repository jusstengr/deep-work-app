package com.deepwork.app.core.time

import java.time.ZoneId
import javax.inject.Inject
import android.os.SystemClock as AndroidSystemClock

class SystemClock
    @Inject
    constructor() : Clock {
        override fun currentTimeMillis(): Long = System.currentTimeMillis()

        override fun elapsedRealtimeMillis(): Long = AndroidSystemClock.elapsedRealtime()

        override fun zoneId(): ZoneId = ZoneId.systemDefault()
    }
