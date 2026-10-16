package com.deepwork.app.platform.service

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProtectionServiceRuntimeState
    @Inject
    constructor() {
        private val runningState = MutableStateFlow(false)

        val isRunning: StateFlow<Boolean> = runningState.asStateFlow()

        fun markRunning() {
            runningState.value = true
        }

        fun markStopped() {
            runningState.value = false
        }
    }
