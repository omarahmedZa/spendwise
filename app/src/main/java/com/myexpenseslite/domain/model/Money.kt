package com.myexpenseslite.domain.model

import kotlin.math.abs

@JvmInline
value class MoneyMinor(val cents: Long) : Comparable<MoneyMinor> {
    operator fun plus(other: MoneyMinor): MoneyMinor = MoneyMinor(cents + other.cents)

    operator fun minus(other: MoneyMinor): MoneyMinor = MoneyMinor(cents - other.cents)

    operator fun unaryMinus(): MoneyMinor = MoneyMinor(-cents)

    override fun compareTo(other: MoneyMinor): Int = cents.compareTo(other.cents)

    fun isNegative(): Boolean = cents < 0

    fun isZero(): Boolean = cents == 0L

    fun formatPlain(): String {
        val absolute = abs(cents)
        val sign = if (cents < 0) "-" else ""
        val whole = absolute / 100
        val fraction = (absolute % 100).toString().padStart(2, '0')
        return "$sign$whole.$fraction"
    }

    companion object {
        val ZERO = MoneyMinor(0L)
    }
}
