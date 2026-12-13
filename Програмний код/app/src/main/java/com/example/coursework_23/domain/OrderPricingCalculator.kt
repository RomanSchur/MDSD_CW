package com.example.coursework_23.domain

import kotlin.math.max
import kotlin.math.roundToInt

data class PricingLineItem(
    val unitPriceUah: Double,
    val quantity: Int,
    val prepTimeMin: Int
)

data class PromoValidationResult(
    val normalizedCode: String?,
    val isValid: Boolean,
    val descriptionUk: String
)

data class OrderPricingBreakdown(
    val subtotalUah: Double,
    val discountUah: Double,
    val deliveryFeeUah: Double,
    val totalUah: Double,
    val estimatedMinutes: Int,
    val appliedPromoCode: String?,
    val freeDeliveryRemainingUah: Double
)

object OrderPricingCalculator {
    const val STANDARD_DELIVERY_FEE_UAH = 65.0
    const val FREE_DELIVERY_THRESHOLD_UAH = 500.0
    const val BASE_COURIER_MINUTES = 18

    fun validatePromoCode(rawCode: String?): PromoValidationResult {
        val code = rawCode?.trim()?.uppercase().orEmpty()
        if (code.isEmpty()) {
            return PromoValidationResult(null, true, "Промокод не застосовано")
        }
        return when (code) {
            "SMAK10" -> PromoValidationResult(code, true, "Знижка 10% на суму страв")
            "WELCOME15" -> PromoValidationResult(code, true, "Знижка 15% на замовлення від 300 грн")
            "FREE50" -> PromoValidationResult(code, true, "Безкоштовна доставка незалежно від суми")
            else -> PromoValidationResult(null, false, "Невідомий промокод")
        }
    }

    fun calculate(items: List<PricingLineItem>, rawPromoCode: String?): OrderPricingBreakdown {
        if (items.isEmpty()) {
            return OrderPricingBreakdown(
                subtotalUah = 0.0,
                discountUah = 0.0,
                deliveryFeeUah = 0.0,
                totalUah = 0.0,
                estimatedMinutes = 0,
                appliedPromoCode = null,
                freeDeliveryRemainingUah = FREE_DELIVERY_THRESHOLD_UAH
            )
        }

        val subtotal = round2(items.sumOf { it.unitPriceUah * it.quantity.coerceAtLeast(0) })
        val promo = validatePromoCode(rawPromoCode)
        val normalizedPromo = if (promo.isValid) promo.normalizedCode else null

        val discount = when (normalizedPromo) {
            "SMAK10" -> round2(subtotal * 0.10)
            "WELCOME15" -> if (subtotal >= 300.0) round2(subtotal * 0.15) else 0.0
            else -> 0.0
        }

        val freeByThreshold = subtotal >= FREE_DELIVERY_THRESHOLD_UAH
        val freeByPromo = normalizedPromo == "FREE50"
        val deliveryFee = if (freeByThreshold || freeByPromo) 0.0 else STANDARD_DELIVERY_FEE_UAH

        val total = round2(max(0.0, subtotal - discount) + deliveryFee)
        val maxPrep = items.maxOfOrNull { it.prepTimeMin } ?: 15
        val extraPackingMin = (items.sumOf { it.quantity } / 3) * 4
        val estimatedMinutes = maxPrep + BASE_COURIER_MINUTES + extraPackingMin
        val remainingForFree = round2(max(0.0, FREE_DELIVERY_THRESHOLD_UAH - subtotal))

        return OrderPricingBreakdown(
            subtotalUah = subtotal,
            discountUah = discount,
            deliveryFeeUah = deliveryFee,
            totalUah = total,
            estimatedMinutes = estimatedMinutes,
            appliedPromoCode = normalizedPromo,
            freeDeliveryRemainingUah = remainingForFree
        )
    }

    private fun round2(value: Double): Double = (value * 100.0).roundToInt() / 100.0
}
