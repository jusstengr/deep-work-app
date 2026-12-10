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

        fun updateDeepWorkPreset(
            index: Int,
            minutes: Int,
        ) {
            updateSettings { settings ->
                settings.copy(
                    deepWorkPresetMinutes =
                        settings.deepWorkPresetMinutes.withUpdatedPreset(
                            index = index,
                            minutes = minutes,
                        ),
                )
            }
        }

        fun updateAppBlockingDefault(enabled: Boolean) {
            updateSettings { it.copy(appBlockingDefault = enabled) }
        }

        fun updateNotificationProtectionDefault(enabled: Boolean) {
            updateSettings { it.copy(notificationProtectionDefault = enabled) }
        }

        fun updateQuickBlockPreset(
            index: Int,
            minutes: Int,
        ) {
            updateSettings { settings ->
                settings.copy(
                    quickBlockPresetMinutes =
                        settings.quickBlockPresetMinutes.withUpdatedPreset(
                            index = index,
                            minutes = minutes,
                        ),
                )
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
        }
    }

private fun List<Int>.withUpdatedPreset(
    index: Int,
    minutes: Int,
): List<Int> {
    if (index !in indices) {
        return this
    }
    return toMutableList().apply { this[index] = minutes.coerceIn(MIN_DURATION_MINUTES, MAX_DURATION_MINUTES) }
}

private const val MIN_DURATION_MINUTES = 5
private const val MAX_DURATION_MINUTES = 24 * 60
