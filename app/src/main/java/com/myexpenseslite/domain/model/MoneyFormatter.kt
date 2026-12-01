package com.myexpenseslite.domain.model

import java.math.BigInteger
import kotlin.math.abs

object MoneyFormatter {

    fun formatPlain(amount: MoneyMinor, currency: CurrencyInfo): String {
        return formatPlain(amount.cents, currency.fractionDigits)
    }

    fun formatPlain(amountMinor: Long, fractionDigits: Int): String {
        if (amountMinor == Long.MIN_VALUE) return formatLongMinValue(fractionDigits)
        val negative = amountMinor < 0
        val absolute = abs(amountMinor)
        val sign = if (negative) "-" else ""
        if (fractionDigits == 0) {
            return "$sign$absolute"
        }
        val factor = pow10(fractionDigits)
        val whole = absolute / factor
        val fraction = (absolute % factor).toString().padStart(fractionDigits, '0')
        return "$sign$whole.$fraction"
    }

    private fun formatLongMinValue(fractionDigits: Int): String {
        val absolute = BigInteger.valueOf(Long.MIN_VALUE).abs()
        if (fractionDigits == 0) return "-$absolute"
        val factor = BigInteger.TEN.pow(fractionDigits)
        val whole = absolute.divide(factor)
        val fraction = absolute.remainder(factor).toString().padStart(fractionDigits, '0')
        return "-$whole.$fraction"
    }

    fun formatWithSymbol(amount: MoneyMinor, currency: CurrencyInfo): String {
        return "${currency.symbol}${formatPlain(amount, currency)}"
    }

    fun parseToMinor(input: String, currency: CurrencyInfo): MoneyMinor? {
        return parseToMinor(input, currency.fractionDigits)
    }

    fun parseToMinor(input: String, fractionDigits: Int): MoneyMinor? {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) return null

        var s = trimmed
        val negative = s.startsWith("-")
        if (negative) s = s.substring(1)
        if (s.startsWith("+")) s = s.substring(1)
        if (s.isEmpty()) return null

        // Allow '.' or ',' as decimal separator, but not both in confusing ways.
        // Normalize ',' to '.' for parsing when it looks like a decimal separator.
        val normalized = normalizeDecimalSeparator(s) ?: return null

        val parts = normalized.split('.')
        if (parts.size > 2) return null

        val wholePart = parts[0]
        val fracPart = if (parts.size == 2) parts[1] else ""

        if (wholePart.isEmpty() && fracPart.isEmpty()) return null
        if (!wholePart.all { it.isDigit() }) return null
        if (!fracPart.all { it.isDigit() }) return null

        if (fractionDigits == 0) {
            if (fracPart.isNotEmpty()) return null
            val whole = wholePart.toLongOrNull() ?: return null
            val minor = whole
            return MoneyMinor(if (negative) -minor else minor)
        }

        if (fracPart.length > fractionDigits) return null

        val whole = if (wholePart.isEmpty()) 0L else wholePart.toLongOrNull() ?: return null
        val factor = pow10(fractionDigits)
        val frac = if (fracPart.isEmpty()) 0L else fracPart.padEnd(fractionDigits, '0').toLongOrNull() ?: return null

        val minor = try {
            Math.addExact(Math.multiplyExact(whole, factor), frac)
        } catch (_: ArithmeticException) {
            return null
        }

        return MoneyMinor(if (negative) -minor else minor)
    }

    private fun normalizeDecimalSeparator(s: String): String? {
        val hasDot = '.' in s
        val hasComma = ',' in s
        if (hasDot && hasComma) {
            // Treat the last one as decimal separator, other as grouping - only if grouping makes sense.
            val lastDot = s.lastIndexOf('.')
            val lastComma = s.lastIndexOf(',')
            return if (lastComma > lastDot) {
                // comma is decimal separator, dots are grouping
                val withoutGrouping = s.replace(".", "")
                if (withoutGrouping.count { it == ',' } != 1) null else withoutGrouping.replace(',', '.')
            } else {
                // dot is decimal separator, commas are grouping
                val withoutGrouping = s.replace(",", "")
                if (withoutGrouping.count { it == '.' } != 1) null else withoutGrouping
            }
        }
        if (hasComma) {
            // Single comma - treat as decimal separator if it looks like one
            if (s.count { it == ',' } != 1) return null
            return s.replace(',', '.')
        }
        return s
    }

    private fun pow10(digits: Int): Long {
        var result = 1L
        repeat(digits) { result *= 10L }
        return result
    }
}
