package com.deepwork.app.feature.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.deepwork.app.domain.repository.SessionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HistorySessionDetailViewModel
    @Inject
    constructor(
        private val sessionRepository: SessionRepository,
    ) : ViewModel() {
        private val state = MutableStateFlow(HistorySessionDetailUiState())
        private var loadedSessionId: String? = null

        val uiState: StateFlow<HistorySessionDetailUiState> = state.asStateFlow()

        fun loadSession(sessionId: String) {
            if (loadedSessionId == sessionId) {
                return
            }

            loadedSessionId = sessionId
            state.value = HistorySessionDetailUiState()
            viewModelScope.launch {
                state.update {
                    HistorySessionDetailUiState(
                        isLoading = false,
                        session = sessionRepository.getSession(sessionId),
                    )
                }
            }
        }
    }
