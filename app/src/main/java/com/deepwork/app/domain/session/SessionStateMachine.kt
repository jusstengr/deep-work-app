package com.deepwork.app.domain.session

import com.deepwork.app.domain.model.SessionStatus

class SessionStateMachine {
    fun canTransition(
        from: SessionStatus,
        to: SessionStatus,
    ): Boolean =
        when (from) {
            SessionStatus.ACTIVE ->
                to in
                    setOf(
                        SessionStatus.INTERRUPTED,
                        SessionStatus.COMPLETED,
                        SessionStatus.QUIT,
                        SessionStatus.INTERRUPTED_RECOVERED,
                    )

            SessionStatus.INTERRUPTED ->
                to in
                    setOf(
                        SessionStatus.ACTIVE,
                        SessionStatus.COMPLETED,
                        SessionStatus.QUIT,
                        SessionStatus.INTERRUPTED_RECOVERED,
                    )

            SessionStatus.COMPLETED,
            SessionStatus.QUIT,
            SessionStatus.INTERRUPTED_RECOVERED,
            -> false
        }

    fun requireTransition(
        from: SessionStatus,
        to: SessionStatus,
    ) {
        require(canTransition(from, to)) {
            "Cannot transition session from $from to $to."
        }
    }

    fun isLive(status: SessionStatus): Boolean = status == SessionStatus.ACTIVE || status == SessionStatus.INTERRUPTED

    fun isReflectionEligible(status: SessionStatus): Boolean =
        status in
            setOf(
                SessionStatus.COMPLETED,
                SessionStatus.QUIT,
                SessionStatus.INTERRUPTED_RECOVERED,
            )
}
