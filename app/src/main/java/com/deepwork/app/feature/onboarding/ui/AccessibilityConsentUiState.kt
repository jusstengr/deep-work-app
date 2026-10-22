package com.deepwork.app.feature.onboarding.ui

import com.deepwork.app.domain.model.HealthReason

data class AccessibilityConsentUiState(
    val stage: AccessibilityConsentStage = AccessibilityConsentStage.UNAVAILABLE,
    val unavailableReason: HealthReason? = null,
)
