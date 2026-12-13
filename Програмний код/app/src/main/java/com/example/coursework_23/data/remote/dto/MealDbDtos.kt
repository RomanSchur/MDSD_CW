package com.example.coursework_23.data.remote.dto

import com.google.gson.annotations.SerializedName

data class MealSearchResponse(
    @SerializedName("meals")
    val meals: List<ExternalMealDto>?
)

data class ExternalMealDto(
    @SerializedName("idMeal")
    val idMeal: String?,
    @SerializedName("strMeal")
    val strMeal: String,
    @SerializedName("strCategory")
    val strCategory: String?,
    @SerializedName("strArea")
    val strArea: String?,
    @SerializedName("strInstructions")
    val strInstructions: String?,
    @SerializedName("strMealThumb")
    val strMealThumb: String?
)
