package com.example.coursework_23.data.remote

import com.example.coursework_23.data.remote.dto.MealSearchResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface MealDbApiService {
    @GET("search.php")
    suspend fun searchMeals(@Query("s") query: String): MealSearchResponse

    @GET("filter.php")
    suspend fun filterByCategory(@Query("c") category: String): MealSearchResponse

    @GET("random.php")
    suspend fun getRandomMeal(): MealSearchResponse
}
