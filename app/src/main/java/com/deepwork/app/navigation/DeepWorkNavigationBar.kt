package com.deepwork.app.navigation

import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.navOptions

@Composable
fun DeepWorkNavigationBar(navController: NavHostController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    NavigationBar {
        DeepWorkTab.entries.forEach { tab ->
            val selected =
                currentDestination?.hierarchy?.any { destination ->
                    destination.route == tab.route
                } == true

            NavigationBarItem(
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
                icon = {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = null,
                    )
                },
                label = {
                    Text(text = stringResource(tab.labelRes))
                },
            )
        }
    }
}
