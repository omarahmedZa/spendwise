# Spendwise UX, Currency, Templates, and README Design

## Intent and why

Spendwise (currently `MyExpenses-lite` in code/name) is a local-only Android personal expense tracker with category budgets and live budget feedback. The user wants the app to feel polished and clear instead of template-like: a strong Material Design 3 experience, better navigation, clearer financial summary, richer category identity, global currency support, and a useful GitHub README.

This design covers the requested product changes: rename/rebrand to Spendwise, UI/UX overhaul, category/subcategory icons, expandable add-action FAB, top account summary, bottom-tab navigation, Templates replacing Recurring, full ISO 4217 currency support with correct fraction digits, and README content.

## Goals

- Make the app feel coherent, modern, and easy to scan on Android using Material Design 3.
- Rename the app/product to **Spendwise** (app name, package-facing branding strings, docs/readme; keep code/package namespace changes minimal unless needed).
- Support all ISO 4217 currencies with correct symbol/name and fraction digits (0/2/3, etc.).
- Add category/subcategory icons (emoji/icon) selected via picker sorted/grouped by name; show icons wherever categories appear.
- Replace bottom-left “Add expense” prominence with a small bottom-left FAB that expands to actions: Add expense, Add income, Add transfer, Add transaction.
- Provide a rich Transactions header/summary: account summary dropdown, month net, month-start/expenses/left today, and all-time totals (income/expense/transferred) by scope.
- Add account tabs (when multiple accounts) with per-account transactions and a Grand Total tab; FAB adds to the active account context.
- Add quick actions: pie chart, filter/search, overflow menu (account history graph, reconcile/balance account, sort options, archive).
- Replace navigation with bottom tabs: **Accounts, Transactions, Templates, Settings**.
- Replace Recurring rules with Templates that can be used directly and optionally repeated by period.
- Write a complete README for the GitHub repo.

## Non-goals

- Cloud sync, bank import, OCR/receipt scan, multi-currency accounts, widgets, split transactions, tags.
- Full iOS Liquid Glass implementation (user selected Material Design 3).
- Pixel-perfect replication of the unseen screenshot; the screenshot was not viewable in-session. Layout follows the user-selected “Account card + totals” option.
- Complex theming engine beyond Material 3 light/dark/dynamic color polish.

## Anti-goals

- A flashy redesign that reduces readability, accessibility, or budget-feedback clarity.
- Supporting “all currencies” by only expanding a code list while keeping incorrect 2-decimal math/formatting.
- Losing existing local data without migration.

## Constraints

- Android-only, Kotlin + Jetpack Compose + Material 3 + Room + Hilt, local Room DB.
- Existing data model stores money as `MoneyMinor`/Long minor units and currently formats as cents (`/100`, 2 decimals). Full ISO decimals require a careful model/formatting/migration update.
- Room schema is currently version 2 after recurring idempotency work; further schema changes require migrations and exported schema updates.
- The app must remain local-only and single-currency in v1 UX (one selected currency for the app; ISO list available for selection).
- Budget semantics already implemented must remain correct: category budgets across accounts, transfers excluded, expenses count, refunds/negative expenses reduce spent, income excluded from expense budgets, parent roll-up, period presets/custom range, rollover modes, over-budget warning not blocking save.
- No GPL code copying.

## Approaches

### A. Cohesive redesign + proper model migration (Selected)

- Build a Spendwise MD3 design system and refactor screens/navigation.
- Introduce currency metadata with fraction digits and update money formatting/input/storage behavior.
- Replace Recurring with Templates and add icon support to categories.
- Migrate Room schema/data as needed.

**Tradeoff:** Larger change, but correct and maintainable.

### B. Visual refresh only, keep 2-decimal money model (Rejected)

- New UI/nav/icons/templates but keep `/100` formatting.

**Tradeoff:** Faster but incorrect for JPY/KWD/BHD/etc.; creates technical debt. Rejected because user selected full ISO currencies with correct decimals.

## User decisions (confirmed)

- Design direction: **Material Design 3**.
- Currency scope: **Full ISO 4217 currencies with correct fraction digits/symbols/names**.
- Top summary: **Account card + totals**.
- Add button: **Bottom-left FAB with expand menu** (Add expense, Add income, Add transfer, Add transaction).
- Navigation: **4 bottom tabs** — Accounts, Transactions, Templates, Settings; replace old nav. Dashboard content moves into the top of Transactions/Home-like content as appropriate.
- Templates: **Replace Recurring**; template includes repeat plan by period.
- Category icons: **Emoji/icon picker sorted/grouped by name**.
- App name: **Spendwise**.
- README: add real details.

## Proposed design

### 1. Branding / naming

- User-facing name becomes **Spendwise** in app theme/title, onboarding, launcher label, and README.
- Keep Android package/id stable unless a deliberate migration is planned; prefer changing `app_name`/UI strings first. Builder may choose the least risky rename path and document it.

### 2. Navigation and information architecture

Bottom navigation tabs:
1. **Accounts** — list/manage accounts, archive/unarchive, show balances. Account detail may be a drill-in from this tab.
2. **Transactions** — primary home. Contains top header/summary, account tabs (when multiple accounts), and transaction list. Add actions via expandable FAB.
3. **Templates** — create/edit/delete/apply templates; repeating templates show plan/status.
4. **Settings** — budgets, categories, export/backup, currency selection, app info/README-relevant settings.

Budgets and Categories move under Settings (or reachable from Settings sections) because bottom nav is limited to 4 tabs. Existing flows remain accessible.

### 3. Transactions tab header, summary, and account tabs

**Top header row (above summary):**
- **Left:** Current account name + arrow. Tapping arrow opens an account summary dropdown showing: Opening balance, Income, Expenses, Current balance (for the current scope/account). This is a summary dropdown (confirmed), not the primary account switcher.
- **Right:** icon buttons for Pie chart, Filter/Search, and Overflow (3 dots).

**Overflow menu (3 dots):** Account history graph, Balance/Reconcile account, Sort options, Archive. “Balance/Reconcile account” means add an adjustment transaction so account balance matches a real-world balance entered by user (confirmed).

**Summary section:**
- **Month net line/card:** `This month income - This month expense = Net this month` (confirmed). Current balance is shown separately; do not confuse month net with current balance.
- **Month summary card:** “Month start”, “Expenses”, “Left today” (month start balance - expenses so far this month; labels/formula must be explicit and tested). For a single account, month start balance = initial balance + net transactions before month start. Builder must define and document the exact formula for “All accounts” and for transfers.
- **Totals row/cards:** **Total income, Total expense, Total transferred** — all-time since account creation/start for the selected scope (confirmed). “Transferred” = transfers out from the selected scope. For “All accounts”, scope is all accounts; builder must define exact aggregation and avoid double-counting internal transfers.

**Account tabs (when more than one account exists):**
- Show account-name tabs under the top header/summary section.
- Each tab shows transactions for that account. The active tab determines the current account context.
- The expandable FAB adds the transaction to the currently selected account tab.
- Final tab is **Grand Total** (aggregated across accounts). Builder must define Grand Total summary/transaction behavior clearly.

If only one account exists, tabs may be hidden or simplified; behavior must remain clear.

### 4. Add actions FAB

Small bottom-left FAB on Transactions (at minimum). Primary FAB has an arrow/expand affordance. Expanding reveals actions:
- Add expense
- Add income
- Add transfer
- Add transaction (generic form allowing type selection)

The FAB adds the transaction to the currently selected account tab/context. Actions open appropriate form screens/dialog flows. Over-budget warning behavior remains: warn, never block save.

### 5. Category/subcategory icons

- Add `icon: String?` (emoji/icon key) to Category domain/entity/mapper/DB with migration.
- Category/subcategory pickers and displays show icon + name.
- Icon picker dialog/sheet: searchable, sorted/grouped by name; categories of icons (Food, Transport, Home, etc.) are acceptable if names are clear. Picker should be easy to browse on mobile.
- Starter categories in onboarding get sensible default icons.

### 6. Templates replacing Recurring

Replace `RecurringRule` concept/UI with `Template`:

Suggested fields:
- `id`
- `title` (required)
- `type` (EXPENSE/INCOME/TRANSFER)
- `amountMinor`
- `accountId`
- `categoryId?`
- `transferToAccountId?`
- `note?`
- `defaultAction` (`SAVE` or `EDIT`) — when applying template: SAVE creates transaction immediately using template defaults/date=today (or configured); EDIT opens prefilled form.
- `repeatPlan`: none or periodic (`frequency`, `startDate`, `endDate?`, `lastGeneratedDate?`, `isActive`) for repeating templates.

Apply behavior:
- `EDIT`: open prefilled transaction form.
- `SAVE`: create transaction immediately. If it would be over budget, still save (never block) and show a non-blocking snackbar/banner warning with over-budget details (confirmed).

Migration strategy:
- Migrate existing recurring rules to templates preserving behavior and generated-instance idempotency keys where possible.
- Existing transaction `recurringRuleId/recurringScheduledDate` may be renamed/migrated to template-equivalent fields or kept with compatibility mapping; builder should choose safest Room migration.
- Generation hook remains on app resume/lifecycle, now driven by repeating templates.

### 7. Full ISO currency support

- Add currency metadata source in code (static ISO 4217 list): code, display name, symbol, fractionDigits. Include all active ISO 4217 currencies.
- `MoneyMinor` currently assumes 2 decimals. Redesign to represent minor units with currency fraction digits:
  - Option inside A: `MoneyMinor` stores raw minor units; formatting/parsing receives `CurrencyInfo`/fractionDigits. Arithmetic remains integer minor-unit arithmetic in the same currency.
  - Input fields must accept correct decimal places per selected currency.
  - Display uses symbol/code consistently (e.g., `$1,234.56`, `¥1,235`, `د.ك1.234` as feasible; at minimum code+correct decimals/symbol).
- Persist selected currency code in preferences (existing). Currency selection screen/picker in onboarding and Settings should list all ISO currencies, searchable by code/name.
- Single-currency app rule remains: one app currency; no per-account currency.
- **Currency change after data exists:** blocked (recommended, confirmed). Currency is selectable in onboarding; once any account/transaction/budget/template exists, Settings shows current currency read-only with explanation. No silent conversion/reinterpretation.

### 8. README

Replace root `README.md` with real project documentation:
- Spendwise name/short description
- Feature list (including budgets, live feedback, templates, icons, ISO currencies, local-only)
- Screenshots/GIF placeholders or instructions (optional)
- Tech stack
- Project structure (high level)
- Setup/build/test commands
- APK/release info (GitHub Releases + CI-built APK)
- Privacy/local-only note
- License/status note (clean-room; do not mention copying MyExpenses GPL code)

## Data/migration impact

- Category: add `icon`.
- RecurringRule -> Template: new table/entity/fields; migrate data; update generation.
- Transaction recurring linkage: migrate/compat as needed.
- Currency/fraction digits: may require storing currency code in app prefs only (already) and changing money formatting/parsing; if amounts are stored as minor units, fraction digits must be derived from selected currency. Existing data was created under 2-decimal assumption (USD/default). Migration must preserve values correctly; if old data lacks currency, assume existing stored currencyCode/default USD with 2 decimals or migrate carefully with explicit rule.
- Room version bump and migration tests required.

## Accessibility and UX quality

- Labels/content descriptions for icon pickers, FAB expand actions, summary cards, and amount fields.
- Sufficient contrast in light/dark themes.
- Large text support; no clipped critical numbers.
- Keyboard/input types appropriate for amount/date.
- Clear empty/loading/error states.

## Verification

- Unit tests for money parsing/formatting across 0/2/3 fraction-digit currencies.
- Unit tests for template migration/generation/idempotency.
- ViewModel tests for new nav summary, FAB actions, template apply/repeat behavior.
- Existing budget/transaction tests updated.
- `./gradlew :app:testDebugUnitTest :app:lint :app:assembleDebug`.
- `connectedDebugAndroidTest` when device/emulator available.

## Risks

- Currency fraction-digit migration is easy to get wrong; must be covered by tests and explicit migration rules.
- Replacing Recurring with Templates can regress generation; preserve idempotency.
- Navigation restructure touches many screens; keep routes/simple state stable.
- Icon picker can become noisy; sort/group by name and make searchable.

## Resolved builder-check questions

1. **Currency change after data exists:** blocked after any account/transaction/budget/template exists; Settings shows read-only current currency with explanation. No silent conversion/reinterpretation.
2. **Template `SAVE` over budget:** save immediately, then show non-blocking snackbar/banner warning with over-budget details. Never block save.
3. **Top summary totals:** Total income, Total expense, Total transferred, all-time since account creation/start for selected scope. “Transferred” = transfers out from selected scope.

## Open questions for builder (resolved/defaulted)

- Screenshot unavailable: use selected “Account card + totals” layout and standard MD3 patterns.
- Package rename: prefer user-visible Spendwise rename; avoid disruptive package id change unless necessary.
- “Left today” formula: implement clearly documented/tested month balance formula; prefer account-aware balance (initial + transactions before start + month-to-date net, or clearly defined variant) and label unambiguously.
- “All accounts” transfer aggregation: define clearly to avoid double-counting internal transfers; test it.
