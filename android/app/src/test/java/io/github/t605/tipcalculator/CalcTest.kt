package io.github.t605.tipcalculator

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

// The same cases as the website's src/calc.test.ts and money.test.ts, so both behave alike.
class CalcTest {
    private fun usd(value: Double) = formatAmount(value, formatOf("USD", BUILT_IN_CURRENCIES))
    private fun money(value: Double, code: String) = formatAmount(value, formatOf(code, BUILT_IN_CURRENCIES))

    @Test fun readsNumbers() {
        assertEquals(321.5, parseNumber("321,50"), 0.0)
        assertEquals(321.5, parseNumber("321.50"), 0.0)
        assertEquals(5.0, parseNumber("5."), 0.0)
        assertEquals(0.5, parseNumber(".5"), 0.0)
        for (bad in listOf("", ".", "abc", "-5")) assertEquals(0.0, parseNumber(bad), 0.0)
    }

    @Test fun cleansTyping() {
        assertEquals("12,34", sanitizeDecimal("1a2,3.4"))
        assertEquals("7", sanitizeDecimal("-7"))
    }

    @Test fun screenshotExample() {
        val r = calculate("321,00", "10", "2")!!
        assertEquals("32.10", usd(r.tipAmount))
        assertEquals("353.10", usd(r.total))
        assertEquals("16.05", usd(r.tipPerPerson))
        assertEquals("176.55", usd(r.totalPerPerson))
    }

    @Test fun emptyFieldsAndBoundaries() {
        assertEquals("0.00", usd(calculate("", "", "")!!.total))
        assertEquals(100.0, calculate("100", "", "")!!.totalPerPerson, 0.0)
        assertEquals(40.0, calculate("100", "100", "5")!!.totalPerPerson, 0.0)
    }

    @Test fun outOfRange() {
        assertNull(calculate("100", "100,01", "2"))
        assertNull(calculate("100", "10", "6"))
        assertNull(calculate("100", "10", "0"))
        assertEquals(TIP_ERROR, tipError("100.5"))
        assertEquals(PEOPLE_ERROR, peopleError("99"))
        assertNull(peopleError(""))
        assertNull(tipError("100"))
    }

    @Test fun splitRoundingNote() {
        assertEquals(SplitRounding(1, 3.34), splitRounding(10.0, 3, 2))
        assertEquals(SplitRounding(1, 6.66), splitRounding(20.0, 3, 2))
        assertEquals(SplitRounding(2, 2.51), splitRounding(10.02, 4, 2))
        assertEquals(SplitRounding(1, 334.0), splitRounding(1000.0, 3, 0))
        assertNull(splitRounding(10.0, 2, 2))
        assertNull(splitRounding(10.0, 1, 2))
    }

    @Test fun moneyPerCurrency() {
        assertEquals("1,234.50", money(1234.5, "USD"))
        assertEquals("1.234,50", money(1234.5, "EUR"))
        assertEquals("1 234,50", money(1234.5, "PLN"))
        assertEquals("1'234.50", money(1234.5, "CHF"))
        assertEquals("1 235", money(1234.6, "HUF"))
        assertEquals("1,234,567.89", money(1234567.89, "USD"))
        assertEquals("0.00", money(Double.NaN, "USD"))
        // 1.005 is stored as 1.00499..., so the website shows 1.00 and the app must too.
        assertEquals("1.00", money(1.005, "USD"))
    }
}
