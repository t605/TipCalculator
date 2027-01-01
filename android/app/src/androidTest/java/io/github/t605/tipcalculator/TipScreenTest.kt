package io.github.t605.tipcalculator

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import java.io.IOException
import org.junit.Rule
import org.junit.Test

// Runs the real screen on an emulator or phone, with fixed answers instead of the network.
class TipScreenTest {
    @get:Rule
    val compose = createComposeRule()

    private val rates = """{"base":"USD","rates":[
        {"quote":"CHF","rate":0.744,"date":"2026-12-14"},{"quote":"CZK","rate":20,"date":"2026-12-14"},
        {"quote":"EUR","rate":0.8,"date":"2026-12-14"},{"quote":"GBP","rate":0.64,"date":"2026-12-14"},
        {"quote":"HUF","rate":320,"date":"2026-12-14"},{"quote":"ILS","rate":3.2,"date":"2026-12-14"},
        {"quote":"PLN","rate":3.6,"date":"2026-12-14"}]}"""

    private var online = true
    private var shares = 0

    private fun start() {
        val fetcher = Fetcher { url ->
            if (online && url.contains("/rates?base=USD")) rates else throw IOException()
        }
        val store = object : RatesStore {
            var text: String? = null
            override fun read() = text
            override fun write(text: String) {
                this.text = text
            }
        }
        val viewModel = TipViewModel(fetcher, store, { "2026-12-14" })
        compose.setContent { TipTheme { TipScreen(viewModel, "9.9.9", onShare = { shares++ }) } }
    }

    private fun node(tag: String) = compose.onNodeWithTag(tag)
    private fun type(tag: String, text: String) = node(tag).performScrollTo().performTextInput(text)
    private fun tap(tag: String) = node(tag).performScrollTo().performClick()
    private fun shows(tag: String, text: String) = node(tag).performScrollTo().assertTextEquals(text)
    private fun isGone(tag: String) = node(tag).assertDoesNotExist()

    private fun waitForText(tag: String, part: String) = compose.waitUntil(5000) {
        compose.onAllNodes(hasTestTag(tag) and hasText(part, substring = true)).fetchSemanticsNodes().isNotEmpty()
    }

    @Test fun startsEmptyWithSplitClosed() {
        start()
        shows("tip-amount", "0.00")
        shows("total", "0.00")
        shows("currency-select", "USD ▾")
        shows("convert-select", "No conversion ▾")
        shows("app-version", "Version 9.9.9")
        isGone("split-body")
    }

    @Test fun tipSplitRoundingAndClear() {
        start()
        type("bill-input", "321.00")
        type("tip-input", "10")
        shows("tip-amount", "32.10")
        shows("total", "353.10")
        tap("split-toggle")
        type("people-input", "2")
        shows("total-per-person", "176.55")
        tap("clear-button")
        shows("total", "0.00")
        isGone("split-body")

        type("bill-input", "10")
        tap("split-toggle")
        type("people-input", "3")
        shows("split-rounding-note", "Rounded: 1 person pays 3.34 USD")
    }

    @Test fun outOfRangeShowsErrorsAndDashes() {
        start()
        type("bill-input", "100")
        type("tip-input", "101")
        shows("tip-error", "Tip must be from 0 to 100%")
        shows("total", NO_VALUE)
        tap("split-toggle")
        type("people-input", "6")
        shows("people-error", "Number of people must be from 1 to 5")
    }

    @Test fun convertsToShekels() {
        start()
        type("bill-input", "321.00")
        type("tip-input", "10")
        tap("convert-select")
        node("convert-select-option-ILS").performClick()
        waitForText("rates-note", "Frankfurter")
        shows("converted-total", "1,129.92")
        shows("rates-note", "1 USD = 3.2000 ILS · rates of 2026-12-14 (Frankfurter via Tip Calculator API)")
    }

    @Test fun offlineShowsTryAgain() {
        online = false
        start()
        tap("convert-select")
        node("convert-select-option-ILS").performClick()
        waitForText("rates-note", "unavailable")
        shows("rates-note", "Exchange rates are unavailable. Check the internet connection.")
        node("rates-retry").performScrollTo().assertIsDisplayed()
        online = true
        tap("rates-retry")
        waitForText("rates-note", "Frankfurter")
        isGone("rates-retry")
    }

    @Test fun shareButtonIsWired() {
        start()
        tap("share-button")
        compose.waitForIdle()
        org.junit.Assert.assertEquals(1, shares)
    }
}
