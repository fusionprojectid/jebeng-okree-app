package com.jebengokree.pos

import com.jebengokree.pos.domain.PaymentAndShiftCalculator
import com.jebengokree.pos.domain.PaymentSplitItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class Phase5PaymentAndShiftTest {

    @Test
    fun splitPayment_calculatesRemainingAndChange() {
        val result = PaymentAndShiftCalculator.evaluatePayments(
            totalBill = 150_000L,
            payments = listOf(
                PaymentSplitItem(method = "QRIS", isCash = false, amount = 50_000L),
                PaymentSplitItem(method = "TUNAI", isCash = true, amount = 100_000L, cashReceived = 120_000L)
            )
        )
        assertTrue(result.isFullyPaid)
        assertEquals(0L, result.remainingBill)
        assertEquals(20_000L, result.cashChange)
    }

    @Test
    fun partialPayment_keepsRemainingBill() {
        val result = PaymentAndShiftCalculator.evaluatePayments(
            totalBill = 200_000L,
            payments = listOf(PaymentSplitItem(method = "TRANSFER", isCash = false, amount = 75_000L))
        )
        assertFalse(result.isFullyPaid)
        assertEquals(125_000L, result.remainingBill)
    }

    @Test
    fun closeShift_excludesNonCashFromExpectedDrawerCash() {
        val summary = PaymentAndShiftCalculator.closeShift(
            openingCash = 200_000L,
            cashSales = 350_000L,
            nonCashSales = 500_000L,
            cashExpenses = 50_000L,
            actualDrawerCash = 495_000L
        )
        assertEquals(500_000L, summary.expectedDrawerCash)
        assertEquals(-5_000L, summary.difference)
    }
}
