package com.myexpenseslite.ui

import androidx.compose.runtime.staticCompositionLocalOf

/** Explicit, user-triggered app restart. Never call this automatically. */
val LocalRestartApp = staticCompositionLocalOf<() -> Unit> { {} }
