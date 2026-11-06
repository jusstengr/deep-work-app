package com.deepwork.app.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.navOptions
import com.deepwork.app.core.ui.theme.Charcoal
import com.deepwork.app.core.ui.theme.Graphite
import com.deepwork.app.core.ui.theme.MutedGray
import com.deepwork.app.core.ui.theme.White
import com.deepwork.app.feature.block.BlockRoutes
import com.deepwork.app.feature.focus.FocusRoutes
import com.deepwork.app.feature.profile.ProfileRoutes
import com.deepwork.app.feature.reflection.ReflectionRoutes

@Composable
fun DeepWorkNavigationBar(navController: NavHostController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    Surface(
        modifier =
            Modifier
                .fillMaxWidth()
                .navigationBarsPadding(),
        color = Charcoal,
        contentColor = White,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            HorizontalDivider(color = Graphite, thickness = 1.dp)
            Row(
                modifier = Modifier.fillMaxWidth().height(64.dp),
            ) {
                DeepWorkTab.entries.forEach { tab ->
                    val selected =
                        when (tab) {
                            DeepWorkTab.Focus ->
                                currentDestination?.route in
                                    setOf(
                                        DeepWorkTab.Focus.route,
                                        FocusRoutes.SETUP,
                                        FocusRoutes.ACTIVE_SESSION,
                                        FocusRoutes.ACCESSIBILITY_CONSENT,
                                        ReflectionRoutes.REFLECTION,
                                    )

                            DeepWorkTab.Block ->
                                currentDestination?.route in
                                    setOf(
                                        DeepWorkTab.Block.route,
                                        BlockRoutes.MANAGE_APPS,
                                    )

                            DeepWorkTab.Profile ->
                                currentDestination?.route in
                                    setOf(
                                        DeepWorkTab.Profile.route,
                                        ProfileRoutes.PERSONAL,
                                        ProfileRoutes.FOCUS_DEFAULTS,
                                        ProfileRoutes.PROTECTION,
                                        ProfileRoutes.DATA_AND_PRIVACY,
                                        ProfileRoutes.OEM_GUIDANCE,
                                        ProfileRoutes.PRIVACY,
                                        ProfileRoutes.TERMS,
                                    )

                            else ->
                                currentDestination?.hierarchy?.any { destination ->
                                    destination.route == tab.route
                                } == true
                        }

                    Column(
                        modifier =
                            Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .selectable(
                                    selected = selected,
                                    onClick = {
                                        navController.navigate(
                                            route = tab.route,
                                            navOptions =
                                                navOptions {
                                                    launchSingleTop = true
                                                    restoreState = true
                                                    popUpTo(DeepWorkTab.Focus.route) {
                                                        saveState = true
                                                    }
                                                },
                                        )
                                    },
                                    role = Role.Tab,
                                ),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = if (selected) tab.selectedIcon else tab.icon,
                            contentDescription = null,
                            modifier = Modifier.size(24.dp),
                            tint = if (selected) White else MutedGray,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = stringResource(tab.labelRes),
                            color = if (selected) White else MutedGray,
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}
