package com.myexpenseslite.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.myexpenseslite.ui.screens.AccountsScreen
import com.myexpenseslite.ui.screens.AddExpenseScreen
import com.myexpenseslite.ui.screens.BudgetEditorScreen
import com.myexpenseslite.ui.screens.BudgetOverviewScreen
import com.myexpenseslite.ui.screens.CategoriesScreen
import com.myexpenseslite.ui.screens.DashboardScreen
import com.myexpenseslite.ui.screens.OnboardingScreen
import com.myexpenseslite.ui.screens.RecurringRulesScreen
import com.myexpenseslite.ui.screens.SettingsScreen
import com.myexpenseslite.ui.screens.TransactionsScreen

object Routes {
    const val ONBOARDING = "onboarding"
    const val HOME = "home"
    const val ADD_EXPENSE = "add_expense"
    const val ACCOUNTS = "accounts"
    const val CATEGORIES = "categories"
    const val TRANSACTIONS = "transactions"
    const val RECURRING_RULES = "recurring_rules"
    const val BUDGET_OVERVIEW = "budget_overview"
    const val BUDGET_EDITOR = "budget_editor"
    const val BUDGET_EDITOR_EDIT = "budget_editor/{budgetId}"
    const val SETTINGS = "settings"
}

@Composable
fun AppNavGraph(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    onboardingCompleted: Boolean = true,
) {
    val startDestination = if (onboardingCompleted) Routes.HOME else Routes.ONBOARDING
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier,
    ) {
        composable(Routes.ONBOARDING) {
            OnboardingScreen(
                onCompleted = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.ONBOARDING) { inclusive = true }
                        launchSingleTop = true
                    }
                },
            )
        }
        composable(Routes.HOME) { backStackEntry ->
            val saved by backStackEntry.savedStateHandle
                .getStateFlow("expense_saved", false)
                .collectAsStateWithLifecycle()
            DashboardScreen(
                onAddExpense = { navController.navigate(Routes.ADD_EXPENSE) },
                onAccounts = { navController.navigate(Routes.ACCOUNTS) },
                onCategories = { navController.navigate(Routes.CATEGORIES) },
                onTransactions = { navController.navigate(Routes.TRANSACTIONS) },
                onRecurringRules = { navController.navigate(Routes.RECURRING_RULES) },
                onBudgets = { navController.navigate(Routes.BUDGET_OVERVIEW) },
                onSettings = { navController.navigate(Routes.SETTINGS) },
                saved = saved,
                onSavedConsumed = { backStackEntry.savedStateHandle["expense_saved"] = false },
            )
        }
        composable(Routes.ADD_EXPENSE) {
            AddExpenseScreen(
                onSaved = {
                    navController.previousBackStackEntry?.savedStateHandle?.set("expense_saved", true)
                    navController.popBackStack()
                },
            )
        }
        composable(Routes.ACCOUNTS) { AccountsScreen() }
        composable(Routes.CATEGORIES) { CategoriesScreen() }
        composable(Routes.TRANSACTIONS) { TransactionsScreen() }
        composable(Routes.RECURRING_RULES) { RecurringRulesScreen() }
        composable(Routes.SETTINGS) { SettingsScreen() }
        composable(Routes.BUDGET_OVERVIEW) {
            BudgetOverviewScreen(
                onAddBudget = { navController.navigate(Routes.BUDGET_EDITOR) },
                onEditBudget = { id -> navController.navigate("budget_editor/$id") },
            )
        }
        composable(Routes.BUDGET_EDITOR) {
            BudgetEditorScreen(onSaved = { navController.popBackStack() })
        }
        composable(
            route = Routes.BUDGET_EDITOR_EDIT,
            arguments = listOf(navArgument("budgetId") { type = NavType.LongType }),
        ) { backStackEntry ->
            val budgetId = backStackEntry.arguments?.getLong("budgetId")
            BudgetEditorScreen(budgetId = budgetId, onSaved = { navController.popBackStack() })
        }
    }
}
