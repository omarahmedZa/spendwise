package com.myexpenseslite.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.myexpenseslite.ui.screens.AddExpenseScreen

object Routes {
    const val ADD_EXPENSE = "add_expense"
}

@Composable
fun AppNavGraph(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    startDestination: String = Routes.ADD_EXPENSE,
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier,
    ) {
        composable(Routes.ADD_EXPENSE) {
            AddExpenseScreen(
                onSaved = { navController.popBackStack() },
            )
        }
    }
}
