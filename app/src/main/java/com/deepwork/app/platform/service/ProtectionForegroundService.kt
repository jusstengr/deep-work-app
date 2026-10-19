package com.deepwork.app.platform.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.deepwork.app.R
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class ProtectionForegroundService : Service() {
    @Inject
    lateinit var protectionCoordinator: ProtectionCoordinator

    @Inject
    lateinit var runtimeState: ProtectionServiceRuntimeState

    @Inject
    lateinit var completionAlarmScheduler: CompletionAlarmScheduler

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var reconciliationJob: Job? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        startAsForeground()
        runtimeState.markRunning()
        protectionCoordinator.startMonitoring(serviceScope)
    }

    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int,
    ): Int {
        reconciliationJob?.cancel()
        reconciliationJob =
            serviceScope.launch {
                val result = protectionCoordinator.reconcile()
                completionAlarmScheduler.scheduleNextCompletion()
                if (!result.hasLiveProtection && !result.hasLiveSession) {
                    stopSelf(startId)
                    return@launch
                }
                protectionCoordinator.recordHeartbeat()

                while (isActive) {
                    delay(HEARTBEAT_INTERVAL_MS)
                    val heartbeatResult = protectionCoordinator.reconcile()
                    completionAlarmScheduler.scheduleNextCompletion()
                    if (!heartbeatResult.hasLiveProtection && !heartbeatResult.hasLiveSession) {
                        stopSelf()
                        return@launch
                    }
                    protectionCoordinator.recordHeartbeat()
                }
            }
        return START_NOT_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        reconciliationJob?.cancel()
        protectionCoordinator.stopMonitoring()
        runtimeState.markStopped()
        serviceScope.cancel()
        super.onDestroy()
    }

    private fun startAsForeground() {
        val notification =
            NotificationCompat
                .Builder(this, SERVICE_CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_lock_idle_lock)
                .setContentTitle(getString(R.string.protection_service_notification_title))
                .setContentText(getString(R.string.protection_service_notification_text))
                .setCategory(NotificationCompat.CATEGORY_SERVICE)
                .setOngoing(true)
                .build()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                SERVICE_NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE,
            )
        } else {
            startForeground(SERVICE_NOTIFICATION_ID, notification)
        }
    }

    private fun createNotificationChannel() {
        getSystemService(NotificationManager::class.java).createNotificationChannel(
            NotificationChannel(
                SERVICE_CHANNEL_ID,
                getString(R.string.protection_service_notification_channel_name),
                NotificationManager.IMPORTANCE_LOW,
            ),
        )
    }

    companion object {
        private const val HEARTBEAT_INTERVAL_MS = 30_000L
        private const val SERVICE_CHANNEL_ID = "deep_work_protection"
        private const val SERVICE_NOTIFICATION_ID = 2_001

        fun requestReconciliation(context: Context) {
            ContextCompat.startForegroundService(
                context,
                Intent(context, ProtectionForegroundService::class.java),
            )
        }
    }
}
