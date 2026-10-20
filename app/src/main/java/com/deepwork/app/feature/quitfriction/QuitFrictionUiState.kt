package com.deepwork.app.feature.quitfriction

data class QuitFrictionUiState(
    val isLoading: Boolean = true,
    val isSessionAvailable: Boolean = false,
    val headerProtectionStatus: QuitFrictionHeaderProtectionStatus? = null,
    val step: QuitFrictionStep = QuitFrictionStep.REASON,
    val quitReason: String = "",
    val confirmationPhrase: String = "",
    val remainingCountdownSeconds: Int = COUNTDOWN_SECONDS,
    val isQuitting: Boolean = false,
    val errorMessage: String? = null,
) {
    val canContinueFromReason: Boolean
        get() = quitReason.isNotBlank()

    val canBeginCountdown: Boolean
        get() = confirmationPhrase == REQUIRED_PHRASE

    val canQuit: Boolean
        get() = step == QuitFrictionStep.COUNTDOWN && remainingCountdownSeconds == 0 && !isQuitting

    companion object {
        const val COUNTDOWN_SECONDS = 60
        const val REQUIRED_PHRASE = "I WANT TO QUIT THIS SESSION"
    }
}
