package com.pp.food.app.domain.recipe

data class Recipe(
    val id: Long,
    val sourceKey: String,
    val title: String,
    val category: String,
    val nutrition: RecipeNutrition,
    val sourcePage: Int?,
)
