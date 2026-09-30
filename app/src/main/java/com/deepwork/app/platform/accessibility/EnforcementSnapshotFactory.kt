package com.deepwork.app.platform.accessibility

import com.deepwork.app.domain.model.OwnerType
import com.deepwork.app.domain.model.ProtectionOwner
import com.deepwork.app.domain.model.QuickBlock
import com.deepwork.app.domain.model.Session
import com.deepwork.app.domain.model.SessionStatus
import javax.inject.Inject

class EnforcementSnapshotFactory
    @Inject
    constructor() {
        fun create(
            liveSession: Session?,
            liveQuickBlocks: List<QuickBlock>,
            excludedPackages: Set<String>,
            nowElapsedRealtimeMs: Long,
            nowEpochMs: Long,
            currentBootId: Int?,
        ): EnforcementSnapshot {
            val ownersByPackage = linkedMapOf<String, ProtectionOwner>()
            val ownerWindows = linkedMapOf<ProtectionOwner, EnforcementOwnerWindow>()

            liveSession
                ?.takeIf { session -> session.status in LIVE_SESSION_STATUSES }
                ?.let { session ->
                    addOwner(
                        owner = ProtectionOwner(session.id, OwnerType.SESSION),
                        packages = session.blockedApps,
                        window =
                            EnforcementOwnerWindow(
                                owner = ProtectionOwner(session.id, OwnerType.SESSION),
                                endsAtElapsedRealtimeMs =
                                    session.startedAtElapsedRealtimeMs + session.plannedDurationMs,
                                endsAtEpochMs = session.startedAtEpochMs + session.plannedDurationMs,
                                bootId = session.bootId,
                            ),
                        excludedPackages = excludedPackages,
                        ownersByPackage = ownersByPackage,
                        ownerWindows = ownerWindows,
                        nowElapsedRealtimeMs = nowElapsedRealtimeMs,
                        nowEpochMs = nowEpochMs,
                        currentBootId = currentBootId,
                    )
                }

            liveQuickBlocks
                .asSequence()
                .filter { quickBlock -> quickBlock.finalizedAtEpochMs == null }
                .sortedByDescending(QuickBlock::endsAtEpochMs)
                .forEach { quickBlock ->
                    val owner = ProtectionOwner(quickBlock.id, OwnerType.QUICK_BLOCK)
                    addOwner(
                        owner = owner,
                        packages = quickBlock.blockedApps,
                        window =
                            EnforcementOwnerWindow(
                                owner = owner,
                                endsAtElapsedRealtimeMs =
                                    quickBlock.startedAtElapsedRealtimeMs + quickBlock.durationMs,
                                endsAtEpochMs = quickBlock.endsAtEpochMs,
                                bootId = quickBlock.bootId,
                            ),
                        excludedPackages = excludedPackages,
                        ownersByPackage = ownersByPackage,
                        ownerWindows = ownerWindows,
                        nowElapsedRealtimeMs = nowElapsedRealtimeMs,
                        nowEpochMs = nowEpochMs,
                        currentBootId = currentBootId,
                    )
                }

            return EnforcementSnapshot(
                blockedPackages = ownersByPackage.keys,
                ownersByPackage = ownersByPackage,
                ownerWindows = ownerWindows,
                endsAtElapsedRealtimeMs =
                    ownerWindows.values.maxOfOrNull(EnforcementOwnerWindow::endsAtElapsedRealtimeMs) ?: 0,
                bootId = currentBootId,
            )
        }

        private fun addOwner(
            owner: ProtectionOwner,
            packages: List<String>,
            window: EnforcementOwnerWindow,
            excludedPackages: Set<String>,
            ownersByPackage: MutableMap<String, ProtectionOwner>,
            ownerWindows: MutableMap<ProtectionOwner, EnforcementOwnerWindow>,
            nowElapsedRealtimeMs: Long,
            nowEpochMs: Long,
            currentBootId: Int?,
        ) {
            if (!window.isActive(nowElapsedRealtimeMs, nowEpochMs, currentBootId)) {
                return
            }

            ownerWindows[owner] = window
            packages
                .asSequence()
                .filterNot(excludedPackages::contains)
                .forEach { packageName -> ownersByPackage.putIfAbsent(packageName, owner) }
        }

        private companion object {
            val LIVE_SESSION_STATUSES = setOf(SessionStatus.ACTIVE, SessionStatus.INTERRUPTED)
        }
    }
