package com.deepwork.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.lifecycleScope
import com.deepwork.app.core.ui.theme.DeepWorkTheme
import com.deepwork.app.domain.repository.AccessibilitySettingsNavigator
import com.deepwork.app.domain.repository.DiagnosticsExporter
import com.deepwork.app.domain.repository.DndPolicyAccessNavigator
import com.deepwork.app.domain.repository.OemGuidanceSettingsNavigator
import com.deepwork.app.domain.repository.PermissionStateObserver
import com.deepwork.app.domain.repository.ProtectionServiceController
import com.deepwork.app.domain.repository.SessionRepository
import com.deepwork.app.navigation.DeepWorkApp
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject
    lateinit var protectionServiceController: ProtectionServiceController

    @Inject
    lateinit var permissionStateObserver: PermissionStateObserver

    @Inject
    lateinit var accessibilitySettingsNavigator: AccessibilitySettingsNavigator

    @Inject
    lateinit var dndPolicyAccessNavigator: DndPolicyAccessNavigator

    @Inject
    lateinit var diagnosticsExporter: DiagnosticsExporter

    @Inject
    lateinit var oemGuidanceSettingsNavigator: OemGuidanceSettingsNavigator

    @Inject
    lateinit var sessionRepository: SessionRepository

    private var reflectionSessionId by mutableStateOf<String?>(null)
    private var activeSessionId by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        reflectionSessionId = intent.reflectionSessionId()
        activeSessionId = intent.activeSessionId()
        setContent {
            DeepWorkTheme {
                DeepWorkApp(
                    onOpenAccessibilitySettings = accessibilitySettingsNavigator::openAccessibilitySettings,
                    onOpenDndPolicyAccess = dndPolicyAccessNavigator::openDndPolicyAccessSettings,
                    onOpenOemGuidanceSettings = oemGuidanceSettingsNavigator::openAppSettings,
                    onExportDiagnostics = {
                        lifecycleScope.launch {
                            diagnosticsExporter.exportAndShare()
                        }
                    },
                    reflectionSessionId = reflectionSessionId,
                    onReflectionNavigationHandled = { reflectionSessionId = null },
                    activeSessionId = activeSessionId,
                    onActiveSessionNavigationHandled = { activeSessionId = null },
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        lifecycleScope.launch {
            permissionStateObserver.refresh()
            protectionServiceController.startIfLiveProtectionExists()
            if (reflectionSessionId == null) {
                reflectionSessionId = sessionRepository.getPendingReflectionPrompt()?.id
            }
        }
    }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        reflectionSessionId = intent.reflectionSessionId()
        activeSessionId = intent.activeSessionId()
    }

    private fun android.content.Intent.reflectionSessionId() = getStringExtra(EXTRA_REFLECTION_SESSION_ID)

    private fun android.content.Intent.activeSessionId() = getStringExtra(EXTRA_ACTIVE_SESSION_ID)

    companion object {
        const val EXTRA_REFLECTION_SESSION_ID = "com.deepwork.app.extra.REFLECTION_SESSION_ID"
        const val EXTRA_ACTIVE_SESSION_ID = "com.deepwork.app.extra.ACTIVE_SESSION_ID"
    }
}
