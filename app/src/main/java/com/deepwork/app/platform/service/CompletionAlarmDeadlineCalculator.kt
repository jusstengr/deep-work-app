package com.deepwork.app.platform.service

import com.deepwork.app.domain.model.QuickBlock
import com.deepwork.app.domain.model.Session
import javax.inject.Inject

class CompletionAlarmDeadlineCalculator
    @Inject
    constructor() {
        fun findNextDeadlineEpochMs(
            liveSession: Session?,
            liveQuickBlocks: List<QuickBlock>,
            nowEpochMs: Long,
        ): Long? =
            buildList {
                liveSession?.let { session ->
                    add(session.startedAtEpochMs + session.plannedDurationMs)
                }
                liveQuickBlocks.forEach { quickBlock ->
                    if (quickBlock.finalizedAtEpochMs == null) {
                        add(quickBlock.endsAtEpochMs)
                    }
                }
            }.filter { deadlineEpochMs -> deadlineEpochMs > nowEpochMs }
                .minOrNull()
    }
