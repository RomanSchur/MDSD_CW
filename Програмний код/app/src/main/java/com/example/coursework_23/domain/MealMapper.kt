package com.example.coursework_23.domain

import com.example.coursework_23.data.local.entity.DishEntity
import com.example.coursework_23.data.remote.dto.ExternalMealDto
import kotlin.math.abs

object MealMapper {

    fun mapCategoryToUk(externalCategory: String?): String = when (externalCategory?.trim()?.lowercase()) {
        "pasta" -> "Паста"
        "seafood" -> "Морепродукти"
        "dessert" -> "Десерти"
        "vegetarian", "vegan" -> "Салати"
        "chicken", "beef", "pork" -> "Гарячі страви"
        else -> "Авторські страви"
    }

    fun toLocalDish(meal: ExternalMealDto, nowMs: Long = System.currentTimeMillis()): DishEntity {
        val seed = abs((meal.idMeal ?: meal.strMeal).hashCode())
        val priceUah = 185.0 + (seed % 14) * 15.0
        val weightGrams = 280 + (seed % 7) * 35
        val prepTimeMin = 18 + (seed % 5) * 4
        val calories = 420 + (seed % 8) * 55
        val areaLabel = meal.strArea?.takeIf { it.isNotBlank() } ?: "Міжнародна кухня"
        val cleanDescription = meal.strInstructions
            ?.replace("\r\n", " ")
            ?.replace("\n", " ")
            ?.trim()
            ?.take(140)
            ?.let { if (it.length == 140) "$it..." else it }
            ?: "Авторська страва від шеф-кухаря, імпортована з міжнародного каталогу рецептів."

        return DishEntity(
            name = meal.strMeal.trim(),
            category = mapCategoryToUk(meal.strCategory),
            restaurantName = "Шеф-кухня — $areaLabel",
            description = cleanDescription,
            priceUah = priceUah,
            weightGrams = weightGrams,
            prepTimeMin = prepTimeMin,
            calories = calories,
            isFavorite = false,
            isExternalImport = true,
            updatedAt = nowMs
        )
    }
}
