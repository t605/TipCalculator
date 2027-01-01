package io.github.t605.tipcalculator

import java.math.BigDecimal
import java.math.RoundingMode

// Currencies and how money is written in each of them, the same table as src/money.ts.
// The format is fixed per currency, never taken from the phone's language, so tests are predictable.

const val DEFAULT_CURRENCY = "USD"

data class MoneyFormat(val decimal: String, val group: String, val decimals: Int)

data class CurrencyOption(val code: String, val format: MoneyFormat)

val BUILT_IN_CURRENCIES = listOf(
    CurrencyOption("USD", MoneyFormat(".", ",", 2)), // 1,234.50
    CurrencyOption("EUR", MoneyFormat(",", ".", 2)), // 1.234,50
    CurrencyOption("GBP", MoneyFormat(".", ",", 2)), // 1,234.50
    CurrencyOption("ILS", MoneyFormat(".", ",", 2)), // 1,234.50
    CurrencyOption("PLN", MoneyFormat(",", " ", 2)), // 1 234,50
    CurrencyOption("CZK", MoneyFormat(",", " ", 2)), // 1 234,50
    CurrencyOption("HUF", MoneyFormat(",", " ", 0)), // 1 235
    CurrencyOption("CHF", MoneyFormat(".", "'", 2)), // 1'234.50
)

/** The format of a currency in the list; the built-in table, then the USD way, if it is missing. */
fun formatOf(code: String, list: List<CurrencyOption>): MoneyFormat =
    list.find { it.code == code }?.format
        ?: BUILT_IN_CURRENCIES.find { it.code == code }?.format
        ?: BUILT_IN_CURRENCIES.first().format

/** The currency to show after the list changed: the same one if still there, else USD, else the first. */
fun keepOrDefault(code: String, list: List<CurrencyOption>): String = when {
    list.any { it.code == code } -> code
    list.any { it.code == DEFAULT_CURRENCY } -> DEFAULT_CURRENCY
    else -> list.firstOrNull()?.code ?: DEFAULT_CURRENCY
}

/** Writes an amount with the given format, without the currency code. */
fun formatAmount(value: Double, format: MoneyFormat): String {
    val safe = if (value.isFinite()) kotlin.math.abs(value) else 0.0
    // Rounds the exact binary value, like toFixed() on the website.
    val rounded = BigDecimal(safe).setScale(format.decimals, RoundingMode.HALF_UP)
    val text = rounded.toPlainString()
    val whole = text.substringBefore('.')
    val grouped = whole.reversed().chunked(3).joinToString(format.group.reversed()).reversed()
    val sign = if (value < 0 && rounded.signum() != 0) "-" else ""
    return sign + if (format.decimals > 0) grouped + format.decimal + text.substringAfter('.') else grouped
}
