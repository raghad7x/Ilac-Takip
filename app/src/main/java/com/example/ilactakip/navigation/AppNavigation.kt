package com.example.ilactakip.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ilactakip.ui.screens.AddMedicineScreen
import com.example.ilactakip.ui.screens.MedicineDetailScreen
import com.example.ilactakip.ui.screens.MedicinesScreen
import com.example.ilactakip.ui.screens.SettingsScreen
import com.example.ilactakip.ui.screens.StatsScreen
import com.example.ilactakip.ui.screens.TodayScreen
import com.example.ilactakip.ui.theme.Crimson
import com.example.ilactakip.ui.theme.Gold
import com.example.ilactakip.viewmodel.MainViewModel
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.unit.dp

sealed class Screen(val route: String, val label: String, val icon: ImageVector) {
    data object Today     : Screen("today",     "Bugün",      Icons.Filled.CalendarToday)
    data object Medicines : Screen("medicines", "İlaçlar",    Icons.AutoMirrored.Filled.List)
    data object Stats     : Screen("stats",     "İstatistik", Icons.Filled.BarChart)
    data object Settings  : Screen("settings",  "Ayarlar",    Icons.Filled.Settings)
}

private val bottomItems = listOf(Screen.Today, Screen.Medicines, Screen.Stats, Screen.Settings)

@Composable
fun AppNavigation(viewModel: MainViewModel) {
    val nav          = rememberNavController()
    val backStack    by nav.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route
    val showBottomBar = bottomItems.any { it.route == currentRoute }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 0.dp                ) {
                    bottomItems.forEach { item ->
                        val selected = currentRoute == item.route
                        NavigationBarItem(
                            selected = selected,
                            onClick  = {
                                nav.navigate(item.route) {
                                    popUpTo(nav.graph.startDestinationId) { saveState = true }
                                    launchSingleTop = true
                                    restoreState    = true
                                }
                            },
                            icon   = { Icon(item.icon, item.label) },
                            label  = { Text(item.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor       = Crimson,
                                selectedTextColor       = Crimson,
                                indicatorColor          = Crimson.copy(alpha = 0.15f),
                                unselectedIconColor     = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor     = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController      = nav,
            startDestination   = Screen.Today.route,
            modifier           = Modifier.padding(padding),
            enterTransition    = { slideInHorizontally { it / 3 } + fadeIn() },
            exitTransition     = { slideOutHorizontally { -it / 3 } + fadeOut() },
            popEnterTransition = { slideInHorizontally { -it / 3 } + fadeIn() },
            popExitTransition  = { slideOutHorizontally { it / 3 } + fadeOut() }
        ) {
            composable(Screen.Today.route)     { TodayScreen(viewModel) { nav.navigate("add") } }
            composable(Screen.Medicines.route) {
                MedicinesScreen(viewModel,
                    onAdd  = { nav.navigate("add") },
                    onOpen = { id -> nav.navigate("detail/$id") })
            }
            composable(Screen.Stats.route)    { StatsScreen(viewModel) }
            composable(Screen.Settings.route) { SettingsScreen(viewModel) }
            composable(
                "add",
                enterTransition = { slideInVertically { it } + fadeIn() },
                exitTransition  = { slideOutVertically { it } + fadeOut() }
            ) { AddMedicineScreen(viewModel) { nav.popBackStack() } }
            composable(
                "detail/{id}",
                arguments       = listOf(navArgument("id") { type = NavType.IntType }),
                enterTransition = { slideInVertically { it } + fadeIn() },
                exitTransition  = { slideOutVertically { it } + fadeOut() }
            ) { entry ->
                MedicineDetailScreen(viewModel, entry.arguments?.getInt("id") ?: 0) { nav.popBackStack() }
            }
        }
    }
}