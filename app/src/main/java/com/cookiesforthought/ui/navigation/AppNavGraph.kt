package com.cookiesforthought.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.cookiesforthought.ui.screens.config.ConfigScreen
import com.cookiesforthought.ui.screens.credits.CreditsScreen
import com.cookiesforthought.ui.screens.home.HomeScreen
import com.cookiesforthought.ui.screens.stats.StatsScreen
import com.cookiesforthought.ui.screens.store.StoreScreen
import com.cookiesforthought.ui.screens.tips.TipsScreen

@Composable
fun AppNavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = AppDestination.Home.route,
        modifier = modifier
    ) {
        composable(AppDestination.Home.route) { HomeScreen() }
        composable(AppDestination.Store.route) { StoreScreen() }
        composable(AppDestination.Tips.route) { TipsScreen() }
        composable(AppDestination.Stats.route) { StatsScreen() }
        composable(AppDestination.Config.route){ ConfigScreen() }
        composable(AppDestination.Credits.route) { CreditsScreen() }
    }
}
