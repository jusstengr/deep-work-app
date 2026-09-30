package com.deepwork.app.navigation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable

@Composable
fun DeepWorkNavGraph(
    navController: NavHostController,
    contentPadding: PaddingValues,
) {
    NavHost(
        navController = navController,
        startDestination = DeepWorkTab.Focus.route,
        modifier = Modifier.padding(contentPadding),
    ) {
        DeepWorkTab.entries.forEach { tab ->
            composable(route = tab.route) {
                EmptyTabDestination()
            }
        }
    }
}
