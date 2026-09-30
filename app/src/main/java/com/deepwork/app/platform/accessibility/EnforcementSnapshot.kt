package com.deepwork.app.platform.accessibility

import com.deepwork.app.domain.model.ProtectionOwner

data class EnforcementSnapshot(
    val blockedPackages: Set<String>,
    val ownersByPackage: Map<String, ProtectionOwner>,
    val ownerWindows: Map<ProtectionOwner, EnforcementOwnerWindow>,
    val endsAtElapsedRealtimeMs: Long,
    val bootId: Int?,
) {
    fun isPackageBlocked(
        packageName: String,
        nowElapsedRealtimeMs: Long,
        nowEpochMs: Long,
    ): Boolean {
        val owner = ownersByPackage[packageName] ?: return false
        val window = ownerWindows[owner] ?: return false
        return window.isActive(nowElapsedRealtimeMs, nowEpochMs, bootId)
    }

    companion object {
        val EMPTY =
            EnforcementSnapshot(
                blockedPackages = emptySet(),
                ownersByPackage = emptyMap(),
                ownerWindows = emptyMap(),
                endsAtElapsedRealtimeMs = 0,
                bootId = null,
            )
    }
}
