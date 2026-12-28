package com.jebengokree.pos.domain

data class PaymentSplitItem(
    val method: String,
    val isCash: Boolean,
    val amount: Long,
    val cashReceived: Long = amount
)

data class PaymentSummaryResult(
    val totalBill: Long,
    val totalPaid: Long,
    val remainingBill: Long,
    val cashChange: Long,
    val isFullyPaid: Boolean
)

data class CashShiftSummary(
    val openingCash: Long,
    val cashSales: Long,
    val nonCashSales: Long,
    val cashExpenses: Long,
    val expectedDrawerCash: Long,
    val actualDrawerCash: Long,
    val difference: Long
)

object PaymentAndShiftCalculator {
    fun evaluatePayments(totalBill: Long, payments: List<PaymentSplitItem>): PaymentSummaryResult {
        require(totalBill >= 0L) { "Total tagihan tidak boleh negatif" }
        var totalPaid = 0L
        var totalChange = 0L

        for (p in payments) {
            require(p.amount >= 0L) { "Nominal pembayaran tidak boleh negatif" }
            totalPaid += p.amount
            if (p.isCash && p.cashReceived > p.amount) {
                totalChange += (p.cashReceived - p.amount)
            }
        }

        val remaining = (totalBill - totalPaid).coerceAtLeast(0L)
        return PaymentSummaryResult(
            totalBill = totalBill,
            totalPaid = totalPaid,
            remainingBill = remaining,
            cashChange = totalChange,
            isFullyPaid = remaining == 0L && totalPaid >= totalBill
        )
    }

    fun closeShift(
        openingCash: Long,
        cashSales: Long,
        nonCashSales: Long,
        cashExpenses: Long,
        actualDrawerCash: Long
    ): CashShiftSummary {
        // Pembayaran non-tunai dipisahkan dari uang fisik di laci
        val expected = openingCash + cashSales - cashExpenses
        val diff = actualDrawerCash - expected
        return CashShiftSummary(
            openingCash = openingCash,
            cashSales = cashSales,
            nonCashSales = nonCashSales,
            cashExpenses = cashExpenses,
            expectedDrawerCash = expected,
            actualDrawerCash = actualDrawerCash,
            difference = diff
        )
    }
}
