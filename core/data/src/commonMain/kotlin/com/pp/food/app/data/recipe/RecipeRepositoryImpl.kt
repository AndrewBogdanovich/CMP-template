package com.pp.food.app.data.recipe

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.pp.food.app.data.db.AppDatabase
import com.pp.food.app.domain.DomainDispatchers
import com.pp.food.app.domain.recipe.Recipe
import com.pp.food.app.domain.recipe.RecipeDetail
import com.pp.food.app.domain.recipe.RecipeRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class RecipeRepositoryImpl(
    private val database: AppDatabase,
    private val dispatchers: DomainDispatchers,
    private val seeder: RecipeCatalogSeeder,
) : RecipeRepository {
    private val recipeQueries get() = database.recipeQueries
    private val ingredientQueries get() = database.recipeIngredientQueries
    private val stepQueries get() = database.recipeStepQueries

    override suspend fun ensureSeeded() {
        withContext(dispatchers.io) {
            seeder.ensureSeeded()
        }
    }

    override fun observeRecipes(category: String?): Flow<List<Recipe>> {
        val query = if (category == null) {
            recipeQueries.selectAllOrdered()
        } else {
            recipeQueries.selectByCategory(category)
        }
        return query
            .asFlow()
            .mapToList(dispatchers.io)
            .map { rows -> rows.map { it.toDomain() } }
    }

    override fun observeCategories(): Flow<List<String>> =
        recipeQueries.selectDistinctCategories()
            .asFlow()
            .mapToList(dispatchers.io)

    override suspend fun getDetail(id: Long): RecipeDetail? =
        withContext(dispatchers.io) {
            val recipe = recipeQueries.selectById(id).executeAsOneOrNull()?.toDomain()
                ?: return@withContext null
            val ingredients = ingredientQueries
                .selectByRecipeId(id)
                .executeAsList()
                .map { it.toDomain() }
            val steps = stepQueries
                .selectByRecipeId(id)
                .executeAsList()
                .map { it.toDomain() }
            RecipeDetail(
                recipe = recipe,
                ingredients = ingredients,
                steps = steps,
            )
        }
}
