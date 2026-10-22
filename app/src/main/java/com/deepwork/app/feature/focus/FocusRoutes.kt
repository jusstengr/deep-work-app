package com.deepwork.app.feature.focus

import android.net.Uri

object FocusRoutes {
    const val SETUP = "focus/setup"
    const val ACTIVE_SESSION_ID_ARGUMENT = "sessionId"
    const val ACTIVE_SESSION = "focus/active?$ACTIVE_SESSION_ID_ARGUMENT={$ACTIVE_SESSION_ID_ARGUMENT}"
    const val ACCESSIBILITY_CONSENT = "focus/accessibility-consent"
    const val QUIT_FRICTION_SESSION_ID_ARGUMENT = "sessionId"
    const val QUIT_FRICTION = "focus/quit/{$QUIT_FRICTION_SESSION_ID_ARGUMENT}"

    fun quitFriction(sessionId: String): String = "focus/quit/$sessionId"

    fun activeSession(sessionId: String?): String =
        sessionId?.let { "focus/active?$ACTIVE_SESSION_ID_ARGUMENT=${Uri.encode(it)}" } ?: "focus/active"
}
