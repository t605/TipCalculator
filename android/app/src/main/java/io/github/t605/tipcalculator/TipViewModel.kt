package io.github.t605.tipcalculator

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** What is on the screen. It lives while the app is open; nothing of it is saved. */
class TipViewModel(
    private val fetcher: Fetcher,
    private val store: RatesStore,
    private val today: () -> String,
    private val io: CoroutineDispatcher = Dispatchers.IO,
) : ViewModel() {
    var bill by mutableStateOf("")
        private set
    var tip by mutableStateOf("")
        private set
    var people by mutableStateOf("")
        private set
    var currency by mutableStateOf(DEFAULT_CURRENCY)
        private set

    /** Second currency to show the total in; "" means no conversion. */
    var convertTo by mutableStateOf("")
        private set
    var splitOpen by mutableStateOf(false)
        private set
    var shareNote by mutableStateOf("")
        private set

    /** The built-in list at once, then the API's list when it answers. */
    var currencies by mutableStateOf(BUILT_IN_CURRENCIES)
        private set
    var ratesState by mutableStateOf(RatesState(RatesStatus.OFF))
        private set

    private var ratesJob: Job? = null
    private var noteJob: Job? = null

    init {
        viewModelScope.launch {
            val list = withContext(io) { runCatching { parseCurrencyList(fetcher.get(CURRENCIES_URL)) }.getOrNull() }
                ?: return@launch
            currencies = list
            currency = keepOrDefault(currency, list)
            if (list.none { it.code == convertTo }) convertTo = ""
            if (convertTo != "") refreshRates()
        }
    }

    fun onBill(value: String) {
        bill = sanitizeDecimal(value)
    }

    fun onTip(value: String) {
        tip = sanitizeDecimal(value).take(6)
    }

    fun onPeople(value: String) {
        people = value.filter { it in '0'..'9' }.take(2)
    }

    fun onCurrency(code: String) {
        currency = code
        // Converting into the same currency means nothing, so switch conversion off.
        if (code == convertTo) convertTo = ""
    }

    fun onConvertTo(code: String) {
        convertTo = code
        if (code != "") refreshRates()
    }

    fun toggleSplit() {
        splitOpen = !splitOpen
    }

    fun clear() {
        bill = ""
        tip = ""
        people = ""
        currency = DEFAULT_CURRENCY
        convertTo = ""
        splitOpen = false
        shareNote = ""
    }

    /** Also what "Try again" does. */
    fun refreshRates() {
        ratesJob?.cancel()
        if (ratesState.rates == null) ratesState = RatesState(RatesStatus.LOADING)
        val codes = currencies.map { it.code }
        ratesJob = viewModelScope.launch {
            ratesState = withContext(io) { loadRates(fetcher, store, today(), codes) }
        }
    }

    fun flashNote(text: String) {
        shareNote = text
        noteJob?.cancel()
        noteJob = viewModelScope.launch {
            delay(2500)
            shareNote = ""
        }
    }

    /** The rates, once they cover both chosen currencies. */
    val usableRates: Rates?
        get() = ratesState.rates?.takeIf { convertTo != "" && currency in it.per && convertTo in it.per }

    /** The text the Share button sends, the same as the website's; null while a field is out of range. */
    fun shareText(): String? {
        val result = calculate(bill, tip, people) ?: return null
        fun money(value: Double) = formatAmount(value, formatOf(currency, currencies))
        var text = "Bill ${bill.ifEmpty { "0" }} $currency, tip ${tip.ifEmpty { "0" }}%: tip ${money(result.tipAmount)}, " +
            "total ${money(result.total)} $currency. " +
            "Split between ${parsePeople(people)}: ${money(result.totalPerPerson)} $currency each."
        usableRates?.let { rates ->
            fun other(value: Double) =
                formatAmount(convert(value, currency, convertTo, rates), formatOf(convertTo, currencies))
            text += " In $convertTo: total ${other(result.total)}, ${other(result.totalPerPerson)} each (rates of ${rates.date})."
        }
        return text
    }
}
