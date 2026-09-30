package com.deepwork.app.platform.accessibility

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AccessibilityServiceConnectionState
    @Inject
    constructor() {
        private val connectedFlow = MutableStateFlow(false)

        val isConnected: StateFlow<Boolean> = connectedFlow.asStateFlow()

        fun markConnected() {
            connectedFlow.value = true
        }

        fun markDisconnected() {
            connectedFlow.value = false
        }
    }
