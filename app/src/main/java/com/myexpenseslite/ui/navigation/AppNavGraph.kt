package com.myexpenseslite.ui.navigation

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material3.FabPosition
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import com.myexpenseslite.ui.screens.BudgetEditorScreen
import com.myexpenseslite.ui.screens.BudgetOverviewScreen
import com.myexpenseslite.ui.screens.CategoriesScreen
import com.myexpenseslite.ui.screens.OnboardingScreen
import com.myexpenseslite.ui.screens.RestoreBackupScreen
import com.myexpenseslite.ui.screens.SavingsScreen
import com.myexpenseslite.ui.screens.SettingsScreen
import com.myexpenseslite.ui.screens.TemplatesScreen
import com.myexpenseslite.ui.screens.ThemeSetupScreen
import com.myexpenseslite.ui.screens.TransactionFormScreen
import com.myexpenseslite.ui.screens.TransactionsScreen

object Routes {
    const val ONBOARDING = "onboarding"
    const val MAIN = "main"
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
    const val RESTORE_BACKUP = "restore_backup"
    const val THEME_SETUP = "theme_setup"
    const val THEME_SETUP_EDIT = "theme_setup_edit"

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
    BottomTab(SpendwiseBottomTabs.MORE, Icons.Filled.MoreHoriz),
)

@Composable
fun AppNavGraph(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    onboardingCompleted: Boolean = true,
    themeChosen: Boolean = true,
) {
    val startDestination = remember {
        when {
            !themeChosen -> Routes.THEME_SETUP
            onboardingCompleted -> Routes.MAIN
            else -> Routes.ONBOARDING
        }
    }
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
        enterTransition = {
            fadeIn(tween(240)) + slideInHorizontally(tween(240)) { width -> width / 14 }
        },
        exitTransition = { fadeOut(tween(160)) },
        popEnterTransition = {
            fadeIn(tween(240)) + slideInHorizontally(tween(240)) { width -> -width / 14 }
        },
        popExitTransition = { fadeOut(tween(160)) },
    ) {
        composable(Routes.THEME_SETUP) {
            ThemeSetupScreen(
                isInitial = true,
                onDone = {
                    val next = if (onboardingCompleted) Routes.MAIN else Routes.ONBOARDING
                    navController.navigate(next) {
                        popUpTo(Routes.THEME_SETUP) { inclusive = true }
                        launchSingleTop = true
                    }
                },
            )
        }
        composable(Routes.THEME_SETUP_EDIT) {
            ThemeSetupScreen(
                isInitial = false,
                onBack = { navController.popBackStack() },
                onDone = { navController.popBackStack() },
            )
        }
        composable(Routes.ONBOARDING) {
            OnboardingScreen(
                onRestoreBackup = { navController.navigate(Routes.RESTORE_BACKUP) },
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
                onAddBudget = { navController.navigate(Routes.BUDGET_EDITOR) },
                onEditBudget = { id -> navController.navigate("budget_editor/$id") },
                onSavings = { navController.navigate(Routes.SAVINGS) },
                onAppearance = { navController.navigate(Routes.THEME_SETUP_EDIT) },
                onRestoreBackup = { navController.navigate(Routes.RESTORE_BACKUP) },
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
                onBack = { navController.popBackStack() },
                onAddCategory = { navController.navigate(Routes.CATEGORIES) },
            )
        }
        composable(Routes.CATEGORIES) {
            CategoriesScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.RESTORE_BACKUP) {
            RestoreBackupScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.BUDGET_EDITOR) {
            BudgetEditorScreen(
                onSaved = { navController.popBackStack() },
                onBack = { navController.popBackStack() },
            )
        }
        composable(
            route = Routes.BUDGET_EDITOR_EDIT,
            arguments = listOf(navArgument("budgetId") { type = NavType.LongType }),
        ) { backStackEntry ->
            val budgetId = backStackEntry.arguments?.getLong("budgetId")
            BudgetEditorScreen(
                budgetId = budgetId,
                onSaved = { navController.popBackStack() },
                onBack = { navController.popBackStack() },
            )
        }
        composable(Routes.SAVINGS) {
            SavingsScreen(onBack = { navController.popBackStack() })
        }
    }
}

@Composable
private fun MainShell(
    saved: Boolean,
    onSavedConsumed: () -> Unit,
    onAddTransactionType: (TransactionType, Long?) -> Unit,
    onEditTransaction: (Long) -> Unit,
    onEditTemplateApply: (TemplateEditApplyRequest) -> Unit,
    onCategories: () -> Unit,
    onAddBudget: () -> Unit,
    onEditBudget: (Long) -> Unit,
    onSavings: () -> Unit,
    onAppearance: () -> Unit,
    onRestoreBackup: () -> Unit,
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
            SpendwiseBottomBar(
                tabs = bottomTabs,
                selectedRoute = selectedRoute,
                onSelect = { tab ->
                    tabNavController.navigate(tab.destination.route) {
                        popUpTo(tabNavController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
            )
        },
        floatingActionButton = {
            if (showFab) {
                ExpandableAddFab(
                    onAddExpense = { onAddTransactionType(TransactionType.EXPENSE, currentAccountId) },
                    onAddIncome = { onAddTransactionType(TransactionType.INCOME, currentAccountId) },
                    onAddTransfer = { onAddTransactionType(TransactionType.TRANSFER, currentAccountId) },
                )
            }
        },
        floatingActionButtonPosition = FabPosition.End,
    ) { innerPadding ->
        NavHost(
            navController = tabNavController,
            startDestination = Routes.TRANSACTIONS,
            modifier = Modifier.padding(innerPadding),
            enterTransition = {
                fadeIn(tween(180)) + scaleIn(tween(180), initialScale = 0.985f)
            },
            exitTransition = { fadeOut(tween(120)) },
            popEnterTransition = { fadeIn(tween(180)) },
            popExitTransition = { fadeOut(tween(120)) },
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
                    onSavings = onSavings,
                    onAppearance = onAppearance,
                    onRestoreBackup = onRestoreBackup,
                )
            }
        }
    }
}

@Composable
private fun SpendwiseBottomBar(
    tabs: List<BottomTab>,
    selectedRoute: String?,
    onSelect: (BottomTab) -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 3.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .height(68.dp),
        ) {
            tabs.forEach { tab ->
                val selected = selectedRoute == tab.destination.route
                val iconScale by animateFloatAsState(
                    targetValue = if (selected) 1.08f else 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow,
                    ),
                    label = "tab-icon-scale",
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable { onSelect(tab) }
                        .padding(vertical = 5.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                if (selected) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    Color.Transparent
                                },
                            )
                            .padding(horizontal = 12.dp, vertical = 3.dp),
                    ) {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = tab.destination.label,
                            tint = if (selected) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.size(20.dp).scale(iconScale),
                        )
                    }
                    Spacer(Modifier.height(1.dp))
                    Text(
                        text = tab.destination.label,
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 9.sp,
                        letterSpacing = 0.sp,
                        color = if (selected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }
        }
    }
}
