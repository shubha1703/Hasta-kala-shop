package com.shubha.hastakalashop.ui

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.shubha.hastakalashop.ui.screens.*

/**
 * Sealed class defining the routes in the app.
 */
sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Home : Screen("home")
    object AddSale : Screen("add_sale")
    object Analytics : Screen("analytics")
    object StockAlert : Screen("stock_alert")
    object IncomeLog : Screen("income_log")
}

@Composable
fun AppNavigation(navController: NavHostController, viewModel: SaleViewModel) {
    NavHost(navController = navController, startDestination = Screen.Splash.route) {
        composable(Screen.Splash.route) {
            SplashScreen(onSplashFinished = {
                navController.navigate(Screen.Home.route) {
                    popUpTo(Screen.Splash.route) { inclusive = true }
                }
            })
        }
        composable(Screen.Home.route) {
            HomeScreen(viewModel, navController)
        }
        composable(Screen.AddSale.route) {
            AddSaleScreen(viewModel, onBack = { navController.popBackStack() })
        }
        composable(Screen.Analytics.route) {
            AnalyticsScreen(viewModel, onBack = { navController.popBackStack() })
        }
        composable(Screen.StockAlert.route) {
            StockAlertScreen(viewModel, onBack = { navController.popBackStack() })
        }
        composable(Screen.IncomeLog.route) {
            IncomeLogScreen(viewModel, onBack = { navController.popBackStack() })
        }
    }
}
