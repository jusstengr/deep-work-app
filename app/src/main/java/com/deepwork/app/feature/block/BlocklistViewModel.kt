package com.deepwork.app.feature.block

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.deepwork.app.core.time.Clock
import com.deepwork.app.domain.model.InstalledApp
import com.deepwork.app.domain.model.SavedBlockApp
import com.deepwork.app.domain.repository.BlocklistRepository
import com.deepwork.app.domain.repository.InstalledAppRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BlocklistViewModel
    @Inject
    constructor(
        private val blocklistRepository: BlocklistRepository,
        private val installedAppRepository: InstalledAppRepository,
        private val clock: Clock,
    ) : ViewModel() {
        private val state = MutableStateFlow(BlocklistUiState())
        private var installedApps: List<InstalledApp> = emptyList()

        val uiState: StateFlow<BlocklistUiState> = state.asStateFlow()

        init {
            viewModelScope.launch {
                blocklistRepository.observeSavedBlockApps().collect { savedApps ->
                    state.update { current ->
                        current.copy(savedPackageNames = savedApps.mapTo(linkedSetOf()) { it.packageName })
                    }
                }
            }
            loadInstalledApps()
        }

        fun setAppSelected(
            packageName: String,
            selected: Boolean,
        ) {
            viewModelScope.launch {
                if (selected) {
                    blocklistRepository.saveBlockApp(
                        SavedBlockApp(
                            packageName = packageName,
                            addedAt = clock.currentTimeMillis(),
                        ),
                    )
                } else {
                    blocklistRepository.removeBlockApp(packageName)
                }
            }
        }

        private fun loadInstalledApps() {
            viewModelScope.launch {
                try {
                    val apps = installedAppRepository.getInstalledApps()
                    installedApps = apps
                    val stalePackageNames =
                        state.value.savedPackageNames - apps.mapTo(mutableSetOf()) { it.packageName }
                    stalePackageNames.forEach { packageName ->
                        blocklistRepository.removeBlockApp(packageName)
                    }
                    state.update {
                        it.copy(
                            installedApps = installedApps,
                            isLoading = false,
                            errorMessage = null,
                        )
                    }
                } catch (_: Exception) {
                    state.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = "Apps could not be loaded. Try again later.",
                        )
                    }
                }
            }
        }
    }
