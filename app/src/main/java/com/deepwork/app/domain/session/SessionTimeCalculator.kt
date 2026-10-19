package com.deepwork.app.domain.session

import com.deepwork.app.core.time.Clock
import com.deepwork.app.domain.model.Session
import javax.inject.Inject

class SessionTimeCalculator
    @Inject
    constructor() {
        fun calculate(
            session: Session,
            currentBootId: Int?,
            clock: Clock,
        ): SessionTiming {
            val sameBoot = session.bootId != null && session.bootId == currentBootId
            if (sameBoot) {
                val elapsedDurationMs = clock.elapsedRealtimeMillis() - session.startedAtElapsedRealtimeMs
                return SessionTiming(
                    elapsedDurationMs = elapsedDurationMs.coerceAtLeast(0),
                    usesElapsedRealtime = true,
                    clockAnomaly = elapsedDurationMs < 0,
                )
            }

            val elapsedDurationMs = clock.currentTimeMillis() - session.startedAtEpochMs
            return SessionTiming(
                elapsedDurationMs = elapsedDurationMs.coerceAtLeast(0),
                usesElapsedRealtime = false,
                clockAnomaly = elapsedDurationMs < 0,
            )
        }
    }
