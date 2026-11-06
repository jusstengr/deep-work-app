package com.deepwork.app.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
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

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            DeepWorkNavigationBar(navController = navController)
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
