package com.deepwork.app.platform.oem

import android.content.Context
import android.content.Intent
import android.provider.Settings
import com.deepwork.app.domain.repository.OemGuidanceSettingsNavigator
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OemGuidanceSettingsLauncher
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
    ) : OemGuidanceSettingsNavigator {
        override fun openAppSettings() {
            context.startActivity(appDetailsIntent())
        }

        private fun appDetailsIntent() =
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                .setData(android.net.Uri.parse("package:${context.packageName}"))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
