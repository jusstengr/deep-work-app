package com.deepwork.app.platform.permission

import android.content.Context
import android.os.Build
import android.security.advancedprotection.AdvancedProtectionManager
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AdvancedProtectionDetector
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
    ) {
        private val enabledState = MutableStateFlow(readCurrentState())

        val isEnabled: StateFlow<Boolean> = enabledState.asStateFlow()

        init {
            registerCallbackIfAvailable()
        }

        fun isAdvancedProtectionEnabled(): Boolean {
            val enabled = readCurrentState()
            enabledState.value = enabled
            return enabled
        }

        private fun readCurrentState(): Boolean =
            if (Build.VERSION.SDK_INT >= API_LEVEL_ADVANCED_PROTECTION) {
                readApi36State()
            } else {
                false
            }

        private fun registerCallbackIfAvailable() {
            if (Build.VERSION.SDK_INT >= API_LEVEL_ADVANCED_PROTECTION) {
                registerApi36Callback()
            }
        }

        @Suppress("NewApi")
        private fun readApi36State(): Boolean =
            context
                .getSystemService(AdvancedProtectionManager::class.java)
                ?.isAdvancedProtectionEnabled
                ?: false

        @Suppress("NewApi")
        private fun registerApi36Callback() {
            context
                .getSystemService(AdvancedProtectionManager::class.java)
                ?.registerAdvancedProtectionCallback(
                    context.mainExecutor,
                ) { enabled ->
                    enabledState.value = enabled
                }
        }

        private companion object {
            const val API_LEVEL_ADVANCED_PROTECTION = 36
        }
    }
