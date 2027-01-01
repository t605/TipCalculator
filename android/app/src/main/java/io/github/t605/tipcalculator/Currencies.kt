package io.github.t605.tipcalculator

import org.json.JSONObject

// The currency list from the Tip Calculator API, the same rules as src/currencies.ts.

const val API_URL = "https://tip-calculator-api.yeruhi.workers.dev/v1"
const val CURRENCIES_URL = "$API_URL/currencies?enabled=true"

private val CODE = Regex("^[A-Z]{3}$")

/**
 * Reads { items: [{ code, decimals, decimalSeparator, groupSeparator, enabled }] }.
 * Keeps switched-on currencies with a sound format, the built-in eight first in their usual
 * order, then the others by code. Null when nothing usable is left.
 */
fun parseCurrencyList(text: String): List<CurrencyOption>? {
    val items = runCatching { JSONObject(text).getJSONArray("items") }.getOrNull() ?: return null
    val list = mutableListOf<CurrencyOption>()
    for (i in 0 until items.length()) {
        val item = items.optJSONObject(i) ?: continue
        val code = item.opt("code") as? String ?: continue
        if (item.opt("enabled") == false || !CODE.matches(code)) continue
        val decimals = item.opt("decimals") as? Int ?: continue
        val decimal = item.opt("decimalSeparator") as? String ?: continue
        val group = item.opt("groupSeparator") as? String ?: continue
        if (decimals !in 0..3 || decimal.length != 1 || group.length > 1 || group == decimal) continue
        if (list.any { it.code == code }) continue
        list.add(CurrencyOption(code, MoneyFormat(decimal, group, decimals)))
    }
    if (list.isEmpty()) return null
    val order = BUILT_IN_CURRENCIES.map { it.code }
    fun rank(code: String) = order.indexOf(code).let { if (it == -1) order.size else it }
    return list.sortedWith(compareBy<CurrencyOption> { rank(it.code) }.thenBy { it.code })
}
