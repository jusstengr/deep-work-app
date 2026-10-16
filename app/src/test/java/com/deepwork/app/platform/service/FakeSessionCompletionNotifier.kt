package com.deepwork.app.platform.service

import com.deepwork.app.domain.model.Session

class FakeSessionCompletionNotifier : SessionCompletionNotifier {
    val completedSessions = mutableListOf<Session>()

    override fun notifyCompletedSession(session: Session) {
        completedSessions += session
    }
}
