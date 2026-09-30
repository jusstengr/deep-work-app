package com.deepwork.app.platform.accessibility

import com.deepwork.app.domain.model.BlockAttempt
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AccessibilityBlockAttemptPublisher
    @Inject
    constructor() {
        private val attemptFlow = MutableSharedFlow<BlockAttempt>(extraBufferCapacity = BUFFER_CAPACITY)

        val attempts: SharedFlow<BlockAttempt> = attemptFlow.asSharedFlow()

        fun publish(attempt: BlockAttempt) {
            attemptFlow.tryEmit(attempt)
        }

        private companion object {
            const val BUFFER_CAPACITY = 32
        }
    }
