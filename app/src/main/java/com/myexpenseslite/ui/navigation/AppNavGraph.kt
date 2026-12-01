package com.myexpenseslite.ui.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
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
import com.myexpenseslite.presentation.template.TemplateEditApplyRequest
import com.myexpenseslite.ui.components.ExpandableAddFab
import com.myexpenseslite.ui.screens.AccountsScreen
import com.myexpenseslite.ui.screens.AddExpenseScreen
import com.myexpenseslite.ui.screens.BudgetEditorScreen
import com.myexpenseslite.ui.screens.BudgetOverviewScreen
import com.myexpenseslite.ui.screens.CategoriesScreen
import com.myexpenseslite.ui.screens.OnboardingScreen
import com.myexpenseslite.ui.screens.SavingsScreen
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
    const val TRANSACTION_FORM =
        "transaction_form?type={type}&accountId={accountId}&amount={amount}&categoryId={categoryId}&transferToAccountId={transferToAccountId}&note={note}&transactionId={transactionId}"
    const val TEMPLATES = "templates"
    const val BUDGET_OVERVIEW = "budget_overview"
    const val BUDGET_EDITOR = "budget_editor"
    const val BUDGET_EDITOR_EDIT = "budget_editor/{budgetId}"
    const val SAVINGS = "savings"
    const val SETTINGS = "settings"

    fun addExpense(accountId: Long? = null): String {
        val accountPart = accountId?.toString() ?: ""
        return "add_expense?accountId=$accountPart"
    }

    fun transactionForm(
        type: String? = null,
        accountId: Long? = null,
        amount: String? = null,
        categoryId: Long? = null,
        transferToAccountId: Long? = null,
        note: String? = null,
        transactionId: Long? = null,
    ): String {
        val typePart = type ?: ""
        val accountPart = accountId?.toString() ?: ""
        val amountPart = amount ?: ""
        val categoryPart = categoryId?.toString() ?: ""
        val transferPart = transferToAccountId?.toString() ?: ""
        val notePart = java.net.URLEncoder.encode(note ?: "", "UTF-8")
        val txIdPart = transactionId?.toString() ?: ""
        return "transaction_form?type=$typePart&accountId=$accountPart&amount=$amountPart&categoryId=$categoryPart&transferToAccountId=$transferPart&note=$notePart&transactionId=$txIdPart"
    }
}

private data class BottomTab(
    val destination: SpendwiseBottomTab,
    val icon: ImageVector,
)

private val bottomTabs = listOf(
    BottomTab(SpendwiseBottomTabs.ACCOUNTS, Icons.Filled.AccountBalance),
    BottomTab(SpendwiseBottomTabs.TRANSACTIONS, Icons.AutoMirrored.Filled.ReceiptLong),
    BottomTab(SpendwiseBottomTabs.TEMPLATES, Icons.Filled.Description),
    BottomTab(SpendwiseBottomTabs.BUDGETS, Icons.Filled.AccountBalanceWallet),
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
        // The activity is edge-to-edge. Pad every destination away from the status
        // bar and display cutouts here, so screens without their own Scaffold are
        // safe too. Bottom insets are left to the shell's NavigationBar.
        modifier = modifier.windowInsetsPadding(
            WindowInsets.safeDrawing.only(
                WindowInsetsSides.Top + WindowInsetsSides.Horizontal,
            ),
        ),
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
                onEditTransaction = { transactionId ->
                    navController.navigate(Routes.transactionForm(transactionId = transactionId))
                },
                onEditTemplateApply = { req ->
                    navController.navigate(
                        Routes.transactionForm(
                            type = req.type.name,
                            accountId = req.accountId,
                            amount = req.amountInput,
                            categoryId = req.categoryId,
                            transferToAccountId = req.transferToAccountId,
                            note = req.note,
                        ),
                    )
                },
                onCategories = { navController.navigate(Routes.CATEGORIES) },
                onBudgets = { navController.navigate(Routes.BUDGET_OVERVIEW) },
                onAddBudget = { navController.navigate(Routes.BUDGET_EDITOR) },
                onEditBudget = { id -> navController.navigate("budget_editor/$id") },
                onSavings = { navController.navigate(Routes.SAVINGS) },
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
                navArgument("type") { type = NavType.StringType; defaultValue = "" },
                navArgument("accountId") { type = NavType.StringType; defaultValue = "" },
                navArgument("amount") { type = NavType.StringType; defaultValue = "" },
                navArgument("categoryId") { type = NavType.StringType; defaultValue = "" },
                navArgument("transferToAccountId") { type = NavType.StringType; defaultValue = "" },
                navArgument("note") { type = NavType.StringType; defaultValue = "" },
                navArgument("transactionId") { type = NavType.StringType; defaultValue = "" },
            ),
        ) { backStackEntry ->
            val typeArg = backStackEntry.arguments?.getString("type").orEmpty()
            val accountIdArg = backStackEntry.arguments?.getString("accountId").orEmpty().toLongOrNull()
            val amountArg = backStackEntry.arguments?.getString("amount").orEmpty()
            val categoryIdArg = backStackEntry.arguments?.getString("categoryId").orEmpty().toLongOrNull()
            val transferToAccountIdArg = backStackEntry.arguments?.getString("transferToAccountId").orEmpty().toLongOrNull()
            val noteArg = java.net.URLDecoder.decode(backStackEntry.arguments?.getString("note").orEmpty(), "UTF-8")
            val transactionIdArg = backStackEntry.arguments?.getString("transactionId").orEmpty().toLongOrNull()
            val initialType = runCatching { TransactionType.valueOf(typeArg) }.getOrNull()
            TransactionFormScreen(
                initialType = initialType,
                initialAccountId = accountIdArg,
                initialAmountInput = amountArg,
                initialCategoryId = categoryIdArg,
                initialTransferToAccountId = transferToAccountIdArg,
                initialNote = noteArg,
                editTransactionId = transactionIdArg,
                onSaved = {
                    navController.previousBackStackEntry?.savedStateHandle?.set("expense_saved", true)
                    navController.popBackStack()
                },
                onAddCategory = { navController.navigate(Routes.CATEGORIES) },
            )
        }
        composable(Routes.CATEGORIES) {
            CategoriesScreen(onBack = { navController.popBackStack() })
        }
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
        composable(Routes.SAVINGS) { SavingsScreen() }
    }
}

@Composable
private fun MainShell(
    saved: Boolean,
    onSavedConsumed: () -> Unit,
    onAddExpense: (Long?) -> Unit,
    onAddTransactionType: (TransactionType, Long?) -> Unit,
    onEditTransaction: (Long) -> Unit,
    onEditTemplateApply: (TemplateEditApplyRequest) -> Unit,
    onCategories: () -> Unit,
    onBudgets: () -> Unit,
    onAddBudget: () -> Unit,
    onEditBudget: (Long) -> Unit,
    onSavings: () -> Unit,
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
        floatingActionButtonPosition = FabPosition.End,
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
                    onEditTransaction = onEditTransaction,
                )
            }
            composable(Routes.TEMPLATES) { TemplatesScreen(onEditApply = onEditTemplateApply) }
            composable(Routes.BUDGET_OVERVIEW) {
                BudgetOverviewScreen(
                    onAddBudget = onAddBudget,
                    onEditBudget = onEditBudget,
                )
            }
            composable(Routes.SETTINGS) {
                SettingsScreen(
                    onCategories = onCategories,
                    onBudgets = onBudgets,
                    onSavings = onSavings,
                )
            }
        }
    }
}
