package com.example.coursework_23.domain

import com.example.coursework_23.data.remote.dto.ExternalMealDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DomainLogicTest {

    @Test
    fun `order status transitions follow linear delivery lifecycle`() {
        assertEquals(OrderStatus.PREPARING, OrderStatus.NEW.nextActiveStatus())
        assertEquals(OrderStatus.DELIVERING, OrderStatus.PREPARING.nextActiveStatus())
        assertEquals(OrderStatus.DELIVERED, OrderStatus.DELIVERING.nextActiveStatus())
        assertNull(OrderStatus.DELIVERED.nextActiveStatus())
        assertNull(OrderStatus.CANCELLED.nextActiveStatus())
    }

    @Test
    fun `only NEW and PREPARING orders can be cancelled`() {
        assertTrue(OrderStatus.NEW.canBeCancelled())
        assertTrue(OrderStatus.PREPARING.canBeCancelled())
        assertFalse(OrderStatus.DELIVERING.canBeCancelled())
        assertFalse(OrderStatus.DELIVERED.canBeCancelled())
        assertFalse(OrderStatus.CANCELLED.canBeCancelled())
    }

    @Test
    fun `meal mapper maps external DTO into valid local DishEntity`() {
        val dto = ExternalMealDto(
            idMeal = "52772",
            strMeal = "Teriyaki Chicken Casserole",
            strCategory = "Chicken",
            strArea = "Japanese",
            strInstructions = "Preheat oven to 350 degrees F. Mix soy sauce and mirin.",
            strMealThumb = "https://www.themealdb.com/images/media/meals/wvpsxx1468256321.jpg"
        )
        val entity = MealMapper.toLocalDish(dto, nowMs = 1700000000000L)
        assertEquals("Teriyaki Chicken Casserole", entity.name)
        assertEquals("Гарячі страви", entity.category)
        assertTrue(entity.isExternalImport)
        assertTrue(entity.priceUah in 185.0..400.0)
        assertTrue(entity.weightGrams >= 280)
        assertTrue(entity.prepTimeMin >= 18)
    }
}
