package com.deepwork.app.feature.quitfriction

sealed interface QuitFrictionNavigation {
    data class OpenReflection(
        val sessionId: String,
    ) : QuitFrictionNavigation
}
