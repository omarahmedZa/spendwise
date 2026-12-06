package com.myexpenseslite.data.preferences

import android.content.Context
import com.myexpenseslite.domain.model.CurrencyCatalog
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged

@Singleton
class UserPreferencesRepository @Inject constructor(
    @ApplicationContext context: Context,
) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun observeOnboardingCompleted(): Flow<Boolean> = callbackFlow {
        val listener = android.content.SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
            if (key == KEY_ONBOARDING_COMPLETED) trySend(isOnboardingCompleted())
        }
        trySend(isOnboardingCompleted())
        prefs.registerOnSharedPreferenceChangeListener(listener)
        awaitClose { prefs.unregisterOnSharedPreferenceChangeListener(listener) }
    }.distinctUntilChanged()

    fun isOnboardingCompleted(): Boolean = prefs.getBoolean(KEY_ONBOARDING_COMPLETED, false)

    fun getCurrencyCode(): String {
        val raw = prefs.getString(KEY_CURRENCY_CODE, DEFAULT_CURRENCY) ?: DEFAULT_CURRENCY
        return runCatching { CurrencyCatalog.get(raw).code }.getOrDefault(DEFAULT_CURRENCY)
    }

    fun setCurrencyCode(currencyCode: String) {
        val valid = runCatching { CurrencyCatalog.get(currencyCode.trim()).code }.getOrNull() ?: return
        prefs.edit()
            .putString(KEY_CURRENCY_CODE, valid)
            .apply()
    }

    var categoryRepairVersion: Int
        get() = prefs.getInt(KEY_CATEGORY_REPAIR_VERSION, 0)
        set(value) = prefs.edit().putInt(KEY_CATEGORY_REPAIR_VERSION, value).apply()

    var categorySymbolVersion: Int
        get() = prefs.getInt(KEY_CATEGORY_SYMBOL_VERSION, 0)
        set(value) = prefs.edit().putInt(KEY_CATEGORY_SYMBOL_VERSION, value).apply()

    /** Clears onboarding and one-time repair flags for a fresh start. Keeps the theme. */
    fun resetForFreshStart() {
        prefs.edit()
            .putBoolean(KEY_ONBOARDING_COMPLETED, false)
            .putInt(KEY_CATEGORY_REPAIR_VERSION, 0)
            .putInt(KEY_CATEGORY_SYMBOL_VERSION, 0)
            .apply()
    }

    fun setOnboardingCompleted(currencyCode: String) {
        val valid = runCatching { CurrencyCatalog.get(currencyCode.trim()).code }
            .getOrDefault(getCurrencyCode())
        prefs.edit()
            .putBoolean(KEY_ONBOARDING_COMPLETED, true)
            .putString(KEY_CURRENCY_CODE, valid)
            .apply()
    }

    companion object {
        private const val PREFS_NAME = "myexpenses_lite_prefs"
        private const val KEY_ONBOARDING_COMPLETED = "onboarding_completed"
        private const val KEY_CURRENCY_CODE = "currency_code"
        private const val KEY_CATEGORY_REPAIR_VERSION = "category_repair_version"
        private const val KEY_CATEGORY_SYMBOL_VERSION = "category_symbol_version"
        const val DEFAULT_CURRENCY = "USD"
    }
}
