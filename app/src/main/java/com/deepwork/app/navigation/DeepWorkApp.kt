package com.deepwork.app.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.ime
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.navigation.compose.rememberNavController

@Composable
fun DeepWorkApp(
    onOpenAccessibilitySettings: () -> Unit,
    onOpenDndPolicyAccess: () -> Unit,
    onOpenOemGuidanceSettings: () -> Unit,
    onExportDiagnostics: () -> Unit,
    reflectionSessionId: String? = null,
    onReflectionNavigationHandled: () -> Unit = {},
    activeSessionId: String? = null,
    onActiveSessionNavigationHandled: () -> Unit = {},
) {
    val navController = rememberNavController()
    val density = LocalDensity.current
    val isKeyboardVisible = WindowInsets.ime.getBottom(density) > 0

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            if (!isKeyboardVisible) {
                DeepWorkNavigationBar(navController = navController)
            }
        },
    ) { contentPadding ->
        DeepWorkNavGraph(
            navController = navController,
            contentPadding = contentPadding,
            onOpenAccessibilitySettings = onOpenAccessibilitySettings,
            onOpenDndPolicyAccess = onOpenDndPolicyAccess,
            onOpenOemGuidanceSettings = onOpenOemGuidanceSettings,
            onExportDiagnostics = onExportDiagnostics,
            reflectionSessionId = reflectionSessionId,
            onReflectionNavigationHandled = onReflectionNavigationHandled,
            activeSessionId = activeSessionId,
            onActiveSessionNavigationHandled = onActiveSessionNavigationHandled,
        )
    }
}
