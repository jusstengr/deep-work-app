package com.deepwork.app.platform.service

import com.deepwork.app.domain.repository.SessionReflectionPromptTracker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class InMemorySessionReflectionPromptTracker
    @Inject
    constructor() : SessionReflectionPromptTracker {
        private val promptSessionId = MutableStateFlow<String?>(null)
        private var trackedSessionId: String? = null
        private var consumedSessionId: String? = null

        override val pendingSessionId: StateFlow<String?> = promptSessionId.asStateFlow()

        @Synchronized
        override fun trackSession(sessionId: String) {
            trackedSessionId = sessionId
            consumedSessionId = null
            promptSessionId.value = null
        }

        @Synchronized
        override fun markSessionCompleted(sessionId: String) {
            if (trackedSessionId == sessionId && consumedSessionId != sessionId) {
                promptSessionId.value = sessionId
            }
        }

        @Synchronized
        override fun consumePrompt(sessionId: String) {
            if (trackedSessionId == sessionId) {
                consumedSessionId = sessionId
                if (promptSessionId.value == sessionId) {
                    promptSessionId.value = null
                }
            }
        }

        @Synchronized
        override fun clear() {
            trackedSessionId = null
            consumedSessionId = null
            promptSessionId.value = null
        }
    }
