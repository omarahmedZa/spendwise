package com.myexpenseslite.domain.model

@JvmInline
value class MoneyMinor(val cents: Long) : Comparable<MoneyMinor> {
    operator fun plus(other: MoneyMinor): MoneyMinor = MoneyMinor(cents + other.cents)

    operator fun minus(other: MoneyMinor): MoneyMinor = MoneyMinor(cents - other.cents)

    operator fun unaryMinus(): MoneyMinor = MoneyMinor(-cents)

    override fun compareTo(other: MoneyMinor): Int = cents.compareTo(other.cents)

    fun isNegative(): Boolean = cents < 0

    fun isZero(): Boolean = cents == 0L

    /**
     * Formats with 2 decimal places for backward compatibility.
     * Prefer [MoneyFormatter.formatPlain] with an explicit [CurrencyInfo] for currency-aware formatting.
     */
    fun formatPlain(): String = MoneyFormatter.formatPlain(cents, 2)

    companion object {
        val ZERO = MoneyMinor(0L)
    }
}
