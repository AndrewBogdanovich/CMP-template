package com.pp.food.app.data.recipe

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class RecipesCatalogSeedTest {
    @Test
    fun catalogParsesExpectedVolumeAndCategories() {
        val catalog = RecipesCatalogSeed.catalog()
        assertEquals(RecipesCatalogSeed.VERSION, catalog.version)
        assertTrue(catalog.recipes.size >= 100, "expected ~120 recipes, got ${catalog.recipes.size}")
        assertTrue(catalog.recipes.all { it.sourceKey.isNotBlank() })
        assertTrue(catalog.recipes.all { it.ingredients.isNotEmpty() })
        assertTrue(catalog.recipes.all { it.steps.isNotEmpty() })
        val categories = catalog.recipes.map { it.category }.toSet()
        assertTrue(categories.contains("завтраки"))
        assertEquals(catalog.recipes.size, catalog.recipes.map { it.sourceKey }.toSet().size)
    }
}
