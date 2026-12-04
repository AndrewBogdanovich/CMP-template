package com.pp.food.app.feature.home.presentation

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pp.food.app.domain.recipe.Recipe
import com.pp.food.app.domain.recipe.RecipeNutrition
import com.pp.food.app.ui.components.FoodCard
import com.pp.food.app.ui.components.FoodEmptyState
import com.pp.food.app.ui.components.FoodErrorState
import com.pp.food.app.ui.components.FoodLoadingState
import com.pp.food.app.ui.components.FoodScaffold
import com.pp.food.app.ui.components.FoodTopAppBar
import com.pp.food.app.ui.components.MetaChip
import com.pp.food.app.ui.components.NutritionPill
import com.pp.food.app.ui.components.rememberFoodAppBarScrollBehavior
import com.pp.food.app.ui.theme.FoodTheme
import com.pp.food.app.ui.theme.FoodTypography
import kotlinx.coroutines.flow.collectLatest
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onOpenRecipe: (Long) -> Unit,
    viewModel: HomeViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val spacing = FoodTheme.spacing
    val colors = FoodTheme.colors
    val scrollBehavior = rememberFoodAppBarScrollBehavior()

    LaunchedEffect(viewModel) {
        viewModel.labels.collectLatest { label ->
            when (label) {
                is HomeStore.Label.OpenRecipe -> onOpenRecipe(label.recipeId)
                HomeStore.Label.OpenAddressList,
                HomeStore.Label.OpenCatalog,
                -> Unit
            }
        }
    }

    FoodScaffold(
        nestedScrollConnection = scrollBehavior.nestedScrollConnection,
        topBar = {
            FoodTopAppBar(
                title = "Рецепты",
                scrollBehavior = scrollBehavior,
            )
        },
    ) { innerPadding ->
        when {
            state.recipesLoading && state.recipes.isEmpty() -> {
                FoodLoadingState(modifier = Modifier.padding(innerPadding))
            }
            state.recipesError != null && state.recipes.isEmpty() -> {
                FoodErrorState(
                    message = state.recipesError.orEmpty(),
                    onRetry = { viewModel.onIntent(HomeStore.Intent.RetrySeed) },
                    modifier = Modifier.padding(innerPadding),
                )
            }
            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentPadding = PaddingValues(
                        start = spacing.lg,
                        end = spacing.lg,
                        top = spacing.md,
                        bottom = spacing.xl,
                    ),
                    verticalArrangement = Arrangement.spacedBy(spacing.md),
                ) {
                    item {
                        CategoryChipsRow(
                            categories = state.categories,
                            selectedCategory = state.selectedCategory,
                            onSelect = { category ->
                                viewModel.onIntent(HomeStore.Intent.SelectCategory(category))
                            },
                        )
                    }
                    when {
                        state.recipes.isEmpty() -> {
                            item {
                                FoodEmptyState(
                                    title = "Пока пусто",
                                    message = "В этой категории нет рецептов",
                                    icon = Icons.AutoMirrored.Outlined.MenuBook,
                                )
                            }
                        }
                        else -> {
                            items(state.recipes, key = { it.id }) { recipe ->
                                RecipeCard(
                                    recipe = recipe,
                                    onClick = {
                                        viewModel.onIntent(HomeStore.Intent.OpenRecipe(recipe.id))
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryChipsRow(
    categories: List<String>,
    selectedCategory: String?,
    onSelect: (String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = FoodTheme.spacing
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(spacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        MetaChip(
            text = "Все",
            selected = selectedCategory == null,
            onClick = { onSelect(null) },
            icon = Icons.Filled.Restaurant,
        )
        categories.forEach { category ->
            MetaChip(
                text = category,
                selected = selectedCategory == category,
                onClick = { onSelect(category) },
            )
        }
    }
}

@Composable
private fun RecipeCard(
    recipe: Recipe,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = FoodTheme.colors
    val spacing = FoodTheme.spacing
    FoodCard(
        modifier = modifier,
        accentColor = colors.tertiary,
        onClick = onClick,
    ) {
        Text(
            text = recipe.category.uppercase(),
            style = FoodTypography.labelMedium,
            color = colors.tertiary,
        )
        Text(
            text = recipe.title,
            style = FoodTypography.titleLarge,
            color = colors.onSurface,
            modifier = Modifier.padding(top = spacing.xs, bottom = spacing.sm),
        )
        NutritionPill(text = formatNutrition(recipe.nutrition))
    }
}

private fun formatNutrition(nutrition: RecipeNutrition): String {
    val kcal = formatNutritionValue(nutrition.kcal)
    val protein = formatNutritionValue(nutrition.protein)
    val fat = formatNutritionValue(nutrition.fat)
    val carbs = formatNutritionValue(nutrition.carbs)
    return "$kcal ккал · Б $protein · Ж $fat · У $carbs"
}

private fun formatNutritionValue(value: Double?): String {
    if (value == null) return "—"
    return if (value % 1.0 == 0.0) {
        value.toInt().toString()
    } else {
        value.toString()
    }
}
