package com.myexpenseslite.ui.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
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
import com.myexpenseslite.ui.screens.RecurringRulesScreen
import com.myexpenseslite.ui.screens.SettingsScreen
import com.myexpenseslite.ui.screens.TransactionsScreen

object Routes {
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
    startDestination: String = Routes.HOME,
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier,
    ) {
        composable(Routes.HOME) {
            HomeScreen(
                onAddExpense = { navController.navigate(Routes.ADD_EXPENSE) },
                onAccounts = { navController.navigate(Routes.ACCOUNTS) },
                onCategories = { navController.navigate(Routes.CATEGORIES) },
                onTransactions = { navController.navigate(Routes.TRANSACTIONS) },
                onRecurringRules = { navController.navigate(Routes.RECURRING_RULES) },
                onBudgets = { navController.navigate(Routes.BUDGET_OVERVIEW) },
                onSettings = { navController.navigate(Routes.SETTINGS) },
            )
        }
        composable(Routes.ADD_EXPENSE) {
            AddExpenseScreen(onSaved = { navController.popBackStack() })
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

@Composable
private fun HomeScreen(
    onAddExpense: () -> Unit,
    onAccounts: () -> Unit,
    onCategories: () -> Unit,
    onTransactions: () -> Unit,
    onRecurringRules: () -> Unit,
    onBudgets: () -> Unit,
    onSettings: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("MyExpenses-lite", style = MaterialTheme.typography.headlineSmall)
        Button(onClick = onAddExpense, modifier = Modifier.fillMaxWidth()) { Text("Add expense") }
        Button(onClick = onTransactions, modifier = Modifier.fillMaxWidth()) { Text("Transactions") }
        Button(onClick = onAccounts, modifier = Modifier.fillMaxWidth()) { Text("Accounts") }
        Button(onClick = onCategories, modifier = Modifier.fillMaxWidth()) { Text("Categories") }
        Button(onClick = onBudgets, modifier = Modifier.fillMaxWidth()) { Text("Budgets") }
        Button(onClick = onRecurringRules, modifier = Modifier.fillMaxWidth()) { Text("Recurring rules") }
        Button(onClick = onSettings, modifier = Modifier.fillMaxWidth()) { Text("Settings") }
    }
}
