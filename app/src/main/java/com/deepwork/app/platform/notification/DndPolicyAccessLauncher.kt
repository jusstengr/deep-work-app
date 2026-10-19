package com.deepwork.app.platform.notification

import android.content.Context
import android.content.Intent
import android.provider.Settings
import com.deepwork.app.domain.repository.DndPolicyAccessNavigator
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DndPolicyAccessLauncher
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
    ) : DndPolicyAccessNavigator {
        override fun openDndPolicyAccessSettings() {
            context.startActivity(
                Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            )
        }
    }
