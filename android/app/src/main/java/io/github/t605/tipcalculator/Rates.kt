package io.github.t605.tipcalculator

import java.math.BigDecimal
import java.math.RoundingMode
import org.json.JSONArray
import org.json.JSONObject

// Exchange rates, the same rules as src/rates.ts: today's saved copy without asking the network;
// otherwise the Tip Calculator API, then Frankfurter; if both fail, an older saved copy.

const val FRANKFURTER_URL = "https://api.frankfurter.dev/v2"

const val SOURCE_API = "api"
const val SOURCE_FRANKFURTER = "frankfurter"

/** `per`: how many units of each currency one unit of `base` buys. `date` is the oldest rate date. */
data class Rates(val base: String, val per: Map<String, Double>, val date: String, val source: String)

/** `fetchedOn` is the local day of the download (YYYY-MM-DD). */
data class CachedRates(val rates: Rates, val fetchedOn: String)

/** Where the one saved copy of the rates lives. Nothing else is stored on the phone. */
interface RatesStore {
    fun read(): String?
    fun write(text: String)
}

/** GET a URL and return the body; throws when it can't be reached or answers an error. */
fun interface Fetcher {
    fun get(url: String): String
}

private val ISO_DATE = Regex("^\\d{4}-\\d{2}-\\d{2}$")

private fun isGood(rate: Double?) = rate != null && rate.isFinite() && rate > 0

private fun number(value: Any?): Double? = (value as? Number)?.toDouble()

fun apiRatesUrl(codes: List<String>): String {
    val base = if (DEFAULT_CURRENCY in codes) DEFAULT_CURRENCY else codes.first()
    return "$API_URL/rates?base=$base&quotes=${codes.filter { it != base }.joinToString(",")}"
}

fun frankfurterRatesUrl(codes: List<String>): String =
    "$FRANKFURTER_URL/rates?base=EUR&quotes=${codes.filter { it != "EUR" }.joinToString(",")}"

private fun collect(base: String, rows: JSONArray, codes: List<String>, source: String): Rates? {
    val per = mutableMapOf(base to 1.0)
    val dates = mutableListOf<String>()
    for (i in 0 until rows.length()) {
        val row = rows.optJSONObject(i) ?: continue
        val quote = row.opt("quote") as? String ?: continue
        val rate = number(row.opt("rate"))
        val date = row.opt("date") as? String ?: continue
        if (!isGood(rate) || !ISO_DATE.matches(date) || quote == base || quote !in codes) continue
        per[quote] = rate!!
        dates.add(date)
    }
    if (!codes.all { isGood(per[it]) } || dates.isEmpty()) return null
    return Rates(base, per, dates.min(), source)
}

/** Frankfurter answers a list of { date, base, quote, rate } for base EUR. */
fun parseFrankfurterRates(text: String, codes: List<String>): Rates? {
    val rows = runCatching { JSONArray(text) }.getOrNull() ?: return null
    for (i in 0 until rows.length()) {
        val row = rows.optJSONObject(i) ?: continue
        if (row.opt("base") != "EUR") return null
    }
    return collect("EUR", rows, codes, SOURCE_FRANKFURTER)
}

/** The API answers { base, rates: [{ quote, rate, date }] }. */
fun parseApiRates(text: String, codes: List<String>): Rates? {
    val body = runCatching { JSONObject(text) }.getOrNull() ?: return null
    val base = body.opt("base") as? String ?: return null
    val rows = body.optJSONArray("rates") ?: return null
    return if (base in codes) collect(base, rows, codes, SOURCE_API) else null
}

/** How many units of `to` one unit of `from` buys (both through the base). */
fun rateBetween(from: String, to: String, rates: Rates): Double =
    if (from == to) 1.0 else rates.per.getValue(to) / rates.per.getValue(from)

fun convert(amount: Double, from: String, to: String, rates: Rates): Double = amount * rateBetween(from, to, rates)

/** Four decimals with the target currency's decimal separator, e.g. "3,6512". */
fun formatRate(rate: Double, format: MoneyFormat): String =
    BigDecimal(rate).setScale(4, RoundingMode.HALF_UP).toPlainString().replace(".", format.decimal)

fun encodeCache(cached: CachedRates): String = JSONObject()
    .put("fetchedOn", cached.fetchedOn)
    .put(
        "rates",
        JSONObject()
            .put("base", cached.rates.base)
            .put("per", JSONObject(cached.rates.per as Map<*, *>))
            .put("date", cached.rates.date)
            .put("source", cached.rates.source),
    )
    .toString()

/** Null when the saved text is missing or damaged. */
fun decodeCache(text: String?): CachedRates? = runCatching {
    val root = JSONObject(text!!)
    val fetchedOn = root.getString("fetchedOn")
    val r = root.getJSONObject("rates")
    val p = r.getJSONObject("per")
    val per = p.keys().asSequence().associateWith { number(p.get(it)) }
    val base = r.getString("base")
    val date = r.getString("date")
    val source = r.getString("source")
    require(ISO_DATE.matches(fetchedOn) && ISO_DATE.matches(date))
    require(source == SOURCE_API || source == SOURCE_FRANKFURTER)
    require(per.isNotEmpty() && per.values.all { isGood(it) } && per[base] == 1.0)
    CachedRates(Rates(base, per.mapValues { it.value!! }, date, source), fetchedOn)
}.getOrNull()

enum class RatesStatus { OFF, LOADING, READY, SAVED, ERROR }

data class RatesState(val status: RatesStatus, val rates: Rates? = null)

/** Blocking: call it off the main thread. `today` is the local date as YYYY-MM-DD. */
fun loadRates(fetcher: Fetcher, store: RatesStore, today: String, codes: List<String>): RatesState {
    val usable = decodeCache(store.read())?.takeIf { cached -> codes.all { isGood(cached.rates.per[it]) } }
    if (usable != null && usable.fetchedOn == today) return RatesState(RatesStatus.READY, usable.rates)
    val fresh = runCatching { parseApiRates(fetcher.get(apiRatesUrl(codes)), codes)!! }
        .recoverCatching { parseFrankfurterRates(fetcher.get(frankfurterRatesUrl(codes)), codes)!! }
        .getOrNull()
    if (fresh == null) {
        return if (usable != null) RatesState(RatesStatus.SAVED, usable.rates) else RatesState(RatesStatus.ERROR)
    }
    store.write(encodeCache(CachedRates(fresh, today)))
    return RatesState(RatesStatus.READY, fresh)
}
