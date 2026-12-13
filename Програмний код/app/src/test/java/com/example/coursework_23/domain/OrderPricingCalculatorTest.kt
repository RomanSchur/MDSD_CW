package com.example.coursework_23.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OrderPricingCalculatorTest {

    @Test
    fun `empty cart returns zero totals`() {
        val result = OrderPricingCalculator.calculate(emptyList(), "SMAK10")
        assertEquals(0.0, result.subtotalUah, 0.001)
        assertEquals(0.0, result.discountUah, 0.001)
        assertEquals(0.0, result.deliveryFeeUah, 0.001)
        assertEquals(0.0, result.totalUah, 0.001)
        assertEquals(0, result.estimatedMinutes)
    }

    @Test
    fun `standard delivery fee applies below 500 UAH`() {
        val items = listOf(
            PricingLineItem(unitPriceUah = 245.0, quantity = 1, prepTimeMin = 22)
        )
        val result = OrderPricingCalculator.calculate(items, null)
        assertEquals(245.0, result.subtotalUah, 0.001)
        assertEquals(0.0, result.discountUah, 0.001)
        assertEquals(65.0, result.deliveryFeeUah, 0.001)
        assertEquals(310.0, result.totalUah, 0.001)
        assertEquals(40, result.estimatedMinutes)
        assertEquals(255.0, result.freeDeliveryRemainingUah, 0.001)
    }

    @Test
    fun `free delivery threshold applies at 500 UAH or more`() {
        val items = listOf(
            PricingLineItem(unitPriceUah = 260.0, quantity = 2, prepTimeMin = 20)
        )
        val result = OrderPricingCalculator.calculate(items, null)
        assertEquals(520.0, result.subtotalUah, 0.001)
        assertEquals(0.0, result.deliveryFeeUah, 0.001)
        assertEquals(520.0, result.totalUah, 0.001)
        assertEquals(0.0, result.freeDeliveryRemainingUah, 0.001)
    }

    @Test
    fun `promo SMAK10 applies 10 percent discount`() {
        val items = listOf(
            PricingLineItem(unitPriceUah = 200.0, quantity = 2, prepTimeMin = 15)
        )
        val result = OrderPricingCalculator.calculate(items, " smak10 ")
        assertEquals(400.0, result.subtotalUah, 0.001)
        assertEquals(40.0, result.discountUah, 0.001)
        assertEquals(65.0, result.deliveryFeeUah, 0.001)
        assertEquals(425.0, result.totalUah, 0.001)
        assertEquals("SMAK10", result.appliedPromoCode)
    }

    @Test
    fun `promo FREE50 waives delivery fee below threshold`() {
        val items = listOf(
            PricingLineItem(unitPriceUah = 195.0, quantity = 1, prepTimeMin = 12)
        )
        val result = OrderPricingCalculator.calculate(items, "FREE50")
        assertEquals(0.0, result.deliveryFeeUah, 0.001)
        assertEquals(195.0, result.totalUah, 0.001)
        assertEquals("FREE50", result.appliedPromoCode)
    }

    @Test
    fun `promo WELCOME15 requires minimum 300 UAH subtotal`() {
        val smallOrder = OrderPricingCalculator.calculate(
            listOf(PricingLineItem(unitPriceUah = 200.0, quantity = 1, prepTimeMin = 15)),
            "WELCOME15"
        )
        assertEquals(0.0, smallOrder.discountUah, 0.001)

        val largeOrder = OrderPricingCalculator.calculate(
            listOf(PricingLineItem(unitPriceUah = 400.0, quantity = 1, prepTimeMin = 15)),
            "WELCOME15"
        )
        assertEquals(60.0, largeOrder.discountUah, 0.001)
    }

    @Test
    fun `unknown promo code is rejected gracefully`() {
        val validation = OrderPricingCalculator.validatePromoCode("INVALID99")
        assertFalse(validation.isValid)
        assertNull(validation.normalizedCode)

        val valid = OrderPricingCalculator.validatePromoCode("SMAK10")
        assertTrue(valid.isValid)
        assertEquals("SMAK10", valid.normalizedCode)
    }
}
