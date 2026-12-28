package com.jebengokree.pos

import com.jebengokree.pos.domain.CateringCalculator
import com.jebengokree.pos.domain.CateringServiceType
import com.jebengokree.pos.util.Formatters
import org.junit.Assert.assertEquals
import org.junit.Test

class Phase4CateringMoneyTest {

    @Test
    fun deliveryOrder_matchesSpecExample() {
        val result = CateringCalculator.calculate(
            subtotal = 500_000L,
            discount = 25_000L,
            serviceType = CateringServiceType.DELIVERY,
            manualShippingFee = 20_000L,
            deliveryAddress = "Jl. Merdeka No. 10",
            downPayment = 200_000L,
            additionalPayments = 0L
        )

        assertEquals(20_000L, result.shippingFee)
        assertEquals(495_000L, result.totalAmount)
        assertEquals(295_000L, result.remainingAmount)
    }

    @Test
    fun pickupOrder_forcesZeroShippingAndAllowsEmptyAddress() {
        val result = CateringCalculator.calculate(
            subtotal = 300_000L,
            discount = 0L,
            serviceType = CateringServiceType.PICKUP,
            manualShippingFee = 50_000L,
            deliveryAddress = "",
            downPayment = 100_000L,
            additionalPayments = 50_000L
        )

        assertEquals(0L, result.shippingFee)
        assertEquals(300_000L, result.totalAmount)
        assertEquals(150_000L, result.remainingAmount)
        assertEquals("Rp 495.000", Formatters.formatRupiah(495_000L))
    }

    @Test(expected = IllegalArgumentException::class)
    fun deliveryOrder_requiresAddress() {
        CateringCalculator.calculate(
            subtotal = 100_000L,
            discount = 0L,
            serviceType = CateringServiceType.DELIVERY,
            manualShippingFee = 10_000L,
            deliveryAddress = "   ",
            downPayment = 0L
        )
    }
}
