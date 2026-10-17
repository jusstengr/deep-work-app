package com.deepwork.app.platform.permission

import android.content.Context
import android.content.Intent
import android.provider.Settings
import com.deepwork.app.domain.repository.AccessibilitySettingsNavigator
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AccessibilitySettingsLauncher
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
    ) : AccessibilitySettingsNavigator {
        override fun openAccessibilitySettings() {
            context.startActivity(
                Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            )
        }
    }
