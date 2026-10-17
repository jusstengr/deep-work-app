package com.deepwork.app.domain.repository

import com.deepwork.app.domain.model.AccessibilityConsent
import kotlinx.coroutines.flow.Flow

interface ConsentRepository {
    val accessibilityConsent: Flow<AccessibilityConsent>

    suspend fun recordAccessibilityConsent()
}
