package com.pp.food.app.domain.recipe

data class RecipeIngredient(
    val id: Long,
    val recipeId: Long,
    val position: Int,
    val text: String,
)
