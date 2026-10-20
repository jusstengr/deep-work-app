package com.deepwork.app.feature.quitfriction.debug

sealed interface M9QuitFrictionPreparation {
    data class Ready(
        val sessionId: String,
    ) : M9QuitFrictionPreparation

    data object ExistingLiveSession : M9QuitFrictionPreparation
}
