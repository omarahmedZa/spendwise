package com.myexpenseslite.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.FabPosition
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.myexpenseslite.domain.model.TransactionType
import com.myexpenseslite.ui.components.ExpandableAddFab
import com.myexpenseslite.ui.screens.AccountsScreen
import com.myexpenseslite.ui.screens.AddExpenseScreen
import com.myexpenseslite.ui.screens.BudgetEditorScreen
import com.myexpenseslite.ui.screens.BudgetOverviewScreen
import com.myexpenseslite.ui.screens.CategoriesScreen
import com.myexpenseslite.ui.screens.OnboardingScreen
import com.myexpenseslite.ui.screens.SettingsScreen
import com.myexpenseslite.ui.screens.TemplatesScreen
import com.myexpenseslite.ui.screens.TransactionFormScreen
import com.myexpenseslite.ui.screens.TransactionsScreen

object Routes {
    const val ONBOARDING = "onboarding"
    const val MAIN = "main"
    const val HOME = "home"
    const val ADD_EXPENSE = "add_expense?accountId={accountId}"
    const val ACCOUNTS = "accounts"
    const val CATEGORIES = "categories"
    const val TRANSACTIONS = "transactions"
    const val TRANSACTION_FORM = "transaction_form?type={type}&accountId={accountId}"
    const val TEMPLATES = "templates"
    const val BUDGET_OVERVIEW = "budget_overview"
    const val BUDGET_EDITOR = "budget_editor"
    const val BUDGET_EDITOR_EDIT = "budget_editor/{budgetId}"
    const val SETTINGS = "settings"

    fun addExpense(accountId: Long? = null): String {
        val accountPart = accountId?.toString() ?: ""
        return "add_expense?accountId=$accountPart"
    }

    fun transactionForm(type: String? = null, accountId: Long? = null): String {
        val typePart = type ?: ""
        val accountPart = accountId?.toString() ?: ""
        return "transaction_form?type=$typePart&accountId=$accountPart"
    }
}

private data class BottomTab(
    val destination: SpendwiseBottomTab,
    val icon: ImageVector,
)

private val bottomTabs = listOf(
    BottomTab(SpendwiseBottomTabs.ACCOUNTS, Icons.Filled.AccountBalance),
    BottomTab(SpendwiseBottomTabs.TRANSACTIONS, Icons.Filled.ReceiptLong),
    BottomTab(SpendwiseBottomTabs.TEMPLATES, Icons.Filled.Description),
    BottomTab(SpendwiseBottomTabs.SETTINGS, Icons.Filled.Settings),
)

@Composable
fun AppNavGraph(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    onboardingCompleted: Boolean = true,
) {
    val startDestination = if (onboardingCompleted) Routes.MAIN else Routes.ONBOARDING
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier,
    ) {
        composable(Routes.ONBOARDING) {
            OnboardingScreen(
                onCompleted = {
                    navController.navigate(Routes.MAIN) {
                        popUpTo(Routes.ONBOARDING) { inclusive = true }
                        launchSingleTop = true
                    }
                },
            )
        }
        composable(Routes.MAIN) { backStackEntry ->
            val saved by backStackEntry.savedStateHandle
                .getStateFlow("expense_saved", false)
                .collectAsStateWithLifecycle()
            MainShell(
                saved = saved,
                onSavedConsumed = { backStackEntry.savedStateHandle["expense_saved"] = false },
                onAddExpense = { accountId ->
                    navController.navigate(Routes.addExpense(accountId))
                },
                onAddTransactionType = { type, accountId ->
                    navController.navigate(Routes.transactionForm(type.name, accountId))
                },
                onCategories = { navController.navigate(Routes.CATEGORIES) },
                onBudgets = { navController.navigate(Routes.BUDGET_OVERVIEW) },
            )
        }
        composable(
            route = Routes.ADD_EXPENSE,
            arguments = listOf(
                navArgument("accountId") {
                    type = NavType.StringType
                    defaultValue = ""
                },
            ),
        ) { backStackEntry ->
            val accountIdArg = backStackEntry.arguments?.getString("accountId").orEmpty().toLongOrNull()
            AddExpenseScreen(
                initialAccountId = accountIdArg,
                onSaved = {
                    navController.previousBackStackEntry?.savedStateHandle?.set("expense_saved", true)
                    navController.popBackStack()
                },
            )
        }
        composable(
            route = Routes.TRANSACTION_FORM,
            arguments = listOf(
                navArgument("type") {
                    type = NavType.StringType
                    defaultValue = ""
                },
                navArgument("accountId") {
                    type = NavType.StringType
                    defaultValue = ""
                },
            ),
        ) { backStackEntry ->
            val typeArg = backStackEntry.arguments?.getString("type").orEmpty()
            val accountIdArg = backStackEntry.arguments?.getString("accountId").orEmpty().toLongOrNull()
            val initialType = runCatching { TransactionType.valueOf(typeArg) }.getOrNull()
            TransactionFormScreen(
                initialType = initialType,
                initialAccountId = accountIdArg,
            )
        }
        composable(Routes.CATEGORIES) { CategoriesScreen() }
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
private fun MainShell(
    saved: Boolean,
    onSavedConsumed: () -> Unit,
    onAddExpense: (Long?) -> Unit,
    onAddTransactionType: (TransactionType, Long?) -> Unit,
    onCategories: () -> Unit,
    onBudgets: () -> Unit,
) {
    val tabNavController = rememberNavController()
    val navBackStackEntry by tabNavController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val selectedRoute = bottomTabs.firstOrNull { tab ->
        currentDestination?.hierarchy?.any { it.route == tab.destination.route } == true
    }?.destination?.route
    val showFab = selectedRoute == null || selectedRoute == Routes.TRANSACTIONS
    var currentAccountId by remember { mutableStateOf<Long?>(null) }

    Scaffold(
        bottomBar = {
            NavigationBar {
                bottomTabs.forEach { tab ->
                    val selected = currentDestination?.hierarchy?.any { it.route == tab.destination.route } == true
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            tabNavController.navigate(tab.destination.route) {
                                popUpTo(tabNavController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(tab.icon, contentDescription = tab.destination.label) },
                        label = { Text(tab.destination.label) },
                    )
                }
            }
        },
        floatingActionButton = {
            if (showFab) {
                ExpandableAddFab(
                    onAddExpense = { onAddExpense(currentAccountId) },
                    onAddIncome = { onAddTransactionType(TransactionType.INCOME, currentAccountId) },
                    onAddTransfer = { onAddTransactionType(TransactionType.TRANSFER, currentAccountId) },
                    onAddTransaction = { onAddTransactionType(TransactionType.EXPENSE, currentAccountId) },
                )
            }
        },
        floatingActionButtonPosition = FabPosition.Start,
    ) { innerPadding ->
        NavHost(
            navController = tabNavController,
            startDestination = Routes.TRANSACTIONS,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable(Routes.ACCOUNTS) { AccountsScreen() }
            composable(Routes.TRANSACTIONS) {
                TransactionsScreen(
                    saved = saved,
                    onSavedConsumed = onSavedConsumed,
                    onActiveAccountChanged = { currentAccountId = it },
                )
            }
            composable(Routes.TEMPLATES) { TemplatesScreen() }
            composable(Routes.SETTINGS) {
                SettingsScreen(
                    onCategories = onCategories,
                    onBudgets = onBudgets,
                )
            }
        }
    }
}
