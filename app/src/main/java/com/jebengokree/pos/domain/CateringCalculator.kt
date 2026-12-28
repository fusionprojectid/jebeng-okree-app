package com.jebengokree.pos.domain

enum class CateringServiceType {
    PICKUP,   // Ambil sendiri
    DELIVERY  // Diantar
}

data class CateringCalculationResult(
    val subtotal: Long,
    val discount: Long,
    val shippingFee: Long,
    val totalAmount: Long,
    val downPayment: Long,
    val additionalPayments: Long,
    val remainingAmount: Long
)

object CateringCalculator {
    fun calculate(
        subtotal: Long,
        discount: Long,
        serviceType: CateringServiceType,
        manualShippingFee: Long,
        deliveryAddress: String,
        downPayment: Long,
        additionalPayments: Long = 0L
    ): CateringCalculationResult {
        require(subtotal >= 0L) { "Subtotal tidak boleh negatif" }
        require(discount >= 0L) { "Diskon tidak boleh negatif" }
        require(downPayment >= 0L) { "DP tidak boleh negatif" }
        require(additionalPayments >= 0L) { "Pembayaran lanjutan tidak boleh negatif" }

        val effectiveShipping = when (serviceType) {
            CateringServiceType.PICKUP -> 0L
            CateringServiceType.DELIVERY -> {
                require(deliveryAddress.isNotBlank()) { "Alamat pengiriman wajib diisi untuk layanan Diantar" }
                require(manualShippingFee >= 0L) { "Ongkos kirim tidak boleh negatif" }
                manualShippingFee
            }
        }

        val total = (subtotal - discount + effectiveShipping).coerceAtLeast(0L)
        val remaining = (total - downPayment - additionalPayments).coerceAtLeast(0L)

        return CateringCalculationResult(
            subtotal = subtotal,
            discount = discount,
            shippingFee = effectiveShipping,
            totalAmount = total,
            downPayment = downPayment,
            additionalPayments = additionalPayments,
            remainingAmount = remaining
        )
    }
}
