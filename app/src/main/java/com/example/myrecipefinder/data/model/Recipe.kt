package com.example.myrecipefinder.data.model
import kotlinx.serialization.Serializable

@Serializable
data class MealDBResponse(
    val meals: List<Recipe>?
)

@Serializable
data class Recipe(
    val strMeal: String,
    val strMealThumb: String, // Make this nullable
    val idMeal: String?        // Make this nullable
)