package com.example.coursework_23.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.coursework_23.ui.screens.CartScreen
import com.example.coursework_23.ui.screens.DiscoverScreen
import com.example.coursework_23.ui.screens.MenuScreen
import com.example.coursework_23.ui.screens.OrdersScreen
import com.example.coursework_23.ui.screens.ProfileScreen
import com.example.coursework_23.ui.viewmodel.FoodDeliveryViewModel

@Composable
fun AppNavGraph(viewModel: FoodDeliveryViewModel) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: AppDestination.Menu.route
    val cartCount by viewModel.cartBadgeCount.collectAsState()
    val snackbarMessage by viewModel.snackbarMessage.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(snackbarMessage) {
        val msg = snackbarMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearSnackbar()
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            NavigationBar {
                AppDestination.bottomItems.forEach { dest ->
                    val selected = currentRoute == dest.route
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            navController.navigate(dest.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            if (dest == AppDestination.Cart && cartCount > 0) {
                                BadgedBox(badge = { Badge { Text(cartCount.toString()) } }) {
                                    Icon(dest.icon, contentDescription = dest.labelUk)
                                }
                            } else {
                                Icon(dest.icon, contentDescription = dest.labelUk)
                            }
                        },
                        label = { Text(dest.labelUk, maxLines = 1) }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = AppDestination.Menu.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(AppDestination.Menu.route) {
                MenuScreen(
                    viewModel = viewModel,
                    onOpenCart = { navController.navigate(AppDestination.Cart.route) }
                )
            }
            composable(AppDestination.Cart.route) {
                CartScreen(
                    viewModel = viewModel,
                    onOrderPlaced = { navController.navigate(AppDestination.Orders.route) },
                    onOpenProfile = { navController.navigate(AppDestination.Profile.route) }
                )
            }
            composable(AppDestination.Orders.route) {
                OrdersScreen(
                    viewModel = viewModel,
                    onNavigateToCart = { navController.navigate(AppDestination.Cart.route) }
                )
            }
            composable(AppDestination.Discover.route) {
                DiscoverScreen(viewModel = viewModel)
            }
            composable(AppDestination.Profile.route) {
                ProfileScreen(viewModel = viewModel)
            }
        }
    }
}
