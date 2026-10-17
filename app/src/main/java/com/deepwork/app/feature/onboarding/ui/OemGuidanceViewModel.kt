package com.deepwork.app.feature.onboarding.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.deepwork.app.domain.model.OemGuidance
import com.deepwork.app.domain.repository.OemGuidanceRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OemGuidanceViewModel
    @Inject
    constructor(
        private val oemGuidanceRepository: OemGuidanceRepository,
    ) : ViewModel() {
        private val guidanceState = MutableStateFlow(oemGuidanceRepository.currentGuidance())

        val guidance: StateFlow<OemGuidance> = guidanceState.asStateFlow()

        fun acknowledgeGuidance(onAcknowledged: () -> Unit) {
            viewModelScope.launch {
                oemGuidanceRepository.acknowledgeGuidance()
                onAcknowledged()
            }
        }
    }
