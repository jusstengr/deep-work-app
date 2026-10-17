package com.deepwork.app.feature.onboarding.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.deepwork.app.domain.model.ProtectionHealth
import com.deepwork.app.domain.repository.ConsentRepository
import com.deepwork.app.domain.repository.PermissionStateObserver
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import javax.inject.Inject

@HiltViewModel
class AccessibilityConsentViewModel
    @Inject
    constructor(
        private val consentRepository: ConsentRepository,
        private val permissionStateObserver: PermissionStateObserver,
    ) : ViewModel() {
        private val openSettingsRequests = MutableSharedFlow<Unit>()
        private val state = MutableStateFlow(AccessibilityConsentUiState())

        val uiState: StateFlow<AccessibilityConsentUiState> = state.asStateFlow()
        val openAccessibilitySettings: SharedFlow<Unit> = openSettingsRequests.asSharedFlow()

        init {
            viewModelScope.launch {
                val consent = consentRepository.accessibilityConsent.first()
                if (consent.isCurrentDisclosureAccepted) {
                    showCurrentAvailability()
                }
            }
        }

        fun continueToAccessibilitySettings() {
            viewModelScope.launch {
                if (!consentRepository.accessibilityConsent.first().isCurrentDisclosureAccepted) {
                    consentRepository.recordAccessibilityConsent()
                }
                state.value = AccessibilityConsentUiState(stage = AccessibilityConsentStage.VERIFYING)
                openSettingsRequests.emit(Unit)
            }
        }

        fun declineAccessibilityConsent() {
            state.value = AccessibilityConsentUiState(stage = AccessibilityConsentStage.DECLINED)
        }

        fun reviewDisclosure() {
            state.value = AccessibilityConsentUiState(stage = AccessibilityConsentStage.DISCLOSURE)
        }

        fun onReturnedFromAccessibilitySettings() {
            viewModelScope.launch {
                verifyAccessibilityConnection()
            }
        }

        private suspend fun showCurrentAvailability() {
            permissionStateObserver.refresh()
            val health = permissionStateObserver.appBlockingHealth.value
            state.value =
                if (health.health == ProtectionHealth.ACTIVE) {
                    AccessibilityConsentUiState(stage = AccessibilityConsentStage.AVAILABLE)
                } else {
                    AccessibilityConsentUiState(
                        stage = AccessibilityConsentStage.UNAVAILABLE,
                        unavailableReason = health.reason,
                    )
                }
        }

        private suspend fun verifyAccessibilityConnection() {
            state.value = AccessibilityConsentUiState(stage = AccessibilityConsentStage.VERIFYING)
            permissionStateObserver.refresh()
            val activeHealth =
                withTimeoutOrNull(VERIFICATION_TIMEOUT_MS) {
                    permissionStateObserver.appBlockingHealth.first { health ->
                        health.health == ProtectionHealth.ACTIVE
                    }
                }
            state.value =
                if (activeHealth != null) {
                    AccessibilityConsentUiState(stage = AccessibilityConsentStage.AVAILABLE)
                } else {
                    permissionStateObserver.refresh()
                    AccessibilityConsentUiState(
                        stage = AccessibilityConsentStage.UNAVAILABLE,
                        unavailableReason = permissionStateObserver.appBlockingHealth.value.reason,
                    )
                }
        }

        private companion object {
            const val VERIFICATION_TIMEOUT_MS = 10_000L
        }
    }
