package com.deepwork.app.platform.boot

import android.content.Context
import android.provider.Settings
import com.deepwork.app.domain.repository.BootIdProvider
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AndroidBootIdProvider
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
    ) : BootIdProvider {
        override fun currentBootId(): Int? =
            runCatching {
                Settings.Global.getInt(context.contentResolver, Settings.Global.BOOT_COUNT)
            }.getOrNull()
    }
