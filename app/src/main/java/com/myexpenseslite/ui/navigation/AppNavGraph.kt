package com.myexpenseslite.ui.navigation

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.RectangleShape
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.myexpenseslite.ui.liquidglass.LiquidGlassRenderer
import com.myexpenseslite.ui.liquidglass.liquidGlassBarBackground
import com.myexpenseslite.ui.liquidglass.liquidGlassSource
import com.myexpenseslite.ui.liquidglass.rememberLiquidGlassBackdrop
import com.myexpenseslite.ui.theme.LocalSpendwiseThemeSettings
import com.myexpenseslite.ui.theme.ThemeStyle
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
import com.myexpenseslite.ui.components.GlassPageSurface
import com.myexpenseslite.ui.components.glassBorderColor
import com.myexpenseslite.ui.components.glassPanelBorderColor
import com.myexpenseslite.ui.components.glassPanelColor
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
    val reduceMotion = LocalSpendwiseThemeSettings.current.reduceEffects
    val pageDuration = if (reduceMotion) 0 else 240
    val fadeDuration = if (reduceMotion) 0 else 160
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
            fadeIn(tween(pageDuration)) + slideInHorizontally(tween(pageDuration)) { width -> width / 14 }
        },
        exitTransition = { fadeOut(tween(fadeDuration)) },
        popEnterTransition = {
            fadeIn(tween(pageDuration)) + slideInHorizontally(tween(pageDuration)) { width -> -width / 14 }
        },
        popExitTransition = { fadeOut(tween(fadeDuration)) },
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
            GlassPageSurface {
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
        }
        composable(Routes.CATEGORIES) {
            GlassPageSurface {
                CategoriesScreen(onBack = { navController.popBackStack() })
            }
        }
        composable(Routes.RESTORE_BACKUP) {
            GlassPageSurface {
                RestoreBackupScreen(onBack = { navController.popBackStack() })
            }
        }
        composable(Routes.BUDGET_EDITOR) {
            GlassPageSurface {
                BudgetEditorScreen(
                    onSaved = { navController.popBackStack() },
                    onBack = { navController.popBackStack() },
                )
            }
        }
        composable(
            route = Routes.BUDGET_EDITOR_EDIT,
            arguments = listOf(navArgument("budgetId") { type = NavType.LongType }),
        ) { backStackEntry ->
            val budgetId = backStackEntry.arguments?.getLong("budgetId")
            GlassPageSurface {
                BudgetEditorScreen(
                    budgetId = budgetId,
                    onSaved = { navController.popBackStack() },
                    onBack = { navController.popBackStack() },
                )
            }
        }
        composable(Routes.SAVINGS) {
            GlassPageSurface {
                SavingsScreen(onBack = { navController.popBackStack() })
            }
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
    val themeSettings = LocalSpendwiseThemeSettings.current
    val glass = themeSettings.style == ThemeStyle.LIQUID_GLASS
    val reduceMotion = themeSettings.reduceEffects
    val tabEnterDuration = if (reduceMotion) 0 else 180
    val tabExitDuration = if (reduceMotion) 0 else 120
    val glassBackdrop = rememberLiquidGlassBackdrop()
    var currentAccountId by remember { mutableStateOf<Long?>(null) }

    Scaffold(
        bottomBar = {
            SpendwiseBottomBar(
                tabs = bottomTabs,
                selectedRoute = selectedRoute,
                backdrop = glassBackdrop,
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
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    top = innerPadding.calculateTopPadding(),
                    bottom = if (glass) 0.dp else innerPadding.calculateBottomPadding(),
                ),
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(
                        start = if (glass) 8.dp else 0.dp,
                        end = if (glass) 8.dp else 0.dp,
                        top = if (glass) 8.dp else 0.dp,
                    )
                    .then(
                        if (glass) {
                            Modifier.liquidGlassSource(glassBackdrop)
                        } else {
                            Modifier
                        },
                    ),
                shape = if (glass) {
                    RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
                } else {
                    RectangleShape
                },
                color = if (glass) glassPanelColor() else MaterialTheme.colorScheme.surface,
                border = if (glass) BorderStroke(1.dp, glassPanelBorderColor()) else null,
            ) {
                NavHost(
                    navController = tabNavController,
                    startDestination = Routes.TRANSACTIONS,
                    modifier = Modifier.fillMaxSize(),
                    enterTransition = {
                fadeIn(tween(tabEnterDuration)) +
                    scaleIn(tween(tabEnterDuration), initialScale = 0.985f)
            },
            exitTransition = { fadeOut(tween(tabExitDuration)) },
            popEnterTransition = { fadeIn(tween(tabEnterDuration)) },
            popExitTransition = { fadeOut(tween(tabExitDuration)) },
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
    }
}

@Composable
private fun SpendwiseBottomBar(
    tabs: List<BottomTab>,
    selectedRoute: String?,
    backdrop: com.myexpenseslite.ui.liquidglass.LiquidGlassBackdropState,
    onSelect: (BottomTab) -> Unit,
) {
    val theme = LocalSpendwiseThemeSettings.current
    val glassRenderer = remember { LiquidGlassRenderer() }
    val radiusPx = with(LocalDensity.current) { 32.dp.toPx() }
    val glass = theme.style == ThemeStyle.LIQUID_GLASS
    val dark = when (theme.mode) {
        com.myexpenseslite.ui.theme.ThemeMode.SYSTEM -> isSystemInDarkTheme()
        com.myexpenseslite.ui.theme.ThemeMode.LIGHT -> false
        com.myexpenseslite.ui.theme.ThemeMode.DARK -> true
    }
    val reduce = theme.reduceEffects
    val high = theme.highContrast

    if (glass) {
        val shape = RoundedCornerShape(32.dp)
        val borderColor = when {
            high -> if (dark) Color.White else Color(0xFF3F4945)
            dark -> Color.White.copy(alpha = 0.18f)
            else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.30f)
        }
        val borderWidth = if (high) 2.dp else 1.dp
        val shadowElevation = when {
            reduce -> 2.dp
            dark -> 12.dp
            else -> 9.dp
        }
        val shadowTint = if (dark) {
            Color.Black.copy(alpha = 0.55f)
        } else {
            Color(0xFF0B1F1A).copy(alpha = 0.10f)
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 8.dp),
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .shadow(
                        elevation = shadowElevation,
                        shape = shape,
                        ambientColor = shadowTint,
                        spotColor = shadowTint,
                    )
                    .clip(shape)
                    .liquidGlassBarBackground(
                        backdrop = backdrop,
                        renderer = glassRenderer,
                        palette = theme.palette,
                        dark = dark,
                        reduceEffects = reduce,
                        highContrast = high,
                        clear = theme.glassClear,
                        radiusPx = radiusPx,
                    )
                    .border(borderWidth, borderColor, shape),
            ) {
                if (!reduce) {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                                        Color.Transparent,
                                    ),
                                ),
                            ),
                    )
                }

                // One glass lens that travels between tabs, with iOS-style stretch on the way.
                val selectedIndex = tabs
                    .indexOfFirst { selectedRoute == it.destination.route }
                    .coerceAtLeast(0)
                val itemWidth = maxWidth / tabs.size
                val targetCenter = itemWidth * selectedIndex + itemWidth / 2
                val lensCenter = remember { Animatable(targetCenter, Dp.VectorConverter) }
                LaunchedEffect(targetCenter, reduce) {
                    if (reduce) {
                        lensCenter.snapTo(targetCenter)
                    } else {
                        lensCenter.animateTo(
                            targetValue = targetCenter,
                            animationSpec = spring(
                                dampingRatio = 0.72f,
                                stiffness = 460f,
                                visibilityThreshold = 0.25.dp,
                            ),
                        )
                    }
                }
                val travel = (targetCenter - lensCenter.value).value
                val stretch = (travel / itemWidth.value.coerceAtLeast(1f))
                    .coerceIn(0f, 0.6f)
                val lensSize = 40.dp
                val lensTop = 2.dp

                val lensDensity = LocalDensity.current
                Box(
                    modifier = Modifier
                        .offset {
                            with(lensDensity) {
                                IntOffset(
                                    x = (lensCenter.value - lensSize / 2).roundToPx(),
                                    y = lensTop.roundToPx(),
                                )
                            }
                        }
                        .size(lensSize)
                        .graphicsLayer {
                            scaleX = 1f + stretch * 0.34f
                            scaleY = 1f - stretch * 0.22f
                            transformOrigin = TransformOrigin.Center
                        }
                        .shadow(
                            elevation = if (dark) 2.dp else 3.dp,
                            shape = CircleShape,
                            ambientColor = shadowTint,
                            spotColor = shadowTint,
                        )
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = if (dark) 0.20f else 0.70f),
                                    MaterialTheme.colorScheme.primary.copy(alpha = if (dark) 0.10f else 0.18f),
                                    Color.White.copy(alpha = if (dark) 0.04f else 0.26f),
                                ),
                                start = Offset.Zero,
                                end = Offset.Infinite,
                            ),
                            shape = CircleShape,
                        )
                        .border(
                            width = if (high) 2.dp else 1.dp,
                            color = if (high) {
                                if (dark) Color.White else Color(0xFF3F4945)
                            } else {
                                Color.White.copy(alpha = if (dark) 0.32f else 0.80f)
                            },
                            shape = CircleShape,
                        ),
                ) {
                    Box(
                        modifier = Modifier
                            .offset(x = 7.dp, y = 6.dp)
                            .size(14.dp)
                            .background(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        Color.White.copy(alpha = if (dark) 0.30f else 0.55f),
                                        Color.Transparent,
                                    ),
                                ),
                                shape = CircleShape,
                            ),
                    )
                }

                Row(modifier = Modifier.fillMaxSize()) {
                    tabs.forEach { tab ->
                        BottomTabItem(
                            tab = tab,
                            selected = selectedRoute == tab.destination.route,
                            glass = true,
                            reduce = reduce,
                            onClick = { onSelect(tab) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color.Transparent,
                                    Color.White.copy(alpha = if (dark) 0.55f else 0.85f),
                                    Color.Transparent,
                                ),
                            ),
                        ),
                )
            }
        }
    } else {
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
                    BottomTabItem(
                        tab = tab,
                        selected = selectedRoute == tab.destination.route,
                        glass = false,
                        reduce = reduce,
                        onClick = { onSelect(tab) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun BottomTabItem(
    tab: BottomTab,
    selected: Boolean,
    glass: Boolean,
    reduce: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val pillTarget = if (selected && !glass) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        Color.Transparent
    }
    val pillColor by animateColorAsState(
        targetValue = pillTarget,
        animationSpec = if (reduce) snap() else tween(220),
        label = "tab-pill",
    )
    val selectedContent = if (glass) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.onPrimaryContainer
    }
    val contentColor by animateColorAsState(
        targetValue = if (selected) selectedContent else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = if (reduce) snap() else tween(220),
        label = "tab-content",
    )
    val labelColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = if (reduce) snap() else tween(220),
        label = "tab-label",
    )
    val labelFontSize = if (LocalConfiguration.current.screenWidthDp >= 400) 12.sp else 11.sp
    val pillShape = RoundedCornerShape(if (glass) 20.dp else 16.dp)
    Column(
        modifier = modifier
            .fillMaxHeight()
            .selectable(
                selected = selected,
                onClick = onClick,
                role = Role.Tab,
            )
            .semantics(mergeDescendants = true) { }
            .padding(vertical = 5.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .clip(pillShape)
                .background(pillColor)
                .padding(horizontal = 10.dp, vertical = 3.dp),
        ) {
            Icon(
                imageVector = tab.icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(20.dp),
            )
        }
        Spacer(Modifier.height(1.dp))
        Text(
            text = tab.destination.label,
            style = MaterialTheme.typography.labelSmall,
            fontSize = labelFontSize,
            letterSpacing = 0.sp,
            color = labelColor,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
