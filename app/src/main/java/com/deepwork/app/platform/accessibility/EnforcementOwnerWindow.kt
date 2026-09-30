package com.deepwork.app.platform.accessibility

import com.deepwork.app.domain.model.ProtectionOwner

data class EnforcementOwnerWindow(
    val owner: ProtectionOwner,
    val endsAtElapsedRealtimeMs: Long,
    val endsAtEpochMs: Long,
    val bootId: Int?,
) {
    fun isActive(
        nowElapsedRealtimeMs: Long,
        nowEpochMs: Long,
        currentBootId: Int?,
    ): Boolean {
        val isSameBoot = bootId != null && currentBootId != null && bootId == currentBootId
        return if (isSameBoot) {
            nowElapsedRealtimeMs < endsAtElapsedRealtimeMs
        } else {
            nowEpochMs < endsAtEpochMs
        }
    }
}
