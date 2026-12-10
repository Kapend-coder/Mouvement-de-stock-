package com.arsene.stockcaisse.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*
import com.arsene.stockcaisse.ui.screens.*
import com.arsene.stockcaisse.ui.theme.AmberGold
import com.arsene.stockcaisse.ui.theme.RoyalBlue
import com.arsene.stockcaisse.ui.viewmodel.StockViewModel

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Dashboard : Screen("dashboard", "Tableau de Bord", Icons.Default.Dashboard)
    object AddEntry : Screen("add_entry", "Entrée Stock", Icons.Default.AddCircleOutline)
    object Cloture : Screen("cloture", "Clôture", Icons.Default.Summarize)
    object About : Screen("about", "À Propos", Icons.Default.Info)
}

@Composable
fun MainNavigation() {
    val navController = rememberNavController()
    val viewModel: StockViewModel = viewModel()

    val screens = listOf(
        Screen.Dashboard,
        Screen.AddEntry,
        Screen.Cloture,
        Screen.About
    )

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                tonalElevation = 8.dp
            ) {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route

                screens.forEach { screen ->
                    val selected = currentRoute == screen.route
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            if (currentRoute != screen.route) {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                        icon = {
                            Icon(
                                screen.icon,
                                contentDescription = screen.title,
                                tint = if (selected) RoyalBlue else Color.Gray
                            )
                        },
                        label = {
                            Text(
                                text = screen.title,
                                fontSize = 10.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                color = if (selected) RoyalBlue else Color.Gray
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            indicatorColor = AmberGold.copy(alpha = 0.25f)
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Dashboard.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Dashboard.route) {
                DashboardScreen(
                    viewModel = viewModel,
                    onNavigateToAddEntry = { navController.navigate(Screen.AddEntry.route) }
                )
            }
            composable(Screen.AddEntry.route) {
                AddEntryScreen(
                    viewModel = viewModel,
                    onSuccess = { navController.navigate(Screen.Dashboard.route) }
                )
            }
            composable(Screen.Cloture.route) {
                ClotureScreen(viewModel = viewModel)
            }
            composable(Screen.About.route) {
                AboutScreen()
            }
        }
    }
}
