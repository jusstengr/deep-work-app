package com.deepwork.app.feature.onboarding.ui

import com.deepwork.app.domain.model.HealthReason

data class AccessibilityConsentUiState(
    val stage: AccessibilityConsentStage = AccessibilityConsentStage.DISCLOSURE,
    val unavailableReason: HealthReason? = null,
)
