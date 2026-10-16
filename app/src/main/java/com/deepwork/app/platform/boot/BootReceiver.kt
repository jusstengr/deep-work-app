package com.deepwork.app.platform.boot

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.deepwork.app.domain.repository.ProtectionServiceController
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class BootReceiver : BroadcastReceiver() {
    @Inject
    lateinit var protectionServiceController: ProtectionServiceController

    override fun onReceive(
        context: Context,
        intent: Intent,
    ) {
        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            -> {
                val pendingResult = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        protectionServiceController.startIfLiveProtectionExists()
                    } finally {
                        pendingResult.finish()
                    }
                }
            }
        }
    }
}
