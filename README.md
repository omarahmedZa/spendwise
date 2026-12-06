# Spendwise

Spendwise is a local-only Android personal finance app for tracking accounts, transactions, budgets, and reusable templates. It is built with Kotlin and Jetpack Compose, stores data on-device in Room, and uses a single app currency selected during onboarding.

## Features

- **Themes**: Choose Material or Liquid Glass, six color palettes, and System / White / Dark mode on a setup screen before the welcome page. Change it later from More → Theme & colors. Liquid Glass has **Regular** (frosted) and **Clear** (thin, highly transparent) styles. The theme is a whole-app system: a translucent content sheet over the animated background, glass cards, glass page sheets on secondary screens, rounded fields/chips/dialogs, transparent top bars, and one floating clear-glass dock with a chromatic lens that follows your finger and springs to the nearest tab on release. Primary dock selection no longer flashes a fill or ripple; only the nearest label takes the palette accent. Changes are kept as a draft and only saved when you press Done; a "Restart required" dialog then offers an explicit Restart button. The launcher icon switches to the matching palette. Liquid Glass samples the live content behind the navigation capsule every frame, then frosts it with a native Gaussian blur and bends it through an AGSL refraction shader (edge lensing, palette tint, and a thin specular rim) on Android 13+. On older versions, with Reduce effects on, or if the shader is unavailable it falls back to frosted Tier A chrome. Reduce effects and High contrast toggles are included.
- **Accounts**: Create and manage accounts, view balances, and expandable balance breakdowns (opening, income, expenses, transfers, current) with copy-to-clipboard.
- **Transactions**: Record expenses, income, and transfers from one form, with an optional time (new entries default to now). Expenses also accept a **Refund** toggle, storing a negative expense that reduces category spending and shows as a green `+` amount. The category selector shows full paths (`Food > Restaurant`) and any parent or child can be selected and saved. The Transactions tab has an account header, a centred Total block, and a day-grouped list with category icons, `Parent > Child` paths, notes, coloured amounts, and time. Each row has an actions menu to edit or delete.
- **Filters**: The Transactions filter dialog filters by category, amount min/max, notes, and date range. Dates use a calendar picker.
- **Date and time pickers**: Transaction dates, filters, chart ranges, budgets, savings deadlines, and template start/end dates all use pickers; no raw `YYYY-MM-DD` typing.
- **Charts**: Pie chart (expenses by category) and account history graph, each with Day/Week/Month/Year/Custom period selection.
- **Expandable add actions**: A bottom-right FAB provides Add expense, Add income, and Add transfer in the current account context; all three open the same transaction form.
- **Transaction form tools**: Amount field includes a simple calculator; category dropdown includes an Add category shortcut.
- **Budgets**: Budgets are available as a bottom tab. Category budgets apply across all accounts; transfers excluded, expenses count, refunds reduce spent. Over-budget warns but never blocks saving. Each budget card shows a coloured usage progress bar. Ended and future budgets remain listed, and every card has Edit and Delete.
- **Savings goals**: Savings screen (from the More tab) supports simple goals with name, target, current saved, optional deadline/note, progress bar, and add/edit/delete.
- **Category tree**: Expandable parent/child tree with per-row actions, search, New category dialog, and a full-screen symbol picker with **2,132 Material Symbols**, groups, search, and a common favourites tab. CSV categories such as `Food > Restaurant` create real parent and child records; categories imported by older versions as flat `Parent > Child` names are repaired in place at startup, preserving every transaction link.
- **Templates**: Reusable templates with default action (`SAVE`/`EDIT`) and optional periodic repeat plan; generation is idempotent.
- **Performance**: rendering and the glass shader stay on the GPU. The backdrop capture is bar-sized and drops to half/third resolution when the frame monitor sees slow frames, the background freezes at lower quality, and the app requests a 120 Hz display mode where the device supports it. The target is 60 fps minimum; 120 fps is hardware-dependent and is not claimed on devices that cannot sustain it.
- **Currency**: Full ISO 4217 catalog; money stored/calculated as integer minor units (`Long`). Currency is locked after any data exists.
- **Local backup/export**: CSV export and import, plus local backup/restore. Backups carry the currency code; restore validates the SQLite database and integrity before replacing data, adopts the backup currency, and requires an app restart before using data.
- **Scheduled backups**: Automatic backups are on by default; choose daily, weekly, monthly, or a custom interval at a chosen time. Each run writes to app-private storage and, when selected, a folder you pick once. Choose a folder to keep copies after uninstalling the app. Old copies are pruned by a retention count. Android may delay a scheduled run while the device sleeps.
- **Restore options**: Restore backup is on the welcome screen (a high-contrast pill button) and in More next to Back up now. The restore validates the database and currency, keeps a rollback copy until the restored app opens, and automatically rolls back if it cannot. Restore the latest app-private backup, restore from a chosen backup folder, or pick any backup file. A confirmed **Reset all app data** action clears every local table and returns to onboarding without deleting backup files. After a reinstall, re-select the backup folder to restore from it. A successful restore marks setup complete and shows a restart screen; after tapping Restart the app opens on Transactions with the restored data, not on the welcome page.
- **CSV import**: Import the exported CSV format (`date,type,amount_minor,category,account,time,note,transfer_to`) with an optional `# spendwise_currency=XXX` metadata line. Missing accounts are created automatically; a `Parent > Child` category creates a real parent/child tree; notes, refunds, and transfers round-trip. Imports are atomic, and re-importing the same file skips duplicate rows.

## Screenshots

Captured on an Android 15 (API 35) emulator.

| Welcome | Liquid Glass (light) |
| --- | --- |
| ![Welcome](docs/screenshots/welcome.png) | ![Liquid Glass light](docs/screenshots/liquid-glass-light.png) |

| Liquid Glass (dark) | Categories |
| --- | --- |
| ![Liquid Glass dark](docs/screenshots/liquid-glass-dark.png) | ![Category tree](docs/screenshots/categories-tree.png) |

| Child category | Symbol picker |
| --- | --- |
| ![Child category](docs/screenshots/child-category.png) | ![Symbol picker](docs/screenshots/symbol-picker.png) |

| Appearance | Restore backup |
| --- | --- |
| ![Appearance](docs/screenshots/theme-setup.png) | ![Restore backup](docs/screenshots/restore.png) |

![Dock detail](docs/screenshots/glass-bar-detail.png)

The dock is a clear capsule with a chromatic fringe. Its lens samples the dock's own icons and labels, magnifies and bends them, follows the finger while pressed, and settles on the nearest tab. No touch fill or ripple is drawn.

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

1. `Modifier.liquidGlassSource` records only the dock-sized strip of the content panel behind it into a Compose `GraphicsLayer`, using the shared `DrawScope.record` API so the real content lands in the layer.
2. The strip is blurred with a native `RenderEffect` and composed into a second layer; an AGSL `RuntimeShader` applies edge refraction, saturation, palette tint, and the specular rim.
3. The dock records its own capsule and tab row into a layer. A second AGSL shader samples that layer with a radial bend, a mild magnification, RGB dispersion, and a fresnel rim, producing the large clear lens. The lens follows the pointer, highlights the nearest tab live, and springs to its centre on release.
4. On API < 33, with Reduce effects, or on a shader failure, the dock draws a simple rim and the Tier A chrome.
5. A frame monitor can lower the capture resolution and blur cost, and the app requests a 120 Hz display mode where available. 60 fps is the floor; 120 fps depends on the device.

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
- The app is single-currency: one selected currency applies across the app. The currency locks once accounts, transactions, budgets, templates, or savings goals exist; changing it restarts the app so every amount parser and formatter uses the new fraction digits.

## License / Clean-Room Note

Spendwise is a clean-room implementation. It is inspired by the general problem space of personal expense tracking, but it does not copy GPL source code from MyExpenses or other projects. Add a repository license file if you intend to distribute the project under a specific license.
