package com.pp.food.app.domain.recipe

import kotlinx.coroutines.flow.Flow

interface RecipeRepository {
    suspend fun ensureSeeded()

    /** null category = all recipes. Order: category ASC, title ASC. */
    fun observeRecipes(category: String?): Flow<List<Recipe>>

    fun observeCategories(): Flow<List<String>>

    suspend fun getDetail(id: Long): RecipeDetail?
}

sealed class RecipeRepositoryException(message: String, cause: Throwable? = null) :
    Exception(message, cause) {
    class SeedFailed(message: String, cause: Throwable? = null) :
        RecipeRepositoryException(message, cause)
}
