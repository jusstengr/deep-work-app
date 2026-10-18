package com.deepwork.app.platform.accessibility

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.os.SystemClock
import android.view.accessibility.AccessibilityEvent
import com.deepwork.app.platform.apps.SystemPackageExclusions
import com.deepwork.app.platform.diagnostics.DiagnosticLogger
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class DeepWorkAccessibilityService : AccessibilityService() {
    @Inject
    lateinit var enforcementSnapshotUpdater: EnforcementSnapshotUpdater

    @Inject
    lateinit var enforcementSnapshotStore: EnforcementSnapshotStore

    @Inject
    lateinit var accessibilityServiceConnectionState: AccessibilityServiceConnectionState

    @Inject
    lateinit var accessibilityHealthReporter: AccessibilityHealthReporter

    @Inject
    lateinit var systemPackageExclusions: SystemPackageExclusions

    @Inject
    lateinit var blockAttemptRecorder: BlockAttemptRecorder

    @Inject
    lateinit var diagnosticLogger: DiagnosticLogger

    @Inject
    lateinit var interruptionActivityLauncher: InterruptionActivityLauncher

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile
    private var lastBlockedPackage: String? = null

    @Volatile
    private var lastBlockedAtElapsedRealtimeMs = 0L

    override fun onServiceConnected() {
        super.onServiceConnected()
        accessibilityServiceConnectionState.markConnected()
        enforcementSnapshotUpdater.start()
        accessibilityHealthReporter.report(enforcementSnapshotStore.current(), isConnected = true)
        serviceScope.launch {
            diagnosticLogger.log(EVENT_SERVICE_STARTED)
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        if (event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            return
        }

        val packageName = event.packageName?.toString() ?: return
        if (systemPackageExclusions.isExcluded(packageName)) {
            return
        }

        val nowElapsedRealtimeMs = SystemClock.elapsedRealtime()
        val snapshot = enforcementSnapshotStore.current()
        val owner = snapshot.ownersByPackage[packageName] ?: return
        val ownerWindow = snapshot.ownerWindows[owner] ?: return
        if (
            !snapshot.isPackageBlocked(
                packageName = packageName,
                nowElapsedRealtimeMs = nowElapsedRealtimeMs,
                nowEpochMs = System.currentTimeMillis(),
            )
        ) {
            return
        }
        if (isDebounced(packageName, nowElapsedRealtimeMs)) {
            return
        }

        val redirectSucceeded = performGlobalAction(GLOBAL_ACTION_HOME)
        if (redirectSucceeded) {
            interruptionActivityLauncher.launch(
                source = this,
                owner = owner,
                ownerWindow = ownerWindow,
            )
        }
        serviceScope.launch {
            diagnosticLogger.log(EVENT_APP_DETECTED, packageName)
            blockAttemptRecorder.record(owner, packageName, redirectSucceeded)
            diagnosticLogger.log(
                if (redirectSucceeded) EVENT_BLOCK_ENFORCED else EVENT_BLOCK_ENFORCEMENT_FAILED,
                packageName,
            )
        }
    }

    override fun onInterrupt() {
        markServiceDisconnected()
    }

    override fun onUnbind(intent: Intent): Boolean {
        markServiceDisconnected()
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        markServiceDisconnected()
        super.onDestroy()
    }

    private fun isDebounced(
        packageName: String,
        nowElapsedRealtimeMs: Long,
    ): Boolean {
        val isRepeat =
            packageName == lastBlockedPackage &&
                nowElapsedRealtimeMs - lastBlockedAtElapsedRealtimeMs < DEBOUNCE_DURATION_MS
        if (!isRepeat) {
            lastBlockedPackage = packageName
            lastBlockedAtElapsedRealtimeMs = nowElapsedRealtimeMs
        }
        return isRepeat
    }

    private fun markServiceDisconnected() {
        accessibilityServiceConnectionState.markDisconnected()
        accessibilityHealthReporter.report(enforcementSnapshotStore.current(), isConnected = false)
    }

    private companion object {
        const val DEBOUNCE_DURATION_MS = 1_500L
        const val EVENT_SERVICE_STARTED = "SERVICE_STARTED"
        const val EVENT_APP_DETECTED = "APP_DETECTED"
        const val EVENT_BLOCK_ENFORCED = "BLOCK_ENFORCED"
        const val EVENT_BLOCK_ENFORCEMENT_FAILED = "BLOCK_ENFORCEMENT_FAILED"
    }
}
