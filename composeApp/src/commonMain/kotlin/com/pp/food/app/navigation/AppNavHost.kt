package com.pp.food.app.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.savedstate.read
import com.pp.food.app.domain.catalog.RetailPlaceSlug
import com.pp.food.app.feature.addresses.presentation.list.AddressListScreen
import com.pp.food.app.feature.addresses.presentation.picker.AddressPickerScreen
import com.pp.food.app.feature.catalog.presentation.home.CatalogHomeScreen
import com.pp.food.app.feature.catalog.presentation.store.StoreCatalogScreen
import com.pp.food.app.feature.home.presentation.HomeScreen
import com.pp.food.app.feature.recipes.presentation.detail.RecipeDetailScreen
import com.pp.food.app.feature.settings.presentation.SettingsScreen
import com.pp.food.app.ui.components.FoodNavItem
import com.pp.food.app.ui.components.FoodNavigationBar
import com.pp.food.app.ui.components.FoodScaffold
import com.pp.food.app.ui.theme.FoodTheme

private enum class RootTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
) {
    Home("Рецепты", Icons.Filled.Home, Icons.Outlined.Home),
    Catalog("Каталог", Icons.Filled.Storefront, Icons.Outlined.Storefront),
    Address("Адрес", Icons.Filled.Place, Icons.Outlined.Place),
    Settings("Настройки", Icons.Filled.Settings, Icons.Outlined.Settings),
}

object Routes {
    const val RECIPES = "recipes"
    const val RECIPE_DETAIL = "recipeDetail/{recipeId}"

    const val CATALOG = "catalog"
    const val STORE_CATALOG = "catalog/{slug}"

    const val ADDRESS_LIST = "addressList"
    const val ADDRESS_PICKER = "addressPicker"

    const val SETTINGS = "settings"

    fun storeCatalog(slug: RetailPlaceSlug): String = "catalog/${slug.value}"

    fun recipeDetail(recipeId: Long): String = "recipeDetail/$recipeId"
}

@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
) {
    var selectedTab by rememberSaveable { mutableStateOf(RootTab.Home) }
    val homeNavController = rememberNavController()
    val catalogNavController = rememberNavController()
    val addressNavController = rememberNavController()
    val settingsNavController = rememberNavController()

    // Root owns only the bottom nav. contentWindowInsets=0 so status-bar insets
    // stay available for each screen's TopAppBar (avoids "double AppBar" with edge-to-edge).
    FoodScaffold(
        modifier = modifier,
        containerColor = FoodTheme.colors.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            FoodNavigationBar(
                items = RootTab.entries.map { tab ->
                    FoodNavItem(
                        label = tab.label,
                        selectedIcon = tab.selectedIcon,
                        unselectedIcon = tab.unselectedIcon,
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                    )
                },
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(bottom = innerPadding.calculateBottomPadding())
                .consumeWindowInsets(innerPadding),
        ) {
            when (selectedTab) {
                RootTab.Home -> HomeTabNavHost(homeNavController)
                RootTab.Catalog -> CatalogTabNavHost(catalogNavController)
                RootTab.Address -> AddressTabNavHost(addressNavController)
                RootTab.Settings -> SettingsTabNavHost(settingsNavController)
            }
        }
    }
}

@Composable
private fun HomeTabNavHost(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Routes.RECIPES,
    ) {
        composable(Routes.RECIPES) {
            HomeScreen(
                onOpenRecipe = { recipeId ->
                    navController.navigate(Routes.recipeDetail(recipeId))
                },
            )
        }
        composable(
            route = Routes.RECIPE_DETAIL,
            arguments = listOf(
                navArgument("recipeId") { type = NavType.LongType },
            ),
        ) { entry ->
            val recipeId = entry.arguments?.read { getLongOrNull("recipeId") }
            if (recipeId == null) {
                LaunchedEffect(Unit) {
                    navController.popBackStack()
                }
            } else {
                RecipeDetailScreen(
                    recipeId = recipeId,
                    onBack = { navController.popBackStack() },
                )
            }
        }
    }
}

@Composable
private fun CatalogTabNavHost(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Routes.CATALOG,
    ) {
        composable(Routes.CATALOG) {
            CatalogHomeScreen(
                onOpenStore = { slug ->
                    navController.navigate(Routes.storeCatalog(slug))
                },
            )
        }
        composable(
            route = Routes.STORE_CATALOG,
            arguments = listOf(
                navArgument("slug") { type = NavType.StringType },
            ),
        ) { entry ->
            val rawSlug = entry.arguments?.read { getStringOrNull("slug") }.orEmpty()
            val slug = RetailPlaceSlug.fromValue(rawSlug)
            if (slug == null) {
                LaunchedEffect(rawSlug) {
                    navController.popBackStack()
                }
            } else {
                StoreCatalogScreen(
                    slug = slug,
                    onBack = { navController.popBackStack() },
                )
            }
        }
    }
}

@Composable
private fun AddressTabNavHost(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Routes.ADDRESS_LIST,
    ) {
        composable(Routes.ADDRESS_LIST) {
            AddressListScreen(
                onOpenPicker = {
                    navController.navigate(Routes.ADDRESS_PICKER)
                },
                onNavigateHome = { },
            )
        }
        composable(Routes.ADDRESS_PICKER) {
            AddressPickerScreen(
                onNavigateHome = {
                    navController.popBackStack(Routes.ADDRESS_LIST, inclusive = false)
                },
            )
        }
    }
}

@Composable
private fun SettingsTabNavHost(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Routes.SETTINGS,
    ) {
        composable(Routes.SETTINGS) {
            SettingsScreen()
        }
    }
}
