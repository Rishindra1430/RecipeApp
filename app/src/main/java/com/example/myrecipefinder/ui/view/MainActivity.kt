package com.example.myrecipefinder.ui.view

import android.content.Context
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.core.widget.addTextChangedListener
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myrecipefinder.R
import com.example.myrecipefinder.ui.viewmodel.RecipeViewModel

class MainActivity : AppCompatActivity() {

    private val viewModel: RecipeViewModel by viewModels()
    private lateinit var recipeAdapter: RecipeAdapter
    private lateinit var ingredientInput: AutoCompleteTextView
    private lateinit var recipesRecyclerView: RecyclerView
    private lateinit var emptyStateTextView: TextView
    private lateinit var progressBar: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Initialize views once
        ingredientInput = findViewById(R.id.ingredientInput)
        val searchButton = findViewById<Button>(R.id.searchButton)
        progressBar = findViewById(R.id.progressBar)
        recipesRecyclerView = findViewById(R.id.recipesRecyclerView)
        emptyStateTextView = findViewById(R.id.emptyStateTextView)

        setupCategoryChips()
        setupRecyclerView()
        setupSuggestionAdapter()

        ingredientInput.setOnItemClickListener { parent, _, position, _ ->
            val selectedSuggestion = parent.getItemAtPosition(position) as String
            ingredientInput.setText(selectedSuggestion)
            hideKeyboard()
        }

        searchButton.setOnClickListener {
            val query = ingredientInput.text.toString()
            if (query.isNotBlank()) {
                performSearch(query)
            }
        }

        observeViewModel()
    }

    private fun setupCategoryChips() {
        val chips = mapOf(
            R.id.chipChicken to "Chicken",
            R.id.chipSalmon to "Salmon",
            R.id.chipBeef to "Beef",
            R.id.chipPasta to "Pasta",
            R.id.chipSalad to "Salad"
        )

        chips.forEach { (chipId, query) ->
            findViewById<TextView>(chipId).setOnClickListener {
                performSearch(query)
            }
        }
    }

    private fun performSearch(query: String) {
        ingredientInput.setText(query)
        viewModel.searchRecipes(query)
        hideKeyboard()
    }

    private fun setupRecyclerView() {
        recipeAdapter = RecipeAdapter()
        recipesRecyclerView.adapter = recipeAdapter
        recipesRecyclerView.layoutManager = GridLayoutManager(this, 2)
    }

    private fun setupSuggestionAdapter() {
        val suggestionAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, mutableListOf<String>())
        ingredientInput.setAdapter(suggestionAdapter)

        ingredientInput.addTextChangedListener { text ->
            viewModel.fetchSuggestions(text.toString())
        }

        viewModel.suggestions.observe(this) { suggestions ->
            suggestionAdapter.clear()
            suggestionAdapter.addAll(suggestions)
            suggestionAdapter.notifyDataSetChanged()
        }
    }

    private fun hideKeyboard() {
        val view = this.currentFocus
        if (view != null) {
            val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.hideSoftInputFromWindow(view.windowToken, 0)
        }
    }

    private fun observeViewModel() {
        viewModel.recipes.observe(this) { recipes ->
            recipeAdapter.submitList(recipes)
        }

        viewModel.isLoading.observe(this) { isLoading ->
            if (isLoading) {
                progressBar.visibility = View.VISIBLE
                emptyStateTextView.visibility = View.GONE
                recipesRecyclerView.visibility = View.GONE
            } else {
                progressBar.visibility = View.GONE
                if (recipeAdapter.currentList.isEmpty()) {
                    emptyStateTextView.visibility = View.VISIBLE
                    recipesRecyclerView.visibility = View.GONE
                } else {
                    emptyStateTextView.visibility = View.GONE
                    recipesRecyclerView.visibility = View.VISIBLE
                }
            }
        }

        viewModel.error.observe(this) { error ->
            if (error.isNotEmpty()) {
                Toast.makeText(this, error, Toast.LENGTH_LONG).show()
            }
        }
    }
}