package com.deepwork.app.domain.repository

interface InterruptionNavigator {
    fun openDeepWork(sessionId: String)

    fun openHome()
}
