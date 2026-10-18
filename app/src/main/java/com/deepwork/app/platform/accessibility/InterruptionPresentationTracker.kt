package com.deepwork.app.platform.accessibility

import com.deepwork.app.domain.repository.InterruptionPresentationReporter
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class InterruptionPresentationTracker
    @Inject
    constructor() : InterruptionPresentationReporter {
        private val visiblePresentationIds = ConcurrentHashMap.newKeySet<String>()

        fun prepare(presentationId: String) {
            visiblePresentationIds.remove(presentationId)
        }

        fun wasVisible(presentationId: String): Boolean = presentationId in visiblePresentationIds

        fun forget(presentationId: String) {
            visiblePresentationIds.remove(presentationId)
        }

        override fun reportVisible(presentationId: String) {
            visiblePresentationIds.add(presentationId)
        }
    }
