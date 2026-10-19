package com.deepwork.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.lifecycleScope
import com.deepwork.app.core.ui.theme.DeepWorkTheme
import com.deepwork.app.domain.repository.AccessibilitySettingsNavigator
import com.deepwork.app.domain.repository.DndPolicyAccessNavigator
import com.deepwork.app.domain.repository.PermissionStateObserver
import com.deepwork.app.domain.repository.ProtectionServiceController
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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DeepWorkTheme {
                DeepWorkApp(
                    onOpenAccessibilitySettings = accessibilitySettingsNavigator::openAccessibilitySettings,
                    onOpenDndPolicyAccess = dndPolicyAccessNavigator::openDndPolicyAccessSettings,
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        lifecycleScope.launch {
            permissionStateObserver.refresh()
            protectionServiceController.startIfLiveProtectionExists()
        }
    }
}
