package com.deepwork.app.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.CenterFocusStrong
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Person
import androidx.compose.ui.graphics.vector.ImageVector
import com.deepwork.app.R

enum class DeepWorkTab(
    val route: String,
    @StringRes val labelRes: Int,
    val icon: ImageVector,
    val selectedIcon: ImageVector,
) {
    Focus(
        route = "focus",
        labelRes = R.string.tab_focus,
        icon = Icons.Outlined.CenterFocusStrong,
        selectedIcon = Icons.Filled.CenterFocusStrong,
    ),
    Block(
        route = "block",
        labelRes = R.string.tab_block,
        icon = Icons.Outlined.Block,
        selectedIcon = Icons.Filled.Block,
    ),
    History(
        route = "history",
        labelRes = R.string.tab_history,
        icon = Icons.Outlined.History,
        selectedIcon = Icons.Filled.History,
    ),
    Profile(
        route = "profile",
        labelRes = R.string.tab_profile,
        icon = Icons.Outlined.Person,
        selectedIcon = Icons.Filled.Person,
    ),
}
