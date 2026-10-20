package com.deepwork.app.feature.focus

object FocusRoutes {
    const val SETUP = "focus/setup"
    const val ACTIVE_SESSION = "focus/active"
    const val ACCESSIBILITY_CONSENT = "focus/accessibility-consent"
    const val QUIT_FRICTION_SESSION_ID_ARGUMENT = "sessionId"
    const val QUIT_FRICTION = "focus/quit/{$QUIT_FRICTION_SESSION_ID_ARGUMENT}"

    fun quitFriction(sessionId: String): String = "focus/quit/$sessionId"
}
