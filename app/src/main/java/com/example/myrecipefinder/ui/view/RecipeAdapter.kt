package com.example.myrecipefinder.ui.view

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.myrecipefinder.R
import com.example.myrecipefinder.data.model.Recipe

class RecipeAdapter : ListAdapter<Recipe, RecipeAdapter.RecipeViewHolder>(RecipeDiffCallback()) {

    /**
     * Creates a new view holder when the RecyclerView needs one.
     */
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecipeViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_recipe_card, parent, false)
        return RecipeViewHolder(view)
    }

    /**
     * Binds the recipe data to the views in a specific view holder.
     */
    override fun onBindViewHolder(holder: RecipeViewHolder, position: Int) {
        val recipe = getItem(position)
        holder.bind(recipe)
    }

    /**
     * Holds the views for a single recipe card.
     */
    class RecipeViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val nameTextView: TextView = itemView.findViewById(R.id.recipeNameTextView)
        private val imageView: ImageView = itemView.findViewById(R.id.recipeImageView)

        fun bind(recipe: Recipe) {
            nameTextView.text = recipe.strMeal

            // Use Glide to load the image from the URL into the ImageView
            Glide.with(itemView.context)
                .load(recipe.strMealThumb)
                .placeholder(R.drawable.ic_launcher_background) // Optional: A placeholder image
                .error(R.drawable.ic_launcher_foreground) // Optional: An image to show on error
                .into(imageView)
        }
    }
}

/**
 * Helper class for RecyclerView to calculate the difference between two lists
 * and perform efficient updates.
 */
    class RecipeDiffCallback : DiffUtil.ItemCallback<Recipe>() {
    override fun areItemsTheSame(oldItem: Recipe, newItem: Recipe): Boolean {
        return oldItem.idMeal == newItem.idMeal
    }

    override fun areContentsTheSame(oldItem: Recipe, newItem: Recipe): Boolean {
        return oldItem == newItem
    }
}