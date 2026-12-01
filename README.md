# Spendwise

Spendwise is a local-only Android personal finance app for tracking accounts, transactions, budgets, and reusable templates. It is built with Kotlin and Jetpack Compose, stores data on-device in Room, and uses a single app currency selected during onboarding.

## Features

- **Accounts**: Create and manage accounts, view balances, and work from an account-aware Transactions view.
- **Transactions**: Record expenses, income, and transfers. The Transactions tab has an account header (avatar, balance, search, totals and actions), a centred Total block showing opening balance, income and expenses for the current scope, and a dense transaction list with category icons, `Parent > Child` paths, notes, coloured amounts and dates. Each row has an actions menu to edit or delete the transaction.
- **Expandable add actions**: A bottom-right expandable FAB provides Add expense, Add income, Add transfer, and Add transaction actions in the current account context.
- **Budgets**: Category budgets apply across all accounts. Transfers are excluded from expense budgets; expenses count; refunds/negative expenses reduce spent; income is excluded from expense budgets. Parent/subcategory roll-up is preserved. Over-budget conditions warn but never block saving.
- **Accounts**: Each account row expands to a balance breakdown (opening balance, income, expenses, transfers, current balance) with copy-to-clipboard.
- **Category tree**: Category management shows an expandable parent/child tree with per-row actions (edit, add subcategory, archive, delete), a "New category" dialog, and a full-screen symbol picker with search and category tabs.
- **Templates**: Templates replace recurring rules. A template can be applied directly with a default action (`SAVE` or `EDIT`) and can optionally include a periodic repeat plan. Template generation is idempotent to avoid duplicate generated transactions.
- **Category icons**: Categories and subcategories support icons, with icon selection available in category management flows.
- **Full ISO 4217 currency support**: Currency selection uses a full ISO 4217 catalog with currency code, display name, symbol, and fraction digits. Money is formatted and parsed according to the selected currency's fraction digits.
- **Currency lock**: The app currency can be selected during onboarding. After accounts, transactions, budgets, or templates exist, currency changes are blocked in Settings and the current currency is shown read-only with an explanation. There is no silent conversion or reinterpretation of existing amounts.
- **Local backup/export**: Settings includes CSV export and local backup/restore workflows. Backup restore requires an app restart before using data.

## Privacy

Spendwise is local-only. Financial data is stored in the app's on-device Room database. The app does not include cloud sync or bank import. CSV export and backup/restore are user-initiated local file operations.

## Tech Stack

- **Language**: Kotlin
- **UI**: Jetpack Compose, Material 3
- **Navigation**: Navigation Compose
- **DI**: Hilt
- **Persistence**: Room (SQLite)
- **Async**: Kotlin Coroutines / Flow
- **Build**: Android Gradle Plugin, Gradle Kotlin DSL, KSP
- **Testing**: JUnit4, MockK, Turbine, Robolectric, AndroidX test, Compose UI test

## Project Details

- **Application ID / namespace**: `com.myexpenseslite` (user-facing app name: Spendwise)
- **Min SDK**: 26
- **Target / Compile SDK**: 35
- **Java**: 17
- **Room schema**: version 4, exported schemas in `app/schemas/com.myexpenseslite.data.local.db.AppDatabase/`
- **Migrations**: Room migrations are included for schema evolution; existing local data is preserved through migrations where present.

## Setup

### Prerequisites

- JDK 17
- Android SDK with Android 35 platform and Build Tools 35.0.0
- Android Studio (recommended) or command-line Android SDK tools

### Environment

Set the Android SDK and Java environment variables as needed for your machine:

```bash
export JAVA_HOME="/path/to/jdk-17"
export ANDROID_HOME="$HOME/Android/Sdk"
export ANDROID_SDK_ROOT="$ANDROID_HOME"
export PATH="$JAVA_HOME/bin:$ANDROID_HOME/cmdline-tools/latest/bin:$ANDROID_HOME/platform-tools:$PATH"
```

## Build and Test

Run unit tests, lint, and a debug APK build:

```bash
./gradlew :app:testDebugUnitTest :app:lint :app:assembleDebug
```

Run connected instrumented tests when an Android device or emulator is available:

```bash
./gradlew :app:connectedDebugAndroidTest
```

## APK / Release Workflow

The GitHub Actions workflow `.github/workflows/release-apk.yml` builds a debug APK when a GitHub Release is published. It sets up Java 17 and Android SDK components, runs `./gradlew :app:assembleDebug`, renames the APK to `spendwise-<tag>-debug.apk`, and uploads it to the published release.

## Data and Money Model Notes

- Money is stored and calculated as integer minor units (`Long`) to avoid floating-point money calculations.
- Display and parsing use ISO 4217 currency fraction digits for the selected app currency.
- The app is single-currency: one selected currency applies across the app.

## License / Clean-Room Note

Spendwise is a clean-room implementation. It is inspired by the general problem space of personal expense tracking, but it does not copy GPL source code from MyExpenses or other projects. Add a repository license file if you intend to distribute the project under a specific license.
