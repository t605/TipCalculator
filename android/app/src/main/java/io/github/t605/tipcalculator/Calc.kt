package io.github.t605.tipcalculator

import java.math.BigDecimal
import java.math.RoundingMode

// Pure calculation and validation, the same rules as the website's src/calc.ts.

const val MAX_TIP_PERCENT = 100
const val MIN_PEOPLE = 1
const val MAX_PEOPLE = 5

const val TIP_ERROR = "Tip must be from 0 to $MAX_TIP_PERCENT%"
const val PEOPLE_ERROR = "Number of people must be from $MIN_PEOPLE to $MAX_PEOPLE"

/** Accepts "321,00" or "321.00"; returns 0 for empty, invalid or negative input. */
fun parseNumber(value: String): Double {
    val number = value.replaceFirst(',', '.').toDoubleOrNull() ?: return 0.0
    return if (number.isFinite() && number > 0) number else 0.0
}

/** Keeps only digits and one decimal separator (comma or dot). */
fun sanitizeDecimal(value: String): String {
    val cleaned = value.filter { it in '0'..'9' || it == '.' || it == ',' }
    val first = cleaned.indexOfFirst { it == '.' || it == ',' }
    if (first == -1) return cleaned
    return cleaned.substring(0, first + 1) + cleaned.substring(first + 1).filter { it != '.' && it != ',' }
}

/** An empty tip counts as 0%. Anything above MAX_TIP_PERCENT is an error. */
fun tipError(tip: String): String? = if (parseNumber(tip) > MAX_TIP_PERCENT) TIP_ERROR else null

/** An empty field counts as one person. 0 or more than MAX_PEOPLE is an error. */
fun peopleError(people: String): String? {
    if (people.isBlank()) return null
    val n = people.trim().toIntOrNull()
    return if (n != null && n in MIN_PEOPLE..MAX_PEOPLE) null else PEOPLE_ERROR
}

/** Whole number of people; empty or invalid counts as 1. */
fun parsePeople(value: String): Int = value.toIntOrNull()?.takeIf { it >= MIN_PEOPLE } ?: MIN_PEOPLE

data class TipResult(
    val tipAmount: Double,
    val total: Double,
    val tipPerPerson: Double,
    val totalPerPerson: Double,
)

/** The amounts, or null when the tip or the number of people is out of range. */
fun calculate(bill: String, tip: String, people: String): TipResult? {
    if (tipError(tip) != null || peopleError(people) != null) return null
    val billValue = parseNumber(bill)
    val tipAmount = billValue * parseNumber(tip) / 100
    val total = billValue + tipAmount
    val n = parsePeople(people)
    return TipResult(tipAmount, total, tipAmount / n, total / n)
}

/** `count` people pay `amount` instead of the shown share. */
data class SplitRounding(val count: Int, val amount: Double)

/**
 * When the shown per-person share times the number of people does not give the shown total
 * (10.00 / 3 = 3.33 each, but 3 x 3.33 = 9.99), says who pays the difference.
 * Works in whole minor units of the currency. Null when the shares add up exactly.
 */
fun splitRounding(total: Double, people: Int, decimals: Int): SplitRounding? {
    if (!total.isFinite() || people < 2) return null
    // The same rounding the screen uses, counted in whole cents.
    fun toMinor(value: Double): Long =
        BigDecimal(value).setScale(decimals, RoundingMode.HALF_UP).movePointRight(decimals).toLong()
    val totalMinor = toMinor(total)
    val shareMinor = toMinor(total / people)
    val difference = totalMinor - shareMinor * people
    if (difference == 0L) return null
    val step = if (difference > 0) 1 else -1
    val amount = BigDecimal.valueOf(shareMinor + step).movePointLeft(decimals).toDouble()
    return SplitRounding(kotlin.math.abs(difference).toInt(), amount)
}
