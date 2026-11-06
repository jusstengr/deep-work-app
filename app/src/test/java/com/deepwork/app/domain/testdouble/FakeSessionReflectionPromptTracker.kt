package com.deepwork.app.domain.testdouble

import com.deepwork.app.domain.repository.SessionReflectionPromptTracker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class FakeSessionReflectionPromptTracker : SessionReflectionPromptTracker {
    private val promptSessionId = MutableStateFlow<String?>(null)

    var clearCallCount = 0

    override val pendingSessionId: StateFlow<String?> = promptSessionId

    override fun trackSession(sessionId: String) = Unit

    override fun markSessionCompleted(sessionId: String) = Unit

    override fun consumePrompt(sessionId: String) = Unit

    override fun clear() {
        clearCallCount += 1
        promptSessionId.value = null
    }
}
