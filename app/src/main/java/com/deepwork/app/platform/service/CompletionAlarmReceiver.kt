package com.deepwork.app.platform.service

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
class CompletionAlarmReceiver : BroadcastReceiver() {
    @Inject
    lateinit var protectionServiceController: ProtectionServiceController

    override fun onReceive(
        context: Context,
        intent: Intent,
    ) {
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
