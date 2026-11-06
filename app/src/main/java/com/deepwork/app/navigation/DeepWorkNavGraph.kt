package com.deepwork.app.navigation

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.deepwork.app.feature.block.BlockRoutes
import com.deepwork.app.feature.block.BlocklistScreen
import com.deepwork.app.feature.block.BlocklistViewModel
import com.deepwork.app.feature.block.QuickBlockDetailScreen
import com.deepwork.app.feature.block.QuickBlockScreen
import com.deepwork.app.feature.block.QuickBlockViewModel
import com.deepwork.app.feature.focus.ActiveSessionScreen
import com.deepwork.app.feature.focus.ActiveSessionViewModel
import com.deepwork.app.feature.focus.FocusHomeScreen
import com.deepwork.app.feature.focus.FocusHomeViewModel
import com.deepwork.app.feature.focus.FocusRoutes
import com.deepwork.app.feature.focus.SessionSetupScreen
import com.deepwork.app.feature.focus.SessionSetupViewModel
import com.deepwork.app.feature.history.HistoryRoutes
import com.deepwork.app.feature.history.HistoryScreen
import com.deepwork.app.feature.history.HistorySessionDetailScreen
import com.deepwork.app.feature.history.HistoryViewModel
import com.deepwork.app.feature.onboarding.ui.AccessibilityConsentRoute
import com.deepwork.app.feature.onboarding.ui.AccessibilityConsentViewModel
import com.deepwork.app.feature.onboarding.ui.OemGuidanceScreen
import com.deepwork.app.feature.onboarding.ui.OemGuidanceViewModel
import com.deepwork.app.feature.profile.ProfileDataAndPrivacyScreen
import com.deepwork.app.feature.profile.ProfileFocusDefaultsScreen
import com.deepwork.app.feature.profile.ProfileLegalDocumentScreen
import com.deepwork.app.feature.profile.ProfilePersonalScreen
import com.deepwork.app.feature.profile.ProfileProtectionScreen
import com.deepwork.app.feature.profile.ProfileRoutes
import com.deepwork.app.feature.profile.ProfileScreen
import com.deepwork.app.feature.profile.ProfileViewModel
import com.deepwork.app.feature.quitfriction.QuitFrictionRoute
import com.deepwork.app.feature.reflection.ReflectionRoute
import com.deepwork.app.feature.reflection.ReflectionRoutes

@Composable
fun DeepWorkNavGraph(
    navController: NavHostController,
    contentPadding: PaddingValues,
    onOpenAccessibilitySettings: () -> Unit,
    onOpenDndPolicyAccess: () -> Unit,
    onOpenOemGuidanceSettings: () -> Unit,
    onExportDiagnostics: () -> Unit,
    reflectionSessionId: String? = null,
    onReflectionNavigationHandled: () -> Unit = {},
    activeSessionId: String? = null,
    onActiveSessionNavigationHandled: () -> Unit = {},
) {
    val notificationPermissionLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }

    NavHost(
        navController = navController,
        startDestination = DeepWorkTab.Focus.route,
        modifier = Modifier.padding(contentPadding),
    ) {
        composable(route = DeepWorkTab.Focus.route) {
            FocusHomeScreen(
                viewModel = hiltViewModel<FocusHomeViewModel>(),
                onStartDeepWork = { navController.navigate(FocusRoutes.SETUP) },
                onOpenActiveSession = navController::navigateToActiveSession,
                onOpenReflection = navController::navigateToReflection,
            )
        }
        composable(route = FocusRoutes.SETUP) {
            val viewModel = hiltViewModel<SessionSetupViewModel>()
            SessionSetupScreen(
                viewModel = viewModel,
                onOpenActiveSession = navController::navigateToActiveSession,
                onManageBlockedApps = { navController.navigate(BlockRoutes.MANAGE_APPS) },
                onOpenAppBlockingRepair = {
                    viewModel.dismissUnavailableProtection()
                    navController.navigate(FocusRoutes.ACCESSIBILITY_CONSENT)
                },
                onOpenDndAccess = {
                    viewModel.dismissUnavailableProtection()
                    onOpenDndPolicyAccess()
                },
                onRequestNotificationPermission = {
                    viewModel.dismissUnavailableProtection()
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                },
            )
        }
        composable(
            route = FocusRoutes.ACTIVE_SESSION,
            arguments =
                listOf(
                    navArgument(FocusRoutes.ACTIVE_SESSION_ID_ARGUMENT) {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    },
                ),
        ) { backStackEntry ->
            ActiveSessionScreen(
                viewModel = hiltViewModel<ActiveSessionViewModel>(),
                fallbackSessionId =
                    backStackEntry.arguments?.getString(FocusRoutes.ACTIVE_SESSION_ID_ARGUMENT),
                onSessionFinished = navController::navigateToReflection,
                onQuitSession = { sessionId ->
                    navController.navigate(FocusRoutes.quitFriction(sessionId))
                },
            )
        }
        composable(
            route = FocusRoutes.QUIT_FRICTION,
            arguments =
                listOf(
                    navArgument(FocusRoutes.QUIT_FRICTION_SESSION_ID_ARGUMENT) {
                        type = NavType.StringType
                    },
                ),
        ) { backStackEntry ->
            val sessionId =
                requireNotNull(
                    backStackEntry.arguments?.getString(FocusRoutes.QUIT_FRICTION_SESSION_ID_ARGUMENT),
                )
            QuitFrictionRoute(
                sessionId = sessionId,
                onReturnToSession = navController::popBackStack,
                onSessionQuit = navController::navigateToReflection,
            )
        }
        composable(
            route = ReflectionRoutes.REFLECTION,
            arguments =
                listOf(
                    navArgument(ReflectionRoutes.SESSION_ID_ARGUMENT) {
                        type = NavType.StringType
                    },
                ),
        ) { backStackEntry ->
            val sessionId =
                requireNotNull(
                    backStackEntry.arguments?.getString(ReflectionRoutes.SESSION_ID_ARGUMENT),
                )
            ReflectionRoute(
                sessionId = sessionId,
                onExitToFocus = navController::navigateToFocusHome,
            )
        }
        composable(route = FocusRoutes.ACCESSIBILITY_CONSENT) {
            AccessibilityConsentRoute(
                viewModel = hiltViewModel<AccessibilityConsentViewModel>(),
                onOpenAccessibilitySettings = onOpenAccessibilitySettings,
                onDone = navController::popBackStack,
            )
        }
        composable(route = DeepWorkTab.Block.route) {
            QuickBlockScreen(
                viewModel = hiltViewModel<QuickBlockViewModel>(),
                onManageApps = { navController.navigate(BlockRoutes.MANAGE_APPS) },
                onOpenAppBlockingRepair = { navController.navigate(FocusRoutes.ACCESSIBILITY_CONSENT) },
                onOpenQuickBlock = { quickBlockId ->
                    navController.navigate(BlockRoutes.quickBlockDetail(quickBlockId))
                },
            )
        }
        composable(
            route = BlockRoutes.QUICK_BLOCK_DETAIL,
            arguments =
                listOf(
                    navArgument(BlockRoutes.QUICK_BLOCK_ID_ARGUMENT) {
                        type = NavType.StringType
                    },
                ),
        ) { backStackEntry ->
            QuickBlockDetailScreen(
                quickBlockId =
                    requireNotNull(
                        backStackEntry.arguments?.getString(BlockRoutes.QUICK_BLOCK_ID_ARGUMENT),
                    ),
            )
        }
        composable(route = BlockRoutes.MANAGE_APPS) {
            BlocklistScreen(
                viewModel = hiltViewModel<BlocklistViewModel>(),
                onDone = navController::popBackStack,
            )
        }
        composable(route = DeepWorkTab.History.route) {
            HistoryScreen(
                viewModel = hiltViewModel<HistoryViewModel>(),
                onOpenSession = { sessionId ->
                    navController.navigate(HistoryRoutes.sessionDetail(sessionId))
                },
            )
        }
        composable(
            route = HistoryRoutes.SESSION_DETAIL,
            arguments =
                listOf(
                    navArgument(HistoryRoutes.SESSION_ID_ARGUMENT) {
                        type = NavType.StringType
                    },
                ),
        ) { backStackEntry ->
            HistorySessionDetailScreen(
                sessionId =
                    requireNotNull(
                        backStackEntry.arguments?.getString(HistoryRoutes.SESSION_ID_ARGUMENT),
                    ),
            )
        }
        composable(route = DeepWorkTab.Profile.route) {
            ProfileScreen(
                viewModel = hiltViewModel<ProfileViewModel>(),
                onOpenPersonal = { navController.navigate(ProfileRoutes.PERSONAL) },
                onOpenFocusDefaults = { navController.navigate(ProfileRoutes.FOCUS_DEFAULTS) },
                onOpenProtection = { navController.navigate(ProfileRoutes.PROTECTION) },
                onManageApps = { navController.navigate(BlockRoutes.MANAGE_APPS) },
                onOpenDataAndPrivacy = { navController.navigate(ProfileRoutes.DATA_AND_PRIVACY) },
            )
        }
        composable(route = ProfileRoutes.PERSONAL) {
            ProfilePersonalScreen(viewModel = hiltViewModel<ProfileViewModel>())
        }
        composable(route = ProfileRoutes.FOCUS_DEFAULTS) {
            ProfileFocusDefaultsScreen(viewModel = hiltViewModel<ProfileViewModel>())
        }
        composable(route = ProfileRoutes.PROTECTION) {
            ProfileProtectionScreen(
                viewModel = hiltViewModel<ProfileViewModel>(),
                onOpenAccessibilitySettings = onOpenAccessibilitySettings,
                onOpenDndAccess = onOpenDndPolicyAccess,
                onOpenOemGuidance = { navController.navigate(ProfileRoutes.OEM_GUIDANCE) },
            )
        }
        composable(route = ProfileRoutes.DATA_AND_PRIVACY) {
            ProfileDataAndPrivacyScreen(
                viewModel = hiltViewModel<ProfileViewModel>(),
                appVersion = com.deepwork.app.BuildConfig.VERSION_NAME,
                onExportDiagnostics = onExportDiagnostics,
                onOpenPrivacy = { navController.navigate(ProfileRoutes.PRIVACY) },
                onOpenTerms = { navController.navigate(ProfileRoutes.TERMS) },
                onDataDeleted = navController::navigateToFocusHome,
            )
        }
        composable(route = ProfileRoutes.OEM_GUIDANCE) {
            val viewModel = hiltViewModel<OemGuidanceViewModel>()
            val guidance by viewModel.guidance.collectAsState()
            OemGuidanceScreen(
                guidance = guidance,
                onOpenAppSettings = onOpenOemGuidanceSettings,
                onAcknowledge = navController::popBackStack,
            )
        }
        composable(route = ProfileRoutes.PRIVACY) {
            ProfileLegalDocumentScreen(
                title = "Privacy Policy",
                body = PRIVACY_POLICY_TEXT,
            )
        }
        composable(route = ProfileRoutes.TERMS) {
            ProfileLegalDocumentScreen(
                title = "Terms",
                body = TERMS_TEXT,
            )
        }
    }

    LaunchedEffect(reflectionSessionId) {
        reflectionSessionId?.let { sessionId ->
            navController.navigateToReflection(sessionId)
            onReflectionNavigationHandled()
        }
    }

    LaunchedEffect(activeSessionId) {
        activeSessionId?.let { sessionId ->
            navController.navigateToActiveSession(sessionId)
            onActiveSessionNavigationHandled()
        }
    }
}

private const val PRIVACY_POLICY_TEXT =
    "Deep Work keeps your sessions, goals, reflections, saved apps, and diagnostics on this device. " +
        "It does not use a network connection.\n\n" +
        "When you enable app blocking, Deep Work only uses Accessibility events to identify the app package " +
        "that opened. It does not read screen content, messages, notifications, or anything you type.\n\n" +
        "Diagnostics leave your device only when you choose to export and share them. Deleting data removes " +
        "local records and settings from Deep Work."

private const val TERMS_TEXT =
    "Deep Work is focus support, not an unbreakable lock. Device settings, accessibility availability, and " +
        "Do Not Disturb access can affect what protection is available.\n\n" +
        "Use Quick Block and Deep Work sessions only for your own device. You remain responsible for your " +
        "device settings and the choices you make while using the app."

private fun NavHostController.navigateToActiveSession(sessionId: String? = null) {
    navigate(FocusRoutes.activeSession(sessionId)) {
        launchSingleTop = true
        popUpTo(DeepWorkTab.Focus.route) {
            inclusive = true
        }
    }
}

private fun NavHostController.navigateToReflection(sessionId: String) {
    navigate(ReflectionRoutes.reflection(sessionId)) {
        launchSingleTop = true
        popUpTo(FocusRoutes.ACTIVE_SESSION) {
            inclusive = true
        }
    }
}

private fun NavHostController.navigateToFocusHome() {
    popBackStack()
    navigate(DeepWorkTab.Focus.route) {
        launchSingleTop = true
    }
}
