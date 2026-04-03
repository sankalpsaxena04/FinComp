package com.sandev.fincomp.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.sandev.fincomp.ui.home.HomeScreen
import com.sandev.fincomp.ui.add_edit.AddEditScreen
import com.sandev.fincomp.ui.transactions.TransactionsScreen
import com.sandev.fincomp.ui.insights.InsightsScreen

@Composable
fun NavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route
    ) {
        composable(route = Screen.Home.route) {
            HomeScreen(
                onAddTransactionClick = {
                    navController.navigate(Screen.AddEditTransaction.passId())
                },
                onViewAllTransactionsClick = {
                    navController.navigate(Screen.Transactions.route)
                },
                onInsightsClick = {
                    navController.navigate(Screen.Insights.route)
                }
            )
        }
        composable(route = Screen.Transactions.route) {
            TransactionsScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onTransactionClick = { id ->
                    navController.navigate(Screen.AddEditTransaction.passId(id))
                }
            )
        }
        composable(route = Screen.Insights.route) {
            InsightsScreen()
        }
        composable(
            route = Screen.AddEditTransaction.route,
            arguments = listOf(
                navArgument("id") {
                    type = NavType.LongType
                    defaultValue = -1L
                }
            )
        ) {
            AddEditScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onSaveSuccess = {
                    navController.popBackStack()
                }
            )
        }
    }
}
