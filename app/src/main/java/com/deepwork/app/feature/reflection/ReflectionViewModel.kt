package com.deepwork.app.feature.reflection

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.deepwork.app.domain.model.DistractionBucket
import com.deepwork.app.domain.model.GoalOutcome
import com.deepwork.app.domain.repository.SessionReflectionPromptTracker
import com.deepwork.app.domain.repository.SessionRepository
import com.deepwork.app.domain.session.SessionStateMachine
import com.deepwork.app.domain.usecase.ReflectOnSessionCommand
import com.deepwork.app.domain.usecase.ReflectOnSessionResult
import com.deepwork.app.domain.usecase.ReflectOnSessionUseCase
import com.deepwork.app.domain.usecase.SkipSessionReflectionResult
import com.deepwork.app.domain.usecase.SkipSessionReflectionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ReflectionViewModel
    @Inject
    constructor(
        private val reflectOnSessionUseCase: ReflectOnSessionUseCase,
        private val sessionRepository: SessionRepository,
        private val sessionReflectionPromptTracker: SessionReflectionPromptTracker,
        private val sessionStateMachine: SessionStateMachine,
        private val skipSessionReflectionUseCase: SkipSessionReflectionUseCase,
    ) : ViewModel() {
        private val state = MutableStateFlow(ReflectionUiState())
        private val exitEvents = MutableSharedFlow<Unit>(extraBufferCapacity = 1)

        private var loadedSessionId: String? = null

        val uiState: StateFlow<ReflectionUiState> = state.asStateFlow()
        val exit: SharedFlow<Unit> = exitEvents.asSharedFlow()

        fun loadSession(sessionId: String) {
            if (loadedSessionId == sessionId) {
                return
            }

            loadedSessionId = sessionId
            sessionReflectionPromptTracker.consumePrompt(sessionId)
            state.value = ReflectionUiState()
            viewModelScope.launch {
                val session = sessionRepository.getSession(sessionId)
                val isReflectionAvailable =
                    session != null &&
                        sessionStateMachine.isReflectionEligible(session.status) &&
                        session.goalOutcome == null
                state.update {
                    it.copy(
                        isLoading = false,
                        isReflectionAvailable = isReflectionAvailable,
                        isRePrompt = session?.reflectionSkipCount == 1,
                        goal = session?.goal.orEmpty(),
                    )
                }
            }
        }

        fun selectGoalOutcome(goalOutcome: GoalOutcome) {
            state.update { current -> current.copy(goalOutcome = goalOutcome, errorMessage = null) }
        }

        fun selectDistractionBucket(distractionBucket: DistractionBucket) {
            state.update { current -> current.copy(distractionBucket = distractionBucket, errorMessage = null) }
        }

        fun toggleDistractionCategory(category: String) {
            state.update { current ->
                val categories = current.distractionCategories.toMutableSet()
                val wasSelected = !categories.add(category)
                if (wasSelected) {
                    categories.remove(category)
                }
                current.copy(
                    distractionCategories = categories,
                    otherDistraction =
                        if (category == OTHER_CATEGORY && wasSelected) {
                            ""
                        } else {
                            current.otherDistraction
                        },
                )
            }
        }

        fun updateOtherDistraction(value: String) {
            state.update { current -> current.copy(otherDistraction = value) }
        }

        fun submitReflection() {
            val current = state.value
            val sessionId = loadedSessionId
            val goalOutcome = current.goalOutcome
            val distractionBucket = current.distractionBucket
            if (!current.canSubmit || sessionId == null || goalOutcome == null || distractionBucket == null) {
                return
            }

            state.update { it.copy(isSaving = true, errorMessage = null) }
            viewModelScope.launch {
                when (
                    reflectOnSessionUseCase(
                        ReflectOnSessionCommand(
                            sessionId = sessionId,
                            goalOutcome = goalOutcome,
                            distractionBucket = distractionBucket,
                            distractionCategories = current.reflectionCategories(),
                        ),
                    )
                ) {
                    is ReflectOnSessionResult.Reflected -> exitEvents.emit(Unit)
                    ReflectOnSessionResult.ReflectionNotAvailable ->
                        showError(
                            "This reflection is no longer available.",
                        )

                    ReflectOnSessionResult.SessionNotFound ->
                        showError(
                            "This session could not be found.",
                        )
                }
            }
        }

        fun skipReflection() {
            val sessionId = loadedSessionId ?: return
            state.update { it.copy(isSaving = true, errorMessage = null) }
            viewModelScope.launch {
                when (skipSessionReflectionUseCase(sessionId)) {
                    SkipSessionReflectionResult.Skipped -> exitEvents.emit(Unit)
                    SkipSessionReflectionResult.ReflectionNotAvailable ->
                        showError(
                            "This reflection is no longer available.",
                        )
                }
            }
        }

        private fun showError(message: String) {
            state.update { current -> current.copy(isSaving = false, errorMessage = message) }
        }

        private fun ReflectionUiState.reflectionCategories(): Set<String> =
            distractionCategories.mapTo(mutableSetOf()) { category ->
                if (category == OTHER_CATEGORY && otherDistraction.isNotBlank()) {
                    "$OTHER_CATEGORY: ${otherDistraction.trim()}"
                } else {
                    category
                }
            }

        private companion object {
            const val OTHER_CATEGORY = "Other"
        }
    }
