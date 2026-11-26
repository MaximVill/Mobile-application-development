package com.example.mobileapplicationdevelopment.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.mobileapplicationdevelopment.ui.home.HomeScreen
import com.example.mobileapplicationdevelopment.ui.task.TaskDetailsDestination
import com.example.mobileapplicationdevelopment.ui.task.TaskDetailsScreen
import com.example.mobileapplicationdevelopment.ui.task.TaskEditDestination
import com.example.mobileapplicationdevelopment.ui.task.TaskEditScreen
import com.example.mobileapplicationdevelopment.ui.task.TaskEntryDestination
import com.example.mobileapplicationdevelopment.ui.task.TaskEntryScreen

object HomeDestination : NavigationDestination {
    override val route = "home"
    override val title = "Tasks"
}

@Composable
fun TasksNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = HomeDestination.route,
        modifier = modifier
    ) {
        composable(route = HomeDestination.route) {
            HomeScreen(
                onAddTask = { dateEpochDay ->
                    navController.navigate("${TaskEntryDestination.route}/$dateEpochDay")
                },
                onTaskClick = { taskId ->
                    navController.navigate("${TaskDetailsDestination.route}/$taskId")
                }
            )
        }

        composable(
            route = TaskEntryDestination.routeWithArgs,
            arguments = listOf(
                navArgument(TaskEntryDestination.DATE_EPOCH_DAY_ARG) {
                    type = NavType.LongType
                }
            )
        ) {
            TaskEntryScreen(
                navigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = TaskDetailsDestination.routeWithArgs,
            arguments = listOf(
                navArgument(TaskDetailsDestination.TASK_ID_ARG) {
                    type = NavType.IntType
                }
            )
        ) {
            TaskDetailsScreen(
                navigateToEditTask = { taskId ->
                    navController.navigate("${TaskEditDestination.route}/$taskId")
                },
                navigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = TaskEditDestination.routeWithArgs,
            arguments = listOf(
                navArgument(TaskEditDestination.TASK_ID_ARG) {
                    type = NavType.IntType
                }
            )
        ) {
            TaskEditScreen(
                navigateBack = { navController.popBackStack() }
            )
        }
    }
}
