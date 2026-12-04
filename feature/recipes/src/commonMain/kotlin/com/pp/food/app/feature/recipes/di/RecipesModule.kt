package com.pp.food.app.feature.recipes.di

import com.pp.food.app.feature.recipes.presentation.detail.RecipeDetailStoreFactory
import com.pp.food.app.feature.recipes.presentation.detail.RecipeDetailViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val recipesModule = module {
    factoryOf(::RecipeDetailStoreFactory)
    viewModel { (recipeId: Long) ->
        RecipeDetailViewModel(
            recipeDetailStoreFactory = get(),
            recipeId = recipeId,
        )
    }
}
