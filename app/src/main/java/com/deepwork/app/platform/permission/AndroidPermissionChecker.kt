package com.deepwork.app.platform.permission

import android.accessibilityservice.AccessibilityServiceInfo
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.PowerManager
import android.view.accessibility.AccessibilityManager
import androidx.core.content.ContextCompat
import com.deepwork.app.domain.repository.PermissionChecker
import com.deepwork.app.platform.accessibility.AccessibilityServiceConnectionState
import com.deepwork.app.platform.accessibility.DeepWorkAccessibilityService
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AndroidPermissionChecker
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
        private val accessibilityServiceConnectionState: AccessibilityServiceConnectionState,
        private val advancedProtectionDetector: AdvancedProtectionDetector,
    ) : PermissionChecker {
        override fun accessibilityEnabledInSettings(): Boolean =
            context
                .getSystemService(AccessibilityManager::class.java)
                .getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK)
                .any { serviceInfo ->
                    serviceInfo.resolveInfo.serviceInfo.packageName == context.packageName &&
                        serviceInfo.resolveInfo.serviceInfo.name ==
                        DeepWorkAccessibilityService::class.java.name
                }

        override fun accessibilityConnected(): Boolean = accessibilityServiceConnectionState.isConnected.value

        override fun dndAccessGranted(): Boolean =
            context.getSystemService(NotificationManager::class.java).isNotificationPolicyAccessGranted

        override fun postNotificationsGranted(): Boolean =
            Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(
                    context,
                    android.Manifest.permission.POST_NOTIFICATIONS,
                ) == PackageManager.PERMISSION_GRANTED

        override fun advancedProtectionEnabled(): Boolean = advancedProtectionDetector.isAdvancedProtectionEnabled()

        override fun ignoringBatteryOptimizations(): Boolean =
            context
                .getSystemService(PowerManager::class.java)
                .isIgnoringBatteryOptimizations(context.packageName)
    }
