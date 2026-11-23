package com.deepwork.app.feature.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.deepwork.app.domain.model.Settings
import com.deepwork.app.domain.model.ThemeMode
import com.deepwork.app.domain.repository.PermissionChecker
import com.deepwork.app.domain.repository.PermissionStateObserver
import com.deepwork.app.domain.repository.SettingsRepository
import com.deepwork.app.domain.usecase.DeleteAllUserDataUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel
    @Inject
    constructor(
        private val deleteAllUserDataUseCase: DeleteAllUserDataUseCase,
        private val permissionChecker: PermissionChecker,
        private val permissionStateObserver: PermissionStateObserver,
        private val settingsRepository: SettingsRepository,
    ) : ViewModel() {
        private val accessibilityAccessGranted =
            MutableStateFlow(permissionChecker.accessibilityEnabledInSettings())
        private val dndAccessGranted = MutableStateFlow(permissionChecker.dndAccessGranted())
        private val isDeletingData = MutableStateFlow(false)
        private val settings =
            settingsRepository.settings.stateIn(
                scope = viewModelScope,
                started = SharingStarted.Eagerly,
                initialValue = Settings(),
            )

        val uiState: StateFlow<ProfileUiState> =
            combine(
                settings,
                accessibilityAccessGranted,
                dndAccessGranted,
                isDeletingData,
            ) { currentSettings, currentAccessibilityAccessGranted, currentDndAccessGranted, deleting ->
                ProfileUiState(
                    settings = currentSettings,
                    accessibilityAccessGranted = currentAccessibilityAccessGranted,
                    dndAccessGranted = currentDndAccessGranted,
                    isDeletingData = deleting,
                )
            }.stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue =
                    ProfileUiState(
                        accessibilityAccessGranted = accessibilityAccessGranted.value,
                        dndAccessGranted = dndAccessGranted.value,
                    ),
            )

        init {
            refreshProtectionStatus()
        }

        fun updateName(name: String) {
            updateSettings { it.copy(userName = name.ifBlank { null }) }
        }

        fun updateTheme(themeMode: ThemeMode) {
            updateSettings { it.copy(themeMode = themeMode) }
        }

        fun updateDefaultDuration(minutes: Int) {
            updateSettings {
                it.copy(
                    defaultDurationMinutes = minutes.coerceIn(MIN_DURATION_MINUTES, MAX_DURATION_MINUTES),
                )
            }
        }

        fun updateNotificationProtectionDefault(enabled: Boolean) {
            updateSettings { it.copy(notificationProtectionDefault = enabled) }
        }

        fun updateQuickBlockDefaultDuration(minutes: Int) {
            updateSettings {
                it.copy(quickBlockDefaultDurationMinutes = minutes.coerceIn(MIN_DURATION_MINUTES, MAX_DURATION_MINUTES))
            }
        }

        fun refreshProtectionStatus() {
            viewModelScope.launch {
                permissionStateObserver.refresh()
                accessibilityAccessGranted.value = permissionChecker.accessibilityEnabledInSettings()
                dndAccessGranted.value = permissionChecker.dndAccessGranted()
            }
        }

        fun deleteAllData(onDeleted: () -> Unit) {
            if (isDeletingData.value) {
                return
            }
            viewModelScope.launch {
                isDeletingData.value = true
                deleteAllUserDataUseCase()
                isDeletingData.value = false
                onDeleted()
            }
        }

        private fun updateSettings(transform: (Settings) -> Settings) {
            viewModelScope.launch {
                settingsRepository.updateSettings(transform(settings.value))
            }
        }

        private companion object {
            const val STOP_TIMEOUT_MS = 5_000L
            const val MIN_DURATION_MINUTES = 1
            const val MAX_DURATION_MINUTES = 24 * 60
        }
    }
