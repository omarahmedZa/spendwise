# Spendwise UX, Currency, Templates, and README Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Rebrand MyExpenses-lite as Spendwise and deliver a Material Design 3 UX overhaul with full ISO currency support, category icons, expandable add-action FAB, redesigned Transactions summary/tabs, Templates replacing Recurring, and a complete README.

**Architecture:** Keep the existing Kotlin/Compose/Room/Hilt layered app, but evolve the domain/data model around a currency-aware money formatter/parser, category icons, and a Template model that replaces RecurringRule while preserving generation idempotency. Rebuild navigation into 4 bottom tabs (Accounts, Transactions, Templates, Settings) and concentrate dashboard behavior into the Transactions tab.

**Tech Stack:** Kotlin, Jetpack Compose, Material 3, Navigation Compose, Hilt, Room, Kotlin Coroutines/Flow, JUnit4, MockK/Turbine where already used, Robolectric/androidx test.

**Spec:** `docs/superpowers/specs/2026-12-01-spendwise-ux-currency-templates-readme-design.md`

## Global Constraints

- Clean-room: inspired by MyExpenses; do not copy GPL source/code from MyExpenses.
- Android-only, public-release quality, local-only Room DB, single selected app currency.
- Money stored/arithmetized as integer minor units (`Long`); no floating point money calculations.
- Full ISO 4217 currencies supported for selection/display with correct fraction digits/symbols/names; currency change blocked after any account/transaction/budget/template exists.
- Budget semantics unchanged: budgets apply per category across all accounts; transfers excluded; expenses count; refunds/negative expenses reduce spent; income excluded from expense budgets.
- Parent/subcategory budget roll-up unchanged; over-budget warns, never blocks save.
- Persist via Room migrations; preserve existing user data where present.
- Existing verification baseline: `./gradlew :app:testDebugUnitTest :app:lint :app:assembleDebug` (connected tests only when device/emulator available).

## Review Focus

- Currency formatting/parsing for 0/2/3-decimal currencies (JPY, USD, KWD) - amounts must display/input correctly and never use floating point.
- Room migrations from v2 to new versions - existing accounts/transactions/budgets/recurring rules must survive upgrade with ids/relationships intact.
- Template replacement of recurring - repeating template generation must remain idempotent (no duplicate generated transactions on rerun/resume).
- Transactions summary scope - all-time income/expense/transferred totals must respect selected account scope and not double-count internal transfers in Grand Total/All accounts.
- FAB/template SAVE over budget - transaction must be saved and a non-blocking warning shown; save must not be blocked.

---

## File Structure

### Create
- `app/src/main/java/com/myexpenseslite/domain/model/CurrencyInfo.kt` - ISO currency metadata (code, displayName, symbol, fractionDigits).
- `app/src/main/java/com/myexpenseslite/domain/model/CurrencyCatalog.kt` - static full ISO 4217 catalog + lookup helpers.
- `app/src/main/java/com/myexpenseslite/domain/model/MoneyFormatter.kt` - format/parse minor units using `CurrencyInfo`.
- `app/src/main/java/com/myexpenseslite/domain/model/Template.kt` - Template domain model replacing RecurringRule.
- `app/src/main/java/com/myexpenseslite/domain/model/TemplateDefaultAction.kt`, `TemplateRepeatPlan.kt` (or enums/fields in Template.kt) - template apply/repeat types.
- `app/src/main/java/com/myexpenseslite/domain/repository/TemplateRepository.kt` - template repo interface.
- `app/src/main/java/com/myexpenseslite/data/local/entity/TemplateEntity.kt` - Room entity.
- `app/src/main/java/com/myexpenseslite/data/local/dao/TemplateDao.kt` - Room DAO.
- `app/src/main/java/com/myexpenseslite/data/local/mapper/TemplateMapper.kt` - entity/domain mapper.
- `app/src/main/java/com/myexpenseslite/data/repository/TemplateRepositoryImpl.kt` - repo impl.
- `app/src/main/java/com/myexpenseslite/domain/usecase/GenerateDueTemplateTransactionsUseCase.kt` - replaces recurring generation.
- `app/src/main/java/com/myexpenseslite/presentation/template/*` - Templates VM/state.
- `app/src/main/java/com/myexpenseslite/ui/screens/TemplatesScreen.kt` - Templates tab UI.
- `app/src/main/java/com/myexpenseslite/ui/components/SpendwiseFab.kt` (or in Transactions screen) - expandable FAB.
- `app/src/main/java/com/myexpenseslite/ui/components/CategoryIcon.kt` / icon picker composables.
- `app/src/main/java/com/myexpenseslite/ui/components/AccountSummaryHeader.kt` / summary cards as needed.
- `app/src/test/java/com/myexpenseslite/domain/model/MoneyFormatterTest.kt`
- `app/src/test/java/com/myexpenseslite/domain/model/CurrencyCatalogTest.kt`
- `app/src/test/java/com/myexpenseslite/domain/usecase/GenerateDueTemplateTransactionsUseCaseTest.kt`
- `app/src/test/java/com/myexpenseslite/presentation/template/TemplatesViewModelTest.kt`
- `README.md` (replace existing)

### Modify
- `app/src/main/res/values/strings.xml` - Spendwise branding.
- `app/src/main/java/com/myexpenseslite/ui/theme/*` - MD3 Spendwise theme.
- `app/src/main/java/com/myexpenseslite/domain/model/Money.kt` - keep `MoneyMinor` minor-unit value type; remove/adjust hardcoded 2-decimal formatting assumptions.
- `app/src/main/java/com/myexpenseslite/domain/model/Category.kt`, `data/local/entity/CategoryEntity.kt`, `data/local/mapper/CategoryMapper.kt`, `data/local/dao/CategoryDao.kt` - add `icon`.
- `app/src/main/java/com/myexpenseslite/domain/model/Transaction.kt`, `TransactionEntity.kt`, `TransactionMapper.kt`, `TransactionDao.kt` - template linkage migration (replace/compat recurring fields).
- `app/src/main/java/com/myexpenseslite/data/local/db/AppDatabase.kt`, `Migrations.kt`, `Converters.kt` - schema bump and migrations.
- `app/src/main/java/com/myexpenseslite/data/preferences/UserPreferencesRepository.kt` - currency selection guard.
- `app/src/main/java/com/myexpenseslite/ui/navigation/AppNavGraph.kt`, `MainActivity.kt` - 4-tab nav shell.
- `app/src/main/java/com/myexpenseslite/ui/screens/TransactionsScreen.kt` (or new TransactionsHomeScreen) - top summary, account tabs, expandable FAB, list.
- `app/src/main/java/com/myexpenseslite/presentation/transaction/*` - summary/totals/filter/sort state.
- `app/src/main/java/com/myexpenseslite/ui/screens/OnboardingScreen.kt`, `presentation/onboarding/*` - full ISO currency picker, Spendwise branding.
- `app/src/main/java/com/myexpenseslite/ui/screens/SettingsScreen.kt` - budgets/categories/currency read-only after data.
- `app/src/main/java/com/myexpenseslite/ui/screens/AccountsScreen.kt`, `CategoriesScreen.kt` - MD3 refresh, icons, archive/reconcile/sort hooks as needed.
- Remove/replace recurring screens/VM/usecase/repo wiring: `RecurringRule*`, `RecurringRules*`, `GenerateDueRecurringTransactionsUseCase`, `RecurringGenerationViewModel`.

### Tests
- Update existing tests impacted by MoneyMinor formatting, currency selection, navigation, and recurring->template rename/migration.

## Task 1: Spendwise branding and MD3 theme foundation

**Files:**
- Modify: `app/src/main/res/values/strings.xml`
- Modify: `app/src/main/java/com/myexpenseslite/ui/theme/Color.kt`
- Modify: `app/src/main/java/com/myexpenseslite/ui/theme/Theme.kt`
- Modify: `app/src/main/java/com/myexpenseslite/ui/theme/Type.kt`
- Modify: `app/src/main/AndroidManifest.xml` (if label/theme references)
- Test: `app/src/test/java/com/myexpenseslite/SmokeTest.kt` (update if needed)

- [ ] **Step 1: Write/adjust failing test or build check for branding**

Add or update a small unit/UI smoke assertion where practical (e.g., dashboard/onboarding title text in existing tests if present) expecting `Spendwise`. If no UI text test exists, rely on compile + resource check.

- [ ] **Step 2: Run targeted test to verify it fails**

Run: `./gradlew :app:testDebugUnitTest --tests "com.myexpenseslite.SmokeTest"`
Expected: FAIL or assertion mismatch if title expectation added.

- [ ] **Step 3: Implement minimal branding/theme changes**

Set `app_name` to `Spendwise`. Update visible titles from MyExpenses-lite to Spendwise. Replace default Purple/Pink template palette with a Spendwise MD3 palette (light/dark), keep `dynamicColor` support. Keep typography readable and slightly more intentional than template defaults.

- [ ] **Step 4: Run test to verify it passes**

Run: `./gradlew :app:testDebugUnitTest --tests "com.myexpenseslite.SmokeTest"`
Expected: PASS.

- [ ] **Step 5: Commit**

```bash
git add app/src/main/res/values/strings.xml app/src/main/AndroidManifest.xml app/src/main/java/com/myexpenseslite/ui/theme/Color.kt app/src/main/java/com/myexpenseslite/ui/theme/Theme.kt app/src/main/java/com/myexpenseslite/ui/theme/Type.kt app/src/test/java/com/myexpenseslite/SmokeTest.kt
git commit -m "feat: rebrand app to Spendwise with MD3 theme"
```

## Task 2: Currency metadata and money formatting/parsing

**Files:**
- Create: `app/src/main/java/com/myexpenseslite/domain/model/CurrencyInfo.kt`
- Create: `app/src/main/java/com/myexpenseslite/domain/model/CurrencyCatalog.kt`
- Create: `app/src/main/java/com/myexpenseslite/domain/model/MoneyFormatter.kt`
- Modify: `app/src/main/java/com/myexpenseslite/domain/model/Money.kt`
- Test: `app/src/test/java/com/myexpenseslite/domain/model/MoneyFormatterTest.kt`
- Test: `app/src/test/java/com/myexpenseslite/domain/model/CurrencyCatalogTest.kt`
- Modify: `app/src/test/java/com/myexpenseslite/domain/model/MoneyTest.kt`

- [ ] **Step 1: Write failing tests**

```kotlin
@Test fun `formats USD with 2 decimals`() {
    assertEquals("10.50", MoneyFormatter.formatPlain(MoneyMinor(1050), CurrencyCatalog.get("USD")))
}
@Test fun `formats JPY with 0 decimals`() {
    assertEquals("1050", MoneyFormatter.formatPlain(MoneyMinor(1050), CurrencyCatalog.get("JPY")))
}
@Test fun `formats KWD with 3 decimals`() {
    assertEquals("10.500", MoneyFormatter.formatPlain(MoneyMinor(10500), CurrencyCatalog.get("KWD")))
}
@Test fun `parses amount using currency fraction digits`() {
    assertEquals(MoneyMinor(10500), MoneyFormatter.parseToMinor("10.500", CurrencyCatalog.get("KWD")))
}
@Test fun `catalog contains common ISO currencies`() {
    assertNotNull(CurrencyCatalog.get("USD"))
    assertNotNull(CurrencyCatalog.get("EUR"))
    assertNotNull(CurrencyCatalog.get("JPY"))
    assertTrue(CurrencyCatalog.all().size >= 150)
}
```

- [ ] **Step 2: Run tests to verify they fail**

Run: `./gradlew :app:testDebugUnitTest --tests "com.myexpenseslite.domain.model.MoneyFormatterTest" --tests "com.myexpenseslite.domain.model.CurrencyCatalogTest"`
Expected: FAIL with unresolved references.

- [ ] **Step 3: Implement minimal currency-aware money model**

Add `CurrencyInfo(code, displayName, symbol, fractionDigits)`. Implement `CurrencyCatalog.all()/get()/search()` with full ISO 4217 entries (static in code). Add `MoneyFormatter.formatPlain(minor, currency)`, `formatWithSymbol(...)` as needed, and `parseToMinor(input, currency): MoneyMinor?`. Keep `MoneyMinor` as integer minor units; remove or deprecate hardcoded `formatPlain()`/100 assumption by routing through formatter helpers where possible. Update callers in later tasks.

- [ ] **Step 4: Run tests to verify they pass**

Run: `./gradlew :app:testDebugUnitTest --tests "com.myexpenseslite.domain.model.MoneyFormatterTest" --tests "com.myexpenseslite.domain.model.CurrencyCatalogTest" --tests "com.myexpenseslite.domain.model.MoneyTest"`
Expected: PASS.

- [ ] **Step 5: Commit**

```bash
git add app/src/main/java/com/myexpenseslite/domain/model/CurrencyInfo.kt app/src/main/java/com/myexpenseslite/domain/model/CurrencyCatalog.kt app/src/main/java/com/myexpenseslite/domain/model/MoneyFormatter.kt app/src/main/java/com/myexpenseslite/domain/model/Money.kt app/src/test/java/com/myexpenseslite/domain/model/MoneyFormatterTest.kt app/src/test/java/com/myexpenseslite/domain/model/CurrencyCatalogTest.kt app/src/test/java/com/myexpenseslite/domain/model/MoneyTest.kt
git commit -m "feat: add ISO currency catalog and fraction-digit money formatting"
```

## Task 3: Currency preference guard and onboarding/settings currency UX

**Files:**
- Modify: `app/src/main/java/com/myexpenseslite/data/preferences/UserPreferencesRepository.kt`
- Modify: `app/src/main/java/com/myexpenseslite/presentation/onboarding/OnboardingViewModel.kt`
- Modify: `app/src/main/java/com/myexpenseslite/presentation/onboarding/OnboardingUiState.kt`
- Modify: `app/src/main/java/com/myexpenseslite/ui/screens/OnboardingScreen.kt`
- Modify: `app/src/main/java/com/myexpenseslite/presentation/settings/SettingsViewModel.kt`
- Modify: `app/src/main/java/com/myexpenseslite/ui/screens/SettingsScreen.kt`
- Test: `app/src/test/java/com/myexpenseslite/presentation/onboarding/OnboardingViewModelTest.kt`
- Test: add `app/src/test/java/com/myexpenseslite/presentation/settings/SettingsViewModelTest.kt` if missing

- [ ] **Step 1: Write failing tests**

Cover: onboarding exposes full catalog/searchable list (at least contains USD/EUR/JPY/KWD); currency cannot be changed in settings when data exists (`hasData`/repo query) and UI state reports read-only explanation.

- [ ] **Step 2: Run tests to verify they fail**

Run: `./gradlew :app:testDebugUnitTest --tests "com.myexpenseslite.presentation.onboarding.OnboardingViewModelTest" --tests "com.myexpenseslite.presentation.settings.SettingsViewModelTest"`
Expected: FAIL.

- [ ] **Step 3: Implement currency selection rules**

Use `CurrencyCatalog` in onboarding. Add searchable dropdown/list UI for ISO currencies. In settings, allow showing current currency; if any account/transaction/budget/template exists, disable change and show explanation. No conversion/reinterpretation.

- [ ] **Step 4: Run tests to verify they pass**

Run same command. Expected: PASS.

- [ ] **Step 5: Commit**

```bash
git add app/src/main/java/com/myexpenseslite/data/preferences/UserPreferencesRepository.kt app/src/main/java/com/myexpenseslite/presentation/onboarding app/src/main/java/com/myexpenseslite/ui/screens/OnboardingScreen.kt app/src/main/java/com/myexpenseslite/presentation/settings/SettingsViewModel.kt app/src/main/java/com/myexpenseslite/ui/screens/SettingsScreen.kt app/src/test/java/com/myexpenseslite/presentation/onboarding/OnboardingViewModelTest.kt app/src/test/java/com/myexpenseslite/presentation/settings/SettingsViewModelTest.kt
git commit -m "feat: add full ISO currency selection with post-data lock"
```

## Task 4: Category icons data model and picker

**Files:**
- Modify: `app/src/main/java/com/myexpenseslite/domain/model/Category.kt`
- Modify: `app/src/main/java/com/myexpenseslite/data/local/entity/CategoryEntity.kt`
- Modify: `app/src/main/java/com/myexpenseslite/data/local/mapper/CategoryMapper.kt`
- Modify: `app/src/main/java/com/myexpenseslite/data/local/dao/CategoryDao.kt` (if needed)
- Modify: `app/src/main/java/com/myexpenseslite/data/local/db/AppDatabase.kt`
- Modify: `app/src/main/java/com/myexpenseslite/data/local/db/Migrations.kt`
- Create: `app/src/main/java/com/myexpenseslite/ui/components/CategoryIconPicker.kt`
- Modify: `app/src/main/java/com/myexpenseslite/ui/screens/CategoriesScreen.kt`
- Modify: `app/src/main/java/com/myexpenseslite/presentation/category/CategoriesViewModel.kt`
- Test: Room migration test / mapper test / VM test updates

- [ ] **Step 1: Write failing tests**

Cover: Category has `icon` field mapped through entity/domain; migration adds `icon` column with null default; CategoriesViewModel can set icon.

- [ ] **Step 2: Run tests to verify they fail**

Run: `./gradlew :app:testDebugUnitTest --tests "com.myexpenseslite.data.local.BudgetQueryTest" --tests "com.myexpenseslite.presentation.category.CategoriesViewModelTest"` (or add/create test file)
Expected: FAIL.

- [ ] **Step 3: Implement icon support**

Add `icon: String?` to Category/CategoryEntity/mapper. Add Room migration. Build a simple emoji/icon picker composable with search and name-sorted/grouped options. Show icon beside category names in pickers/lists. Add sensible default icons in onboarding starter categories.

- [ ] **Step 4: Run tests to verify they pass**

Run targeted tests. Expected: PASS.

- [ ] **Step 5: Commit**

```bash
git add app/src/main/java/com/myexpenseslite/domain/model/Category.kt app/src/main/java/com/myexpenseslite/data/local/entity/CategoryEntity.kt app/src/main/java/com/myexpenseslite/data/local/mapper/CategoryMapper.kt app/src/main/java/com/myexpenseslite/data/local/db app/src/main/java/com/myexpenseslite/ui/components/CategoryIconPicker.kt app/src/main/java/com/myexpenseslite/ui/screens/CategoriesScreen.kt app/src/main/java/com/myexpenseslite/presentation/category app/src/test
git commit -m "feat: add category icons with picker and migration"
```

## Task 5: Templates domain/data model replacing Recurring

**Files:**
- Create: `app/src/main/java/com/myexpenseslite/domain/model/Template.kt`
- Create: `app/src/main/java/com/myexpenseslite/domain/repository/TemplateRepository.kt`
- Create: `app/src/main/java/com/myexpenseslite/data/local/entity/TemplateEntity.kt`
- Create: `app/src/main/java/com/myexpenseslite/data/local/dao/TemplateDao.kt`
- Create: `app/src/main/java/com/myexpenseslite/data/local/mapper/TemplateMapper.kt`
- Create: `app/src/main/java/com/myexpenseslite/data/repository/TemplateRepositoryImpl.kt`
- Modify: `app/src/main/java/com/myexpenseslite/data/local/entity/TransactionEntity.kt`
- Modify: `app/src/main/java/com/myexpenseslite/domain/model/Transaction.kt`
- Modify: `app/src/main/java/com/myexpenseslite/data/local/dao/TransactionDao.kt`
- Modify: `app/src/main/java/com/myexpenseslite/data/local/mapper/TransactionMapper.kt`
- Modify: `app/src/main/java/com/myexpenseslite/data/local/db/AppDatabase.kt`
- Modify: `app/src/main/java/com/myexpenseslite/data/local/db/Migrations.kt`
- Modify: DI modules
- Test: `app/src/test/java/com/myexpenseslite/domain/usecase/GenerateDueTemplateTransactionsUseCaseTest.kt`
- Test: migration/data tests

- [ ] **Step 1: Write failing tests**

Cover: Template model has required fields (title, type, amount, accountId, categoryId?, transferToAccountId?, note?, defaultAction SAVE/EDIT, repeatPlan none/periodic). Recurring rules migrate to templates. Generated template occurrences remain idempotent.

- [ ] **Step 2: Run tests to verify they fail**

Run: `./gradlew :app:testDebugUnitTest --tests "com.myexpenseslite.domain.usecase.GenerateDueTemplateTransactionsUseCaseTest"`
Expected: FAIL.

- [ ] **Step 3: Implement Template replacement**

Create Template domain/data stack. Add Room migration: create templates table, migrate recurring_rules rows into templates, migrate transaction recurring linkage to template linkage (or compatible columns), preserve idempotency unique key. Replace `GenerateDueRecurringTransactionsUseCase` with `GenerateDueTemplateTransactionsUseCase` and update generation hook in `MainActivity`. Remove recurring UI/VM/repo after wiring Templates.

- [ ] **Step 4: Run tests to verify they pass**

Run targeted tests and affected recurring/template tests. Expected: PASS.

- [ ] **Step 5: Commit**

```bash
git add app/src/main/java/com/myexpenseslite/domain/model/Template.kt app/src/main/java/com/myexpenseslite/domain/repository/TemplateRepository.kt app/src/main/java/com/myexpenseslite/data/local/entity/TemplateEntity.kt app/src/main/java/com/myexpenseslite/data/local/dao/TemplateDao.kt app/src/main/java/com/myexpenseslite/data/local/mapper/TemplateMapper.kt app/src/main/java/com/myexpenseslite/data/repository/TemplateRepositoryImpl.kt app/src/main/java/com/myexpenseslite/domain/usecase/GenerateDueTemplateTransactionsUseCase.kt app/src/main/java/com/myexpenseslite/data/local/db app/src/main/java/com/myexpenseslite/data/local/entity/TransactionEntity.kt app/src/main/java/com/myexpenseslite/domain/model/Transaction.kt app/src/main/java/com/myexpenseslite/MainActivity.kt app/src/test
git commit -m "feat: replace recurring rules with templates"
```

## Task 6: 4-tab navigation shell and expandable FAB

**Files:**
- Modify: `app/src/main/java/com/myexpenseslite/ui/navigation/AppNavGraph.kt`
- Modify: `app/src/main/java/com/myexpenseslite/MainActivity.kt`
- Create: `app/src/main/java/com/myexpenseslite/ui/navigation/SpendwiseDestination.kt` (if helpful)
- Create: `app/src/main/java/com/myexpenseslite/ui/components/ExpandableAddFab.kt`
- Modify: `app/src/main/java/com/myexpenseslite/ui/screens/TransactionsScreen.kt` or create `TransactionsHomeScreen.kt`
- Test: navigation/UI smoke tests as feasible

- [ ] **Step 1: Write failing tests**

Cover: bottom nav exposes Accounts, Transactions, Templates, Settings; FAB expands to 4 actions.

- [ ] **Step 2: Run tests to verify they fail**

Run: targeted UI/unit tests. Expected: FAIL.

- [ ] **Step 3: Implement navigation shell**

Build MD3 `Scaffold` with bottom `NavigationBar` for 4 tabs. Transactions tab hosts top summary/list and bottom-left expandable FAB. FAB actions: Add expense, Add income, Add transfer, Add transaction. Route actions to appropriate forms, passing current account context.

- [ ] **Step 4: Run tests to verify they pass**

Run: targeted tests. Expected: PASS.

- [ ] **Step 5: Commit**

```bash
git add app/src/main/java/com/myexpenseslite/ui/navigation app/src/main/java/com/myexpenseslite/MainActivity.kt app/src/main/java/com/myexpenseslite/ui/components/ExpandableAddFab.kt app/src/main/java/com/myexpenseslite/ui/screens/TransactionsScreen.kt app/src/test
git commit -m "feat: add Spendwise 4-tab navigation and expandable FAB"
```

## Task 7: Transactions header, summary, account tabs, and quick actions

**Files:**
- Modify: `app/src/main/java/com/myexpenseslite/presentation/transaction/TransactionsViewModel.kt`
- Modify: `app/src/main/java/com/myexpenseslite/presentation/transaction/TransactionsUiState.kt`
- Modify: `app/src/main/java/com/myexpenseslite/ui/screens/TransactionsScreen.kt`
- Create: `app/src/main/java/com/myexpenseslite/ui/components/AccountSummaryDropdown.kt`
- Create: `app/src/main/java/com/myexpenseslite/ui/components/TransactionSummaryCards.kt`
- Modify: `app/src/main/java/com/myexpenseslite/domain/repository/TransactionRepository.kt` / impl as needed for summary queries
- Test: `app/src/test/java/com/myexpenseslite/presentation/transaction/TransactionsViewModelTest.kt`

- [ ] **Step 1: Write failing tests**

Cover: month net = this month income - this month expense; all-time totals income/expense/transferred (transfers out) by scope; account tabs include Grand Total; FAB uses active account.

- [ ] **Step 2: Run tests to verify they fail**

Run: `./gradlew :app:testDebugUnitTest --tests "com.myexpenseslite.presentation.transaction.TransactionsViewModelTest"`
Expected: FAIL.

- [ ] **Step 3: Implement summary and tabs**

Add header with current account + summary dropdown (opening balance, income, expenses, current balance) and right-side icons (pie chart, filter/search, overflow). Add month net and month start/expenses/left today cards. Add all-time totals by selected scope. Add account tabs + Grand Total tab when >1 account. Add overflow actions: account history graph, reconcile/adjust balance, sort options, archive - at minimum implement reconcile/sort/archive/filter hooks; graph/pie chart can be simple initial screens/charts if feasible, otherwise clearly scoped placeholders with follow-up tasks.

- [ ] **Step 4: Run tests to verify they pass**

Run targeted tests. Expected: PASS.

- [ ] **Step 5: Commit**

```bash
git add app/src/main/java/com/myexpenseslite/presentation/transaction app/src/main/java/com/myexpenseslite/ui/screens/TransactionsScreen.kt app/src/main/java/com/myexpenseslite/ui/components app/src/main/java/com/myexpenseslite/domain/repository app/src/main/java/com/myexpenseslite/data/repository app/src/test/java/com/myexpenseslite/presentation/transaction/TransactionsViewModelTest.kt
git commit -m "feat: redesign transactions summary with account tabs and quick actions"
```

## Task 8: Templates UI and apply/repeat behavior

**Files:**
- Create: `app/src/main/java/com/myexpenseslite/presentation/template/TemplatesViewModel.kt`
- Create: `app/src/main/java/com/myexpenseslite/presentation/template/TemplatesUiState.kt`
- Create: `app/src/main/java/com/myexpenseslite/ui/screens/TemplatesScreen.kt`
- Modify: `app/src/main/java/com/myexpenseslite/ui/navigation/AppNavGraph.kt`
- Modify: template/repository/usecase files as needed
- Test: `app/src/test/java/com/myexpenseslite/presentation/template/TemplatesViewModelTest.kt`

- [ ] **Step 1: Write failing tests**

Cover: create/edit template fields (title, amount, category, note, defaultAction, repeat plan). SAVE applies immediately; over-budget SAVE still saves and emits warning. EDIT opens prefilled form.

- [ ] **Step 2: Run tests to verify they fail**

Run: `./gradlew :app:testDebugUnitTest --tests "com.myexpenseslite.presentation.template.TemplatesViewModelTest"`
Expected: FAIL.

- [ ] **Step 3: Implement Templates screen**

List/create/edit/delete templates. Apply template with default action. Repeating templates show frequency/active status. Reuse existing transaction form where possible.

- [ ] **Step 4: Run tests to verify they pass**

Run targeted tests. Expected: PASS.

- [ ] **Step 5: Commit**

```bash
git add app/src/main/java/com/myexpenseslite/presentation/template app/src/main/java/com/myexpenseslite/ui/screens/TemplatesScreen.kt app/src/main/java/com/myexpenseslite/ui/navigation/AppNavGraph.kt app/src/test/java/com/myexpenseslite/presentation/template/TemplatesViewModelTest.kt
git commit -m "feat: add templates tab with apply and repeat plans"
```

## Task 9: Apply currency-aware formatting across UI

**Files:**
- Modify: all screens/components that call `formatPlain()` or hardcode 2-decimal parsing: `DashboardScreen.kt`/Transactions summary, `AddExpenseScreen.kt`, `TransactionsScreen.kt`, `AccountsScreen.kt`, `BudgetOverviewScreen.kt`, `BudgetEditorScreen.kt`, `BudgetStatusSummaryCard.kt`, etc.
- Modify: ViewModels parsing amounts (`AddExpenseViewModel`, `TransactionsViewModel`, `AccountsViewModel`, `BudgetEditorViewModel`, `TemplatesViewModel`).
- Modify: `Money.kt` or add `MoneyFormatter` usage helpers.
- Test: update affected ViewModel tests.

- [ ] **Step 1: Write failing tests**

Add/adjust tests for JPY (0 decimals) and KWD (3 decimals) formatting/parsing in at least one ViewModel and one formatter-facing calculation path.

- [ ] **Step 2: Run tests to verify they fail**

Run targeted tests. Expected: FAIL.

- [ ] **Step 3: Implement currency-aware formatting**

Pass selected currency `CurrencyInfo`/fractionDigits through UI state or a formatting helper. Replace hardcoded `/100` parse/format in VMs and screens with `MoneyFormatter`. Keep internal minor-unit arithmetic unchanged.

- [ ] **Step 4: Run tests to verify they pass**

Run targeted tests. Expected: PASS.

- [ ] **Step 5: Commit**

```bash
git add app/src/main/java/com/myexpenseslite app/src/test/java/com/myexpenseslite
git commit -m "feat: apply currency-aware money formatting across Spendwise UI"
```

## Task 10: README and final verification

**Files:**
- Modify: `README.md`
- Modify: docs/spec/plan if needed for accuracy
- Test: full verification commands

- [ ] **Step 1: Write README draft**

Include: Spendwise overview, features, local-only/privacy note, tech stack, setup, build/test commands, APK/release workflow, schema/migration note, license/clean-room note.

- [ ] **Step 2: Verify README accuracy against code**

Check commands, feature names, tab names, currency/template behavior. Fix mismatches.

- [ ] **Step 3: Run full verification**

Run: `./gradlew :app:testDebugUnitTest :app:lint :app:assembleDebug`
Expected: BUILD SUCCESSFUL.

- [ ] **Step 4: Run connected tests if device available (optional)**

Run: `./gradlew :app:connectedDebugAndroidTest`
Expected: PASS, or report environment gap if no device/emulator.

- [ ] **Step 5: Commit**

```bash
git add README.md docs/superpowers/specs/2026-12-01-spendwise-ux-currency-templates-readme-design.md docs/superpowers/plans/2026-12-01-spendwise-ux-currency-templates-readme-plan.md
git commit -m "docs: add Spendwise README and finalize redesign plan"
```

## Execution Handoff

**"Plan complete and saved to `docs/superpowers/plans/2026-12-01-spendwise-ux-currency-templates-readme-plan.md`. Please review the plan. Which execution approach would you prefer?**

- **Subagent-driven** - A fresh subagent implements each task and a fresh reviewer checks it before the next one starts, then a whole-branch review at the end. Most thorough; costs a fresh context per task and per review.
- **Native** - I implement every task myself in this session, the way this harness runs work, then one fresh reviewer on the most capable model checks the whole branch. Cheapest and fastest; no independent review until the end. Runs well with a mid-tier session model, since the plan carries the design.

**For this plan I recommend Subagent-driven, because the work spans currency migration, Room schema changes, navigation redesign, and recurring-to-template replacement where interface mistakes would cascade across many screens. Does the plan capture what you want, and which approach should we use?"**
