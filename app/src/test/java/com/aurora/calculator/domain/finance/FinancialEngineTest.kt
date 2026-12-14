package com.aurora.calculator.domain.finance

import org.junit.Assert.assertEquals
import org.junit.Test

class FinancialEngineTest {
    @Test fun gstExclusiveAndInclusive() {
        val exclusive = FinancialEngine.gst(1000.0, 18.0, inclusive = false, interstate = false)
        assertEquals(180.0, exclusive.tax, 1e-8)
        assertEquals(180.0, exclusive.cgst + exclusive.sgst, 1e-8)
        val inclusive = FinancialEngine.gst(1180.0, 18.0, inclusive = true, interstate = true)
        assertEquals(1000.0, inclusive.baseAmount, 1e-8)
        assertEquals(180.0, inclusive.igst, 1e-8)
    }

    @Test fun zeroRateEmiAndDiscount() {
        assertEquals(1000.0, FinancialEngine.emi(12000.0, 0.0, 12).monthlyEmi, 1e-8)
        assertEquals(800.0, FinancialEngine.discount(1000.0, 20.0).finalPrice, 1e-8)
    }

    @Test fun tipSplitAndPercentageChange() {
        val (tip, perPerson) = FinancialEngine.tip(1000.0, 10.0, 2)
        assertEquals(100.0, tip, 1e-8)
        assertEquals(550.0, perPerson, 1e-8)
        assertEquals(25.0, FinancialEngine.percentageChange(100.0, 125.0), 1e-8)
        assertEquals(22.2222222222, FinancialEngine.percentageDifference(100.0, 125.0), 1e-8)
    }
}
