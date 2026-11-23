package com.deepwork.app.feature.quitfriction

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.deepwork.app.core.time.Clock
import com.deepwork.app.domain.model.SessionStatus
import com.deepwork.app.domain.protection.SessionProtectionStateCalculator
import com.deepwork.app.domain.repository.BootIdProvider
import com.deepwork.app.domain.repository.NotificationController
import com.deepwork.app.domain.repository.PermissionStateObserver
import com.deepwork.app.domain.repository.SessionReflectionPromptTracker
import com.deepwork.app.domain.repository.SessionRepository
import com.deepwork.app.domain.usecase.QuitSessionCommand
import com.deepwork.app.domain.usecase.QuitSessionResult
import com.deepwork.app.domain.usecase.QuitSessionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class QuitFrictionViewModel
    @Inject
    constructor(
        private val bootIdProvider: BootIdProvider,
        private val clock: Clock,
        private val notificationController: NotificationController,
        private val permissionStateObserver: PermissionStateObserver,
        private val quitSessionUseCase: QuitSessionUseCase,
        private val sessionReflectionPromptTracker: SessionReflectionPromptTracker,
        private val savedStateHandle: SavedStateHandle,
        private val sessionProtectionStateCalculator: SessionProtectionStateCalculator,
        private val sessionRepository: SessionRepository,
    ) : ViewModel() {
        private val state = MutableStateFlow(QuitFrictionUiState())
        private val navigationEvents = MutableSharedFlow<QuitFrictionNavigation>(extraBufferCapacity = 1)

        private var countdownDeadlineElapsedRealtimeMs: Long? = null
        private var loadedSessionId: String? = null
        private var protectionStatusObservation: Job? = null
        private var sessionObservation: Job? = null
        private var hasObservedLiveSession = false
        private var hasRequestedReflection = false

        val uiState: StateFlow<QuitFrictionUiState> = state.asStateFlow()
        val navigation: SharedFlow<QuitFrictionNavigation> = navigationEvents.asSharedFlow()

        init {
            savedStateHandle.get<String>(SESSION_ID_KEY)?.let(::loadSession)
            viewModelScope.launch {
                while (isActive) {
                    refreshCountdown()
                    delay(COUNTDOWN_TICK_MS)
                }
            }
        }

        fun loadSession(sessionId: String) {
            if (loadedSessionId == sessionId) {
                return
            }

            loadedSessionId = sessionId
            savedStateHandle[SESSION_ID_KEY] = sessionId
            countdownDeadlineElapsedRealtimeMs = null
            protectionStatusObservation?.cancel()
            sessionObservation?.cancel()
            protectionStatusObservation = null
            hasObservedLiveSession = false
            hasRequestedReflection = false
            state.value = QuitFrictionUiState()

            sessionObservation =
                viewModelScope.launch {
                    sessionRepository.observeSession(sessionId).collect { session ->
                        val isLiveSession =
                            session?.status == SessionStatus.ACTIVE || session?.status == SessionStatus.INTERRUPTED
                        state.update { current ->
                            current.copy(
                                isLoading = false,
                                isSessionAvailable = isLiveSession,
                                errorMessage =
                                    if (isLiveSession) {
                                        null
                                    } else {
                                        "This session is no longer active."
                                    },
                            )
                        }

                        if (session != null && isLiveSession) {
                            hasObservedLiveSession = true
                            if (protectionStatusObservation == null) {
                                observeProtectionStatus(session)
                            }
                        } else if (
                            session?.status == SessionStatus.COMPLETED &&
                            hasObservedLiveSession
                        ) {
                            openReflection(sessionId)
                        }
                    }
                }
        }

        fun updateReason(value: String) {
            state.update { current -> current.copy(quitReason = value, errorMessage = null) }
        }

        fun continueFromReason() {
            state.update { current ->
                if (!current.canContinueFromReason) {
                    current.copy(errorMessage = "Please share a reason before continuing.")
                } else {
                    current.copy(step = QuitFrictionStep.CONFIRMATION, errorMessage = null)
                }
            }
        }

        fun updateConfirmationPhrase(value: String) {
            state.update { current -> current.copy(confirmationPhrase = value, errorMessage = null) }
        }

        fun beginCountdown() {
            val current = state.value
            if (!current.canBeginCountdown) {
                state.update { it.copy(errorMessage = "Type the phrase exactly to continue.") }
                return
            }

            countdownDeadlineElapsedRealtimeMs =
                QuitFrictionCountdown.deadlineElapsedRealtimeMs(
                    nowElapsedRealtimeMs = clock.elapsedRealtimeMillis(),
                )
            state.update {
                it.copy(
                    step = QuitFrictionStep.COUNTDOWN,
                    remainingCountdownSeconds = QuitFrictionUiState.COUNTDOWN_SECONDS,
                    errorMessage = null,
                )
            }
        }

        fun quitSession() {
            val current = state.value
            val sessionId = loadedSessionId
            if (!current.canQuit || sessionId == null) {
                return
            }

            state.update { it.copy(isQuitting = true, errorMessage = null) }
            viewModelScope.launch {
                when (
                    val result =
                        quitSessionUseCase(
                            QuitSessionCommand(
                                sessionId = sessionId,
                                quitReason = current.quitReason,
                                currentBootId = bootIdProvider.currentBootId(),
                            ),
                        )
                ) {
                    is QuitSessionResult.Quit -> openReflection(sessionId)
                    is QuitSessionResult.InvalidRequest -> showQuitError(result.message)
                    QuitSessionResult.SessionNotFound -> showQuitError("This session could not be found.")
                    QuitSessionResult.SessionNotLive -> openReflectionIfCompleted(sessionId)
                }
            }
        }

        fun leaveFlow() {
            countdownDeadlineElapsedRealtimeMs = null
            loadedSessionId = null
            protectionStatusObservation?.cancel()
            protectionStatusObservation = null
            sessionObservation?.cancel()
            sessionObservation = null
            savedStateHandle.remove<String>(SESSION_ID_KEY)
            state.value = QuitFrictionUiState(isLoading = false)
        }

        private fun refreshCountdown() {
            val deadline = countdownDeadlineElapsedRealtimeMs ?: return
            val remainingSeconds =
                QuitFrictionCountdown.remainingSeconds(
                    deadlineElapsedRealtimeMs = deadline,
                    nowElapsedRealtimeMs = clock.elapsedRealtimeMillis(),
                )
            state.update { current ->
                if (current.remainingCountdownSeconds == remainingSeconds) {
                    current
                } else {
                    current.copy(remainingCountdownSeconds = remainingSeconds)
                }
            }
        }

        private fun observeProtectionStatus(session: com.deepwork.app.domain.model.Session) {
            protectionStatusObservation =
                viewModelScope.launch {
                    combine(
                        permissionStateObserver.appBlockingHealth,
                        notificationController.health,
                    ) { appBlockingHealth, notificationHealth ->
                        sessionProtectionStateCalculator.calculate(
                            session = session,
                            appBlockingHealth = appBlockingHealth,
                            notificationHealth = notificationHealth,
                        )
                    }.collect { protectionState ->
                        state.update { current ->
                            current.copy(
                                headerProtectionStatus =
                                    QuitFrictionHeaderProtectionStatus.from(protectionState),
                            )
                        }
                    }
                }
        }

        private suspend fun openReflectionIfCompleted(sessionId: String) {
            if (sessionRepository.getSession(sessionId)?.status == SessionStatus.COMPLETED) {
                openReflection(sessionId)
            } else {
                showQuitError("This session is no longer active.")
            }
        }

        private suspend fun openReflection(sessionId: String) {
            if (hasRequestedReflection) {
                return
            }

            hasRequestedReflection = true
            countdownDeadlineElapsedRealtimeMs = null
            protectionStatusObservation?.cancel()
            protectionStatusObservation = null
            sessionReflectionPromptTracker.consumePrompt(sessionId)
            navigationEvents.emit(QuitFrictionNavigation.OpenReflection(sessionId))
        }

        private fun showQuitError(message: String) {
            state.update { current -> current.copy(isQuitting = false, errorMessage = message) }
        }

        private companion object {
            const val COUNTDOWN_TICK_MS = 1_000L
            const val SESSION_ID_KEY = "quit_friction_session_id"
        }
    }
