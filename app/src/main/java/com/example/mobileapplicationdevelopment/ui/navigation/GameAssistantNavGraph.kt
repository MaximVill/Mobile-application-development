package com.example.mobileapplicationdevelopment.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

private data class BottomNavItem(
    val destination: NavigationDestination,
    val icon: ImageVector
)

private val bottomNavItems = listOf(
    BottomNavItem(GamesDestination, Icons.Default.SportsEsports),
    BottomNavItem(DealsDestination, Icons.Default.LocalOffer),
    BottomNavItem(FeedDestination, Icons.Default.Newspaper)
)

/**
 * Root composable hosting bottom navigation and [NavHost] for all Game Assistant screens.
 */
@Composable
fun GameAssistantApp(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val showBottomBar = bottomNavItems.any { item ->
        currentDestination?.hierarchy?.any {
            it.route?.startsWith(item.destination.route) == true
        } == true
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomNavItems.forEach { item ->
                        val selected = currentDestination?.hierarchy?.any {
                            it.route?.startsWith(item.destination.route) == true
                        } == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(item.destination.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = item.destination.title
                                )
                            },
                            label = { Text(text = item.destination.title) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        GameAssistantNavHost(
            navController = navController,
            modifier = Modifier.padding(innerPadding)
        )
    }
}

@Composable
fun GameAssistantNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = GamesDestination.route,
        modifier = modifier
    ) {
        composable(route = GamesDestination.route) {
            ScreenPlaceholder(title = GamesDestination.title)
        }

        composable(
            route = GameDetailDestination.routeWithArgs,
            arguments = listOf(
                navArgument(GameDetailDestination.GAME_ID_ARG) {
                    type = NavType.IntType
                }
            )
        ) {
            ScreenPlaceholder(title = GameDetailDestination.title)
        }

        composable(
            route = DealsDestination.routeWithArgs,
            arguments = listOf(
                navArgument(DealsDestination.QUERY_ARG) {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) {
            ScreenPlaceholder(title = DealsDestination.title)
        }

        composable(route = FeedDestination.route) {
            ScreenPlaceholder(title = FeedDestination.title)
        }
    }
}

@Composable
private fun ScreenPlaceholder(title: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(text = title)
    }
}
