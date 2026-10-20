package com.deepwork.app.feature.quitfriction

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class QuitFrictionUiStateTest {
    @Test
    fun requiresANonBlankReasonBeforeContinuing() {
        assertFalse(QuitFrictionUiState(quitReason = "   ").canContinueFromReason)
        assertTrue(QuitFrictionUiState(quitReason = "I need to take a call").canContinueFromReason)
    }

    @Test
    fun requiresTheExactConfirmationPhraseBeforeStartingCountdown() {
        assertFalse(
            QuitFrictionUiState(
                confirmationPhrase = "I want to quit this session",
            ).canBeginCountdown,
        )
        assertTrue(
            QuitFrictionUiState(
                confirmationPhrase = QuitFrictionUiState.REQUIRED_PHRASE,
            ).canBeginCountdown,
        )
    }

    @Test
    fun unlocksQuitOnlyWhenCountdownHasFinished() {
        assertFalse(
            QuitFrictionUiState(
                step = QuitFrictionStep.COUNTDOWN,
                remainingCountdownSeconds = 1,
            ).canQuit,
        )
        assertTrue(
            QuitFrictionUiState(
                step = QuitFrictionStep.COUNTDOWN,
                remainingCountdownSeconds = 0,
            ).canQuit,
        )
    }

    @Test
    fun countdownUsesItsDeadlineInsteadOfTickCount() {
        val deadline = QuitFrictionCountdown.deadlineElapsedRealtimeMs(nowElapsedRealtimeMs = 10_000)

        assertTrue(deadline == 70_000L)
        assertTrue(
            QuitFrictionCountdown.remainingSeconds(
                deadlineElapsedRealtimeMs = deadline,
                nowElapsedRealtimeMs = 10_001,
            ) == 60,
        )
        assertTrue(
            QuitFrictionCountdown.remainingSeconds(
                deadlineElapsedRealtimeMs = deadline,
                nowElapsedRealtimeMs = 70_000,
            ) == 0,
        )
    }
}
