package io.github.t605.tipcalculator

import java.io.File
import java.io.IOException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

// Uses the website's own sample answers in test-data/.
class RatesTest {
    private fun sample(name: String) = File("../../test-data/$name").readText()
    private val codes = BUILT_IN_CURRENCIES.map { it.code }

    private class MemoryStore(var text: String? = null) : RatesStore {
        override fun read() = text
        override fun write(text: String) {
            this.text = text
        }
    }

    private val online = Fetcher { url -> sample(if (url.startsWith(API_URL)) "api-rates.json" else "frankfurter-rates.json") }
    private val apiDown = Fetcher { url -> if (url.startsWith(API_URL)) throw IOException() else sample("frankfurter-rates.json") }
    private val offline = Fetcher { throw IOException() }

    @Test fun currencyListKeepsBuiltInOrderThenNewOnes() {
        val list = parseCurrencyList(sample("api-currencies.json"))!!
        assertEquals(codes + "SEK", list.map { it.code })
        assertNull(parseCurrencyList("{\"items\":[]}"))
        assertNull(parseCurrencyList("not json"))
    }

    @Test fun apiFirstThenFrankfurter() {
        val fromApi = loadRates(online, MemoryStore(), "2026-12-14", codes)
        assertEquals(RatesStatus.READY, fromApi.status)
        assertEquals(SOURCE_API, fromApi.rates!!.source)
        assertEquals(3.2, rateBetween("USD", "ILS", fromApi.rates!!), 1e-9)
        val direct = loadRates(apiDown, MemoryStore(), "2026-12-14", codes)
        assertEquals(SOURCE_FRANKFURTER, direct.rates!!.source)
        assertEquals("3.2000", formatRate(rateBetween("USD", "ILS", direct.rates!!), formatOf("ILS", BUILT_IN_CURRENCIES)))
    }

    @Test fun savedCopyTodayOfflineAndNothing() {
        val store = MemoryStore()
        loadRates(online, store, "2026-12-14", codes)
        assertEquals(RatesStatus.READY, loadRates(offline, store, "2026-12-14", codes).status)
        assertEquals(RatesStatus.SAVED, loadRates(offline, store, "2026-12-15", codes).status)
        assertEquals(RatesStatus.ERROR, loadRates(offline, MemoryStore(), "2026-12-14", codes).status)
        assertEquals(RatesStatus.ERROR, loadRates(offline, MemoryStore("broken"), "2026-12-14", codes).status)
    }
}
