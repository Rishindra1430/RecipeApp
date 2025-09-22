package com.example.myrecipefinder.data.repository

import com.example.myrecipefinder.data.model.MealDBResponse
import com.example.myrecipefinder.network.ApiClient
import io.ktor.client.call.*
import io.ktor.client.request.*

class RecipeRepository {
    // This function should filter by INGREDIENT
    suspend fun searchRecipes(query: String): MealDBResponse {
        // Corrected: Changed back to filter.php?i=
        val url = "https://www.themealdb.com/api/json/v1/1/filter.php?i=$query"
        return ApiClient.client.get(url).body()
    }

    // This function correctly searches by NAME for suggestions
    suspend fun getSuggestions(query: String): MealDBResponse {
        val url = "https://www.themealdb.com/api/json/v1/1/search.php?s=$query"
        return ApiClient.client.get(url).body()
    }
}