package com.deepwork.app.domain.session

import com.deepwork.app.domain.model.SessionStatus
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SessionStateMachineTest {
    private val stateMachine = SessionStateMachine()

    @Test
    fun activeSessionCanBeInterruptedCompletedOrQuit() {
        assertTrue(stateMachine.canTransition(SessionStatus.ACTIVE, SessionStatus.INTERRUPTED))
        assertTrue(stateMachine.canTransition(SessionStatus.ACTIVE, SessionStatus.COMPLETED))
        assertTrue(stateMachine.canTransition(SessionStatus.ACTIVE, SessionStatus.QUIT))
    }

    @Test
    fun interruptedSessionCanRecoverOrEnd() {
        assertTrue(stateMachine.canTransition(SessionStatus.INTERRUPTED, SessionStatus.ACTIVE))
        assertTrue(stateMachine.canTransition(SessionStatus.INTERRUPTED, SessionStatus.COMPLETED))
        assertTrue(stateMachine.canTransition(SessionStatus.INTERRUPTED, SessionStatus.QUIT))
    }

    @Test
    fun finalStateCannotTransitionAgain() {
        assertFalse(stateMachine.canTransition(SessionStatus.COMPLETED, SessionStatus.ACTIVE))
        assertFalse(stateMachine.canTransition(SessionStatus.QUIT, SessionStatus.COMPLETED))
        assertFalse(stateMachine.canTransition(SessionStatus.INTERRUPTED_RECOVERED, SessionStatus.QUIT))
    }
}
