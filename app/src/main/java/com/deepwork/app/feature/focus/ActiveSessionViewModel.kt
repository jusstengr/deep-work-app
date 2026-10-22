package com.deepwork.app.feature.focus

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.deepwork.app.core.time.Clock
import com.deepwork.app.domain.repository.BootIdProvider
import com.deepwork.app.domain.repository.NotificationController
import com.deepwork.app.domain.repository.PermissionStateObserver
import com.deepwork.app.domain.repository.SessionRepository
import com.deepwork.app.domain.session.SessionTimeCalculator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import javax.inject.Inject

@HiltViewModel
class ActiveSessionViewModel
    @Inject
    constructor(
        private val bootIdProvider: BootIdProvider,
        private val clock: Clock,
        notificationController: NotificationController,
        permissionStateObserver: PermissionStateObserver,
        sessionRepository: SessionRepository,
        private val sessionProtectionStatusFactory: SessionProtectionStatusFactory,
        private val sessionTimeCalculator: SessionTimeCalculator,
    ) : ViewModel() {
        val uiState: StateFlow<ActiveSessionUiState> =
            combine(
                sessionRepository.observeLiveSession(),
                permissionStateObserver.appBlockingHealth,
                notificationController.health,
                secondTicker(),
            ) { session, appBlockingHealth, notificationHealth, _ ->
                if (session == null) {
                    ActiveSessionUiState(
                        isLoading = false,
                        completedSessionId = sessionRepository.getPendingReflectionPrompt()?.id,
                    )
                } else {
                    val timing =
                        sessionTimeCalculator.calculate(
                            session = session,
                            currentBootId = bootIdProvider.currentBootId(),
                            clock = clock,
                        )
                    val remainingDurationMs =
                        (session.plannedDurationMs - timing.elapsedDurationMs).coerceAtLeast(0)

                    ActiveSessionUiState(
                        isLoading = false,
                        hasLiveSession = true,
                        sessionId = session.id,
                        goal = session.goal,
                        remainingTime = SessionTimeFormatter.formatRemaining(remainingDurationMs),
                        plannedDurationLabel = "${session.plannedDurationMs / MILLIS_PER_MINUTE} min",
                        protectionStatus =
                            sessionProtectionStatusFactory.create(
                                session = session,
                                appBlockingHealth = appBlockingHealth,
                                notificationHealth = notificationHealth,
                            ),
                    )
                }
            }.stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = ActiveSessionUiState(),
            )

        private fun secondTicker(): Flow<Unit> =
            flow {
                while (currentCoroutineContext().isActive) {
                    emit(Unit)
                    delay(TICK_INTERVAL_MS)
                }
            }

        private companion object {
            const val MILLIS_PER_MINUTE = 60_000L
            const val STOP_TIMEOUT_MS = 5_000L
            const val TICK_INTERVAL_MS = 1_000L
        }
    }
