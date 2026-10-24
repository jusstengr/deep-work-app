package com.deepwork.app.platform.service

import com.deepwork.app.core.time.Clock
import com.deepwork.app.domain.model.HealthEvent
import com.deepwork.app.domain.model.HealthSnapshot
import com.deepwork.app.domain.model.OwnerType
import com.deepwork.app.domain.model.ProtectionOwner
import com.deepwork.app.domain.model.QuickBlock
import com.deepwork.app.domain.model.Session
import com.deepwork.app.domain.model.SessionStatus
import com.deepwork.app.domain.protection.IntegrityCalculator
import com.deepwork.app.domain.repository.BlockingController
import com.deepwork.app.domain.repository.BootIdProvider
import com.deepwork.app.domain.repository.HealthEventRepository
import com.deepwork.app.domain.repository.NotificationController
import com.deepwork.app.domain.repository.PermissionStateObserver
import com.deepwork.app.domain.repository.QuickBlockRepository
import com.deepwork.app.domain.repository.SessionReflectionPromptTracker
import com.deepwork.app.domain.repository.SessionRepository
import com.deepwork.app.domain.session.SessionRecovery
import com.deepwork.app.platform.diagnostics.DiagnosticLogger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProtectionCoordinator
    @Inject
    constructor(
        private val sessionRepository: SessionRepository,
        private val sessionReflectionPromptTracker: SessionReflectionPromptTracker,
        private val quickBlockRepository: QuickBlockRepository,
        private val healthEventRepository: HealthEventRepository,
        private val blockingController: BlockingController,
        private val notificationController: NotificationController,
        private val permissionStateObserver: PermissionStateObserver,
        private val sessionCompletionNotifier: SessionCompletionNotifier,
        private val bootIdProvider: BootIdProvider,
        private val diagnosticLogger: DiagnosticLogger,
        private val clock: Clock,
        private val sessionRecovery: SessionRecovery = SessionRecovery(),
        private val integrityCalculator: IntegrityCalculator = IntegrityCalculator(),
    ) {
        private val reconciliationMutex = Mutex()
        private var healthMonitorJobs = emptyList<Job>()

        fun startMonitoring(scope: CoroutineScope) {
            stopMonitoring()
            permissionStateObserver.startMonitoring(scope)
            healthMonitorJobs =
                listOf(
                    scope.launch {
                        blockingController.health.collect(::recordBlockingHealthForLiveOwners)
                    },
                    scope.launch {
                        notificationController.health.collect(::recordNotificationHealthForLiveSession)
                    },
                )
        }

        fun stopMonitoring() {
            healthMonitorJobs.forEach(Job::cancel)
            healthMonitorJobs = emptyList()
            permissionStateObserver.stopMonitoring()
        }

        suspend fun reconcile(): ProtectionReconciliationResult =
            reconciliationMutex.withLock {
                permissionStateObserver.refresh()
                val currentBootId = bootIdProvider.currentBootId()
                val liveSession = sessionRepository.observeLiveSession().first()
                val sessionIsLive =
                    liveSession?.let { session -> reconcileSession(session, currentBootId) } ?: false
                val quickBlocks = quickBlockRepository.observeUnfinalizedQuickBlocks().first()
                val quickBlockHasProtection =
                    quickBlocks.fold(false) { hasLiveProtection, quickBlock ->
                        reconcileQuickBlock(quickBlock, currentBootId) || hasLiveProtection
                    }

                restoreStaleDndFilters(liveSession?.id)

                ProtectionReconciliationResult(
                    hasLiveProtection =
                        quickBlockHasProtection ||
                            (liveSession?.hasRequestedProtection() == true && sessionIsLive),
                    hasLiveSession = sessionIsLive,
                )
            }

        suspend fun recordHeartbeat() {
            diagnosticLogger.log(EVENT_HEARTBEAT)
        }

        private suspend fun reconcileSession(
            session: Session,
            currentBootId: Int?,
        ): Boolean {
            val recovery = sessionRecovery.recover(session, currentBootId, clock)
            if (recovery.session != session) {
                sessionRepository.saveSession(recovery.session)
            }

            if (recovery.isFinalized) {
                if (recovery.session.status == SessionStatus.COMPLETED) {
                    sessionReflectionPromptTracker.markSessionCompleted(recovery.session.id)
                }
                finalizeSession(recovery.session, currentBootId)
                return false
            }

            val owner = ProtectionOwner(id = recovery.session.id, type = OwnerType.SESSION)
            if (recovery.session.blockedApps.isNotEmpty()) {
                blockingController.startProtecting(
                    owner = owner,
                    packages = recovery.session.blockedApps.toSet(),
                    endsAtElapsedMs = clock.elapsedRealtimeMillis() + recovery.remainingDurationMs,
                )
                recordHealthIfChanged(owner, blockingController.health.first())
            }
            if (recovery.session.notificationProtectionEnabled) {
                notificationController.recheck(owner)
                recordHealthIfChanged(owner, notificationController.health.first())
            }

            return true
        }

        private fun Session.hasRequestedProtection(): Boolean =
            blockedApps.isNotEmpty() || notificationProtectionEnabled

        private suspend fun finalizeSession(
            session: Session,
            currentBootId: Int?,
        ) {
            val owner = ProtectionOwner(id = session.id, type = OwnerType.SESSION)
            if (session.blockedApps.isNotEmpty()) {
                blockingController.stopProtecting(owner)
            }
            if (session.notificationProtectionEnabled) {
                notificationController.restore(owner)
            }

            val persistedSession = sessionRepository.getSession(session.id) ?: session
            val actualDurationMs = persistedSession.actualDurationMs ?: 0
            val integrity =
                integrityCalculator.calculate(
                    session = persistedSession,
                    endedAtEpochMs = persistedSession.endedAtEpochMs ?: clock.currentTimeMillis(),
                    endedAtElapsedRealtimeMs =
                        persistedSession.startedAtElapsedRealtimeMs + actualDurationMs,
                    currentBootId = currentBootId,
                    healthEvents = healthEventRepository.observeEvents(owner).first(),
                )
            val finalizedSession =
                persistedSession.copy(
                    integrityState = integrity.integrityState,
                    protectedDurationMs = integrity.protectedDurationMs,
                )
            sessionRepository.saveSession(finalizedSession)
            diagnosticLogger.log(EVENT_SESSION_FINALIZED, finalizedSession.id)

            if (finalizedSession.status == SessionStatus.COMPLETED) {
                sessionCompletionNotifier.notifyCompletedSession(finalizedSession)
            }
        }

        private suspend fun reconcileQuickBlock(
            quickBlock: QuickBlock,
            currentBootId: Int?,
        ): Boolean {
            val owner = ProtectionOwner(id = quickBlock.id, type = OwnerType.QUICK_BLOCK)
            if (quickBlockHasExpired(quickBlock, currentBootId)) {
                blockingController.stopProtecting(owner)
                quickBlockRepository.finalizeQuickBlock(quickBlock.id, clock.currentTimeMillis())
                diagnosticLogger.log(EVENT_QUICK_BLOCK_FINALIZED, quickBlock.id)
                return false
            }

            blockingController.startProtecting(
                owner = owner,
                packages = quickBlock.blockedApps.toSet(),
                endsAtElapsedMs = quickBlockEndsAtElapsedRealtimeMs(quickBlock, currentBootId),
            )
            recordHealthIfChanged(owner, blockingController.health.first())
            return true
        }

        private suspend fun restoreStaleDndFilters(liveSessionId: String?) {
            sessionRepository
                .observeSessionsWithPriorInterruptionFilter()
                .first()
                .filter { session -> session.id != liveSessionId }
                .forEach { session ->
                    val owner = ProtectionOwner(id = session.id, type = OwnerType.SESSION)
                    notificationController.restore(owner)
                    recordHealthIfChanged(owner, notificationController.health.first())
                }
        }

        private suspend fun recordBlockingHealthForLiveOwners(snapshot: HealthSnapshot) {
            val session = sessionRepository.observeLiveSession().first()
            if (session?.blockedApps?.isNotEmpty() == true) {
                recordHealthIfChanged(
                    owner = ProtectionOwner(session.id, OwnerType.SESSION),
                    snapshot = snapshot,
                )
            }
            quickBlockRepository
                .observeUnfinalizedQuickBlocks()
                .first()
                .forEach { quickBlock ->
                    recordHealthIfChanged(
                        owner = ProtectionOwner(quickBlock.id, OwnerType.QUICK_BLOCK),
                        snapshot = snapshot,
                    )
                }
        }

        private suspend fun recordNotificationHealthForLiveSession(snapshot: HealthSnapshot) {
            val session = sessionRepository.observeLiveSession().first()
            if (session?.notificationProtectionEnabled == true) {
                recordHealthIfChanged(
                    owner = ProtectionOwner(session.id, OwnerType.SESSION),
                    snapshot = snapshot,
                )
            }
        }

        private suspend fun recordHealthIfChanged(
            owner: ProtectionOwner,
            snapshot: HealthSnapshot,
        ) {
            val latestEvent =
                healthEventRepository
                    .observeEvents(owner)
                    .first()
                    .lastOrNull { event -> event.mechanism == snapshot.mechanism }
            if (latestEvent?.health == snapshot.health && latestEvent.reason == snapshot.reason) {
                return
            }

            healthEventRepository.recordEvent(
                HealthEvent(
                    ownerId = owner.id,
                    ownerType = owner.type,
                    mechanism = snapshot.mechanism,
                    health = snapshot.health,
                    reason = snapshot.reason,
                    timestampEpochMs = clock.currentTimeMillis(),
                    elapsedRealtimeMs = clock.elapsedRealtimeMillis(),
                ),
            )
        }

        private fun quickBlockHasExpired(
            quickBlock: QuickBlock,
            currentBootId: Int?,
        ): Boolean =
            if (quickBlock.bootId != null && quickBlock.bootId == currentBootId) {
                clock.elapsedRealtimeMillis() >= quickBlock.startedAtElapsedRealtimeMs + quickBlock.durationMs
            } else {
                clock.currentTimeMillis() >= quickBlock.endsAtEpochMs
            }

        private fun quickBlockEndsAtElapsedRealtimeMs(
            quickBlock: QuickBlock,
            currentBootId: Int?,
        ): Long =
            if (quickBlock.bootId != null && quickBlock.bootId == currentBootId) {
                quickBlock.startedAtElapsedRealtimeMs + quickBlock.durationMs
            } else {
                clock.elapsedRealtimeMillis() +
                    (quickBlock.endsAtEpochMs - clock.currentTimeMillis()).coerceAtLeast(0)
            }

        private companion object {
            const val EVENT_HEARTBEAT = "HEARTBEAT"
            const val EVENT_QUICK_BLOCK_FINALIZED = "QUICK_BLOCK_FINALIZED"
            const val EVENT_SESSION_FINALIZED = "SESSION_FINALIZED"
        }
    }
