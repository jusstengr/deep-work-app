package com.deepwork.app.feature.reflection

object ReflectionRoutes {
    const val SESSION_ID_ARGUMENT = "sessionId"
    const val REFLECTION = "reflection/{$SESSION_ID_ARGUMENT}"

    fun reflection(sessionId: String): String = "reflection/$sessionId"
}
