# Spendwise

Spendwise is a local-only Android personal finance app for tracking accounts, transactions, budgets, and reusable templates. It is built with Kotlin and Jetpack Compose, stores data on-device in Room, and uses a single app currency selected during onboarding.

## Features

- **Themes**: Choose Material or Liquid Glass, six color palettes, and System / White / Dark mode on a setup screen before the welcome page. Change it later from More → Theme & colors. The launcher icon switches to the matching palette. Liquid Glass uses an animated background and a frosted navigation capsule, while content cards and forms stay solid for readability; Reduce effects and High contrast toggles are included.
- **Accounts**: Create and manage accounts, view balances, and expandable balance breakdowns (opening, income, expenses, transfers, current) with copy-to-clipboard.
- **Transactions**: Record expenses, income, and transfers from one form, with an optional time (new entries default to now). The Transactions tab has an account header, a centred Total block, and a day-grouped list with category icons, `Parent > Child` paths, notes, coloured amounts, and time. Each row has an actions menu to edit or delete.
- **Filters**: The Transactions filter dialog filters by category, amount min/max, notes, and date range. Dates use a calendar picker.
- **Date and time pickers**: Transaction dates, filters, chart ranges, budgets, savings deadlines, and template start/end dates all use pickers; no raw `YYYY-MM-DD` typing.
- **Charts**: Pie chart (expenses by category) and account history graph, each with Day/Week/Month/Year/Custom period selection.
- **Expandable add actions**: A bottom-right FAB provides Add expense, Add income, and Add transfer in the current account context; all three open the same transaction form.
- **Transaction form tools**: Amount field includes a simple calculator; category dropdown includes an Add category shortcut.
- **Budgets**: Budgets are available as a bottom tab. Category budgets apply across all accounts; transfers excluded, expenses count, refunds reduce spent. Over-budget warns but never blocks saving. Each budget card shows a coloured usage progress bar.
- **Savings goals**: Savings screen (from the More tab) supports simple goals with name, target, current saved, optional deadline/note, progress bar, and add/edit/delete.
- **Category tree**: Expandable parent/child tree with per-row actions, search, New category dialog, and full-screen symbol picker.
- **Templates**: Reusable templates with default action (`SAVE`/`EDIT`) and optional periodic repeat plan; generation is idempotent.
- **Currency**: Full ISO 4217 catalog; money stored/calculated as integer minor units (`Long`). Currency is locked after any data exists.
- **Local backup/export**: CSV export and import, plus local backup/restore. Backup restore requires an app restart before using data.
- **Scheduled backups**: Automatic backups are on by default; choose daily, weekly, monthly, or a custom interval at a chosen time. Each run writes to app-private storage and, when selected, a folder you pick once. Choose a folder to keep copies after uninstalling the app. Old copies are pruned by a retention count. Android may delay a scheduled run while the device sleeps.
- **Restore options**: Restore backup is on the welcome screen and in More next to Back up now. Restore the latest app-private backup, restore from a chosen backup folder, or pick any backup file. After a reinstall, re-select the backup folder to restore from it.
- **CSV import**: Import the exported CSV format (`date,type,amount_minor,category,account,time`). Missing accounts and categories are created automatically; transfers are skipped because the export has no destination account.

## Privacy

Spendwise is local-only. Financial data is stored in the app's on-device Room database. Android cloud auto-backup is disabled. The app does not include cloud sync or bank import. CSV export and backup/restore are local file operations; scheduled backups write to app storage and an optional folder you choose.

## Tech Stack

- **Language**: Kotlin
- **UI**: Jetpack Compose, Material 3, animated Material and Liquid Glass themes
- **Navigation**: Navigation Compose
- **DI**: Hilt
- **Persistence**: Room (SQLite)
- **Background work**: WorkManager (scheduled backups)
- **Async**: Kotlin Coroutines / Flow
- **Build**: Android Gradle Plugin, Gradle Kotlin DSL, KSP
- **Testing**: JUnit4, MockK, Turbine, Robolectric, AndroidX test, Compose UI test

## Project Details

- **Application ID / namespace**: `com.myexpenseslite` (kept for update compatibility; the user-facing app name is Spendwise)
- **Min SDK**: 26
- **Target / Compile SDK**: 35
- **Java**: 17
- **Room schema**: version 6, exported schemas in `app/schemas/com.myexpenseslite.data.local.db.AppDatabase/`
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

The GitHub Actions workflow `.github/workflows/release-apk.yml` builds a debug APK when a GitHub Release is published. It sets up Java 17 and Android SDK components, runs `./gradlew :app:assembleDebug`, renames the APK to `spendwise-<tag>-debug.apk`, and uploads it to the published release. A `workflow_dispatch` trigger can rebuild an existing tag if the release event does not fire.

CI signs debug APKs with a stable debug keystore from the `SPENDWISE_DEBUG_KEYSTORE_BASE64` repository secret, so a new build can install over an existing installation. Local builds use `~/.android/debug.keystore`.

## Data and Money Model Notes

- Money is stored and calculated as integer minor units (`Long`) to avoid floating-point money calculations.
- Display and parsing use ISO 4217 currency fraction digits for the selected app currency.
- The app is single-currency: one selected currency applies across the app.

## License / Clean-Room Note

Spendwise is a clean-room implementation. It is inspired by the general problem space of personal expense tracking, but it does not copy GPL source code from MyExpenses or other projects. Add a repository license file if you intend to distribute the project under a specific license.
