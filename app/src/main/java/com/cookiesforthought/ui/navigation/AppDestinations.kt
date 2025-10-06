package com.cookiesforthought.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Cookie
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.ui.graphics.vector.ImageVector

sealed class AppDestination(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    data object Home : AppDestination("home", "Cookie time!", Icons.Outlined.Cookie)
    data object Store : AppDestination("store", "Store", Icons.Outlined.Storefront)
    data object Tips : AppDestination("tips", "Tips", Icons.Outlined.Lightbulb)
    data object Stats : AppDestination("stats", "Stats", Icons.Outlined.BarChart)
    data object Config : AppDestination("config", "Config", Icons.Outlined.Settings)

    // No va en la bottom bar:
    data object Credits : AppDestination("credits", "Créditos", Icons.Outlined.Info)
}

val bottomDestinations = listOf(
    AppDestination.Home,
    AppDestination.Store,
    AppDestination.Tips,
    AppDestination.Stats,
    AppDestination.Config
)
