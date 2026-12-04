package com.pp.food.app.domain.recipe

data class RecipeStep(
    val id: Long,
    val recipeId: Long,
    val position: Int,
    val text: String,
)
