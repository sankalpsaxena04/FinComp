package com.sandev.fincomp.ui.navigation

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.sandev.fincomp.ui.home.HomeScreen
import com.sandev.fincomp.ui.add_edit.AddEditScreen
import com.sandev.fincomp.ui.add_edit.AddEditViewModel
import com.sandev.fincomp.ui.home.HomeViewModel
import com.sandev.fincomp.ui.transactions.TransactionsScreen
import com.sandev.fincomp.ui.insights.InsightsScreen
import com.sandev.fincomp.ui.insights.InsightsViewModel
import com.sandev.fincomp.ui.transactions.TransactionsViewModel

@Composable
fun NavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route,
        enterTransition = {
            slideInHorizontally(
                initialOffsetX = { it },
                animationSpec = spring(stiffness = Spring.StiffnessLow)
            ) + fadeIn(animationSpec = spring(stiffness = Spring.StiffnessLow))
        },
        exitTransition = {
            slideOutHorizontally(
                targetOffsetX = { -it },
                animationSpec = spring(stiffness = Spring.StiffnessLow)
            ) + fadeOut(animationSpec = spring(stiffness = Spring.StiffnessLow))
        },
        popEnterTransition = {
            slideInHorizontally(
                initialOffsetX = { -it },
                animationSpec = spring(stiffness = Spring.StiffnessLow)
            ) + fadeIn(animationSpec = spring(stiffness = Spring.StiffnessLow))
        },
        popExitTransition = {
            slideOutHorizontally(
                targetOffsetX = { it },
                animationSpec = spring(stiffness = Spring.StiffnessLow)
            ) + fadeOut(animationSpec = spring(stiffness = Spring.StiffnessLow))
        }
    ) {
        composable(route = Screen.Home.route) { backStackEntry ->
            val parentEntry = remember (backStackEntry){
                navController.getBackStackEntry(Screen.Home.route)
            }
            val viewModel: HomeViewModel = hiltViewModel(parentEntry)
            HomeScreen(
                onAddTransactionClick = {
                    navController.navigate(Screen.AddEditTransaction.passId())
                },
                onViewAllTransactionsClick = {
                    navController.navigate(Screen.Transactions.route)
                },
                onInsightsClick = {
                    navController.navigate(Screen.Insights.route)
                },
                viewModel = viewModel
            )
        }
        composable(route = Screen.Transactions.route) {backStackEntry->
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(Screen.Home.route)
            }
            val viewModel: TransactionsViewModel = hiltViewModel(parentEntry)

            TransactionsScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onTransactionClick = { id ->
                    navController.navigate(Screen.AddEditTransaction.passId(id))
                },
                viewModel = viewModel
            )
        }
        composable(route = Screen.Insights.route) { backStackEntry->
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(Screen.Home.route)
            }
            val viewModel: InsightsViewModel = hiltViewModel(parentEntry)
            InsightsScreen(
                viewModel = viewModel,
                onBackClick = { navController.popBackStack() }
            )
        }
        composable(
            route = Screen.AddEditTransaction.route,
            arguments = listOf(
                navArgument("id") {
                    type = NavType.LongType
                    defaultValue = -1L
                }
            )
        ) { backStackEntry->
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(Screen.Home.route)
            }
            val viewModel: AddEditViewModel = hiltViewModel(parentEntry)
            AddEditScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onSaveSuccess = {
                    navController.popBackStack()
                },
                viewModel = viewModel
            )
        }
    }
}
