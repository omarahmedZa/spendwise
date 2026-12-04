# Spendwise

Spendwise is a local-only Android personal finance app for tracking accounts, transactions, budgets, and reusable templates. It is built with Kotlin and Jetpack Compose, stores data on-device in Room, and uses a single app currency selected during onboarding.

## Features

- **Themes**: Choose Material or Liquid Glass, six color palettes, and System / White / Dark mode on a setup screen before the welcome page. Change it later from More → Theme & colors. Liquid Glass has **Regular** (frosted) and **Clear** (thin, highly transparent) styles. The theme is a whole-app system: a translucent content sheet over the animated background, glass cards, glass page sheets on secondary screens, rounded fields/chips/dialogs, transparent top bars, and one floating glass navigation capsule with a moving selection lens. Changes are kept as a draft and only saved when you press Done; a "Restart required" dialog then offers an explicit Restart button. The launcher icon switches to the matching palette. Liquid Glass samples the live content behind the navigation capsule every frame, then frosts it with a native Gaussian blur and bends it through an AGSL refraction shader (edge lensing, palette tint, and a thin specular rim) on Android 13+. On older versions, with Reduce effects on, or if the shader is unavailable it falls back to frosted Tier A chrome. Reduce effects and High contrast toggles are included.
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
- **Restore options**: Restore backup is on the welcome screen (a high-contrast pill button) and in More next to Back up now. Restore the latest app-private backup, restore from a chosen backup folder, or pick any backup file. After a reinstall, re-select the backup folder to restore from it. A successful restore marks setup complete and shows a restart screen; after tapping Restart the app opens on Transactions with the restored data, not on the welcome page.
- **CSV import**: Import the exported CSV format (`date,type,amount_minor,category,account,time`). Missing accounts and categories are created automatically; transfers are skipped because the export has no destination account.

## Screenshots

Captured on an Android 15 (API 35) emulator.

| Welcome | Liquid Glass (light) |
| --- | --- |
| ![Welcome](docs/screenshots/welcome.png) | ![Liquid Glass light](docs/screenshots/liquid-glass-light.png) |

| Liquid Glass (dark) | Appearance |
| --- | --- |
| ![Liquid Glass dark](docs/screenshots/liquid-glass-dark.png) | ![Appearance](docs/screenshots/theme-setup.png) |

| Restore backup | Glass bar detail |
| --- | --- |
| ![Restore backup](docs/screenshots/restore.png) | ![Glass bar detail](docs/screenshots/glass-bar-detail.png) |

The close-up shows the bar over live list content: the backdrop is sampled every frame, frosted with a Gaussian blur, and bent near the rim by the AGSL shader.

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

### Liquid Glass engine

The glass navigation capsule is rendered by `ui/liquidglass/LiquidGlass.kt`, not by a bitmap overlay:

1. `Modifier.liquidGlassSource` records only the bar-sized strip of the content panel behind the capsule into a Compose `GraphicsLayer`, using the shared `DrawScope.record` API so the real content lands in the layer.
2. The bar applies a native `RenderEffect` Gaussian blur to that strip.
3. The blurred strip is composed into a second layer, and an AGSL `RuntimeShader` samples it at a rim-focused displacement to produce refraction, saturation recovery, palette tint, the specular rim, and the top sheen.
4. On API < 33, when Reduce effects is on, or on any shader failure, the bar draws the Tier A frosted chrome instead (solid fill, palette wash, hairline highlights).

This is a real-time, content-aware glass effect built for Android; it follows Apple's Liquid Glass language without claiming a pixel-identical copy of Apple's implementation. It is verified on an Android 15 (API 35) emulator, including live scrolling, light/dark modes, Regular/Clear styles, high contrast, Reduce effects, the Material fallback, the theme draft/restart flow, and a full backup restore on the welcome page.

### Whole-app glass pass

Beyond the bar, the glass theme uses one translucent content sheet (74% light / 80% dark), tinted glass cards with a hairline rim but no second blur, and floating glass page sheets for welcome, restore, appearance, categories, savings, budget editor, and the transaction form. Global rounded shapes unify text fields, chips, menus, and dialogs; top app bars are transparent in glass mode. Primary actions stay filled for contrast, and FABs receive enough bottom padding to sit above the dock.

### Theme apply and restart

Theme selections are a local draft. Nothing is persisted and no launcher alias changes while you tap through designs, palettes, modes, or glass styles. Pressing Done saves the draft and opens a "Restart required" dialog with **Restart app** and **Later**. Restart uses a fresh base-activity task plus a repository reload, so the app never closes itself and the selected icon alias cannot disable the running task. The only full process restart is the backup-restore restart, which needs to reopen the database.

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
