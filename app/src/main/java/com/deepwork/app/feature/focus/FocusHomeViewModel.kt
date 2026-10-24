package com.deepwork.app.feature.focus

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.deepwork.app.domain.repository.SessionReflectionPromptTracker
import com.deepwork.app.domain.repository.SessionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class FocusHomeViewModel
    @Inject
    constructor(
        sessionRepository: SessionRepository,
        private val sessionReflectionPromptTracker: SessionReflectionPromptTracker,
    ) : ViewModel() {
        val uiState: StateFlow<FocusHomeUiState> =
            combine(
                sessionRepository.observeLiveSession(),
                sessionReflectionPromptTracker.pendingSessionId,
            ) { liveSession, pendingReflectionSessionId ->
                FocusHomeUiState(
                    hasLiveSession = liveSession != null,
                    pendingReflectionSessionId = pendingReflectionSessionId,
                )
            }.stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = FocusHomeUiState(),
            )

        fun consumeReflectionPrompt(sessionId: String) {
            sessionReflectionPromptTracker.consumePrompt(sessionId)
        }

        private companion object {
            const val STOP_TIMEOUT_MS = 5_000L
        }
    }
