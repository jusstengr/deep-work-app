package com.deepwork.app.domain.repository

import kotlinx.coroutines.flow.StateFlow

/** Tracks an immediate reflection handoff for a session created in this app process. */
interface SessionReflectionPromptTracker {
    val pendingSessionId: StateFlow<String?>

    fun trackSession(sessionId: String)

    fun markSessionCompleted(sessionId: String)

    fun consumePrompt(sessionId: String)

    fun clear()
}
