package com.example.myrecipefinder.ui.viewmodel

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myrecipefinder.data.model.Recipe
import com.example.myrecipefinder.data.repository.RecipeRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class RecipeViewModel : ViewModel() {

    private val repository = RecipeRepository()

    private val _recipes = MutableLiveData<List<Recipe>>()
    private val _isLoading = MutableLiveData<Boolean>()
    private val _error = MutableLiveData<String>()
    private val _suggestions = MutableLiveData<List<String>>()

    val recipes: LiveData<List<Recipe>> = _recipes
    val isLoading: LiveData<Boolean> = _isLoading
    val error: LiveData<String> = _error
    val suggestions: LiveData<List<String>> = _suggestions

    private var suggestionJob: Job? = null

    fun searchRecipes(query: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val response = repository.searchRecipes(query)
                _recipes.value = response.meals ?: emptyList()
            } catch (e: Exception) {
                Log.e("RecipeViewModel", "API Call Failed: ${e.message}")
                _error.value = "Failed to fetch recipes: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun fetchSuggestions(query: String) {
        suggestionJob?.cancel()

        if (query.length < 2) {
            _suggestions.value = emptyList()
            return
        }

        suggestionJob = viewModelScope.launch {
            delay(300)
            try {
                val response = repository.getSuggestions(query)
                val suggestionNames = response.meals?.map { it.strMeal } ?: emptyList()

                // --- DEBUG LOG ADDED HERE ---
                Log.d("ViewModelDebug", "Suggestions received from API: $suggestionNames")

                _suggestions.value = suggestionNames
            } catch (e: Exception) {
                Log.e("RecipeViewModel", "Suggestion fetch failed: ${e.message}")
            }
        }
    }
}