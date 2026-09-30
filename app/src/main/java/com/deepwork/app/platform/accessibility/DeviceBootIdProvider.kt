package com.deepwork.app.platform.accessibility

import android.content.Context
import android.provider.Settings
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DeviceBootIdProvider
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
    ) {
        fun currentBootId(): Int? =
            runCatching {
                Settings.Global.getInt(context.contentResolver, Settings.Global.BOOT_COUNT)
            }.getOrNull()
    }
