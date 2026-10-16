package com.deepwork.app.platform.service

import com.deepwork.app.domain.model.Session

interface SessionCompletionNotifier {
    fun notifyCompletedSession(session: Session)
}
