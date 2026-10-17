package com.deepwork.app.domain.model

data class AccessibilityConsent(
    val grantedAtEpochMs: Long?,
    val isCurrentDisclosureAccepted: Boolean,
)
