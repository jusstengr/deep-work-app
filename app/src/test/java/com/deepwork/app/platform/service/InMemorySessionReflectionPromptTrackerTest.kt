package com.deepwork.app.platform.service

import org.junit.Assert.assertEquals
import org.junit.Test

class InMemorySessionReflectionPromptTrackerTest {
    @Test
    fun onlyPromptsForTheTrackedSessionAndConsumesItOnce() {
        val tracker = InMemorySessionReflectionPromptTracker()

        tracker.markSessionCompleted("other-session")
        assertEquals(null, tracker.pendingSessionId.value)

        tracker.trackSession("current-session")
        tracker.markSessionCompleted("other-session")
        assertEquals(null, tracker.pendingSessionId.value)

        tracker.markSessionCompleted("current-session")
        assertEquals("current-session", tracker.pendingSessionId.value)

        tracker.consumePrompt("current-session")
        tracker.markSessionCompleted("current-session")
        assertEquals(null, tracker.pendingSessionId.value)
    }
}
