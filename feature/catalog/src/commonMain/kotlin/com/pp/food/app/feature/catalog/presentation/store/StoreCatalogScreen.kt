package com.pp.food.app.feature.catalog.presentation.store

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.pp.food.app.domain.catalog.CatalogProduct
import com.pp.food.app.domain.catalog.RetailPlaceSlug
import com.pp.food.app.ui.components.FoodCard
import com.pp.food.app.ui.components.FoodEmptyState
import com.pp.food.app.ui.components.FoodErrorState
import com.pp.food.app.ui.components.FoodLoadingState
import com.pp.food.app.ui.components.FoodScaffold
import com.pp.food.app.ui.components.FoodTopAppBar
import com.pp.food.app.ui.components.rememberFoodAppBarScrollBehavior
import com.pp.food.app.ui.theme.FoodTheme
import com.pp.food.app.ui.theme.FoodTypography
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StoreCatalogScreen(
    slug: RetailPlaceSlug,
    onBack: () -> Unit,
    viewModel: StoreCatalogViewModel = koinViewModel { parametersOf(slug) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()
    val spacing = FoodTheme.spacing
    val colors = FoodTheme.colors
    val scrollBehavior = rememberFoodAppBarScrollBehavior()

    val shouldLoadMore by remember(
        state.hasMore,
        state.isLoadingMore,
        state.isInitialLoading,
        state.loadMoreError,
        state.addressRequired,
    ) {
        derivedStateOf {
            val lastVisible =
                listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: return@derivedStateOf false
            val total = listState.layoutInfo.totalItemsCount
            state.hasMore &&
                !state.isLoadingMore &&
                !state.isInitialLoading &&
                !state.addressRequired &&
                state.loadMoreError == null &&
                total > 0 &&
                lastVisible >= total - 3
        }
    }

    LaunchedEffect(shouldLoadMore) {
        if (shouldLoadMore) {
            viewModel.onIntent(StoreCatalogStore.Intent.LoadMore)
        }
    }

    FoodScaffold(
        nestedScrollConnection = scrollBehavior.nestedScrollConnection,
        topBar = {
            FoodTopAppBar(
                title = state.title.ifBlank { "Магазин" },
                navigationIcon = Icons.AutoMirrored.Filled.ArrowBack,
                onNavigationClick = onBack,
                scrollBehavior = scrollBehavior,
            )
        },
    ) { innerPadding ->
        when {
            state.addressRequired -> {
                FoodEmptyState(
                    title = "Нужен адрес",
                    message = "Укажите адрес доставки во вкладке «Адрес», чтобы увидеть товары",
                    icon = Icons.Outlined.Place,
                    modifier = Modifier.padding(innerPadding),
                )
            }
            state.isInitialLoading && state.products.isEmpty() -> {
                FoodLoadingState(modifier = Modifier.padding(innerPadding))
            }
            state.initialError != null && state.products.isEmpty() -> {
                FoodErrorState(
                    message = state.initialError.orEmpty(),
                    onRetry = { viewModel.onIntent(StoreCatalogStore.Intent.Retry) },
                    modifier = Modifier.padding(innerPadding),
                )
            }
            state.isEmpty -> {
                FoodEmptyState(
                    title = "Товары не найдены",
                    icon = Icons.Outlined.ShoppingBag,
                    modifier = Modifier.padding(innerPadding),
                )
            }
            else -> {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentPadding = PaddingValues(spacing.lg),
                    verticalArrangement = Arrangement.spacedBy(spacing.md),
                ) {
                    itemsIndexed(
                        items = state.products,
                        key = { _, product -> product.id },
                    ) { _, product ->
                        ProductCard(product = product)
                    }
                    if (state.isLoadingMore) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(spacing.lg),
                                contentAlignment = Alignment.Center,
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(spacing.iconLg),
                                    color = colors.primary,
                                )
                            }
                        }
                    }
                    if (state.loadMoreError != null) {
                        item {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(spacing.sm),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Text(
                                    text = state.loadMoreError.orEmpty(),
                                    style = FoodTypography.bodyMedium,
                                    color = colors.onSurfaceVariant,
                                )
                                TextButton(
                                    onClick = {
                                        viewModel.onIntent(StoreCatalogStore.Intent.RetryLoadMore)
                                    },
                                ) {
                                    Text("Загрузить ещё")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProductCard(
    product: CatalogProduct,
    modifier: Modifier = Modifier,
) {
    val colors = FoodTheme.colors
    val spacing = FoodTheme.spacing
    FoodCard(
        modifier = modifier,
        accentColor = colors.secondary,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(spacing.productThumb)
                    .clip(FoodTheme.shapes.sm)
                    .background(colors.secondaryMuted),
                contentAlignment = Alignment.Center,
            ) {
                if (product.imageUrl != null) {
                    AsyncImage(
                        model = product.imageUrl,
                        contentDescription = product.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(spacing.productThumb),
                    )
                } else {
                    Text("—", style = FoodTypography.titleMedium, color = colors.onSurfaceVariant)
                }
            }
            Spacer(Modifier.width(spacing.md))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = product.name,
                    style = FoodTypography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    color = colors.onSurface,
                )
                Spacer(Modifier.height(spacing.xs))
                Text(
                    text = product.priceLabel,
                    style = FoodTypography.titleLarge,
                    color = colors.primary,
                )
            }
        }
    }
}
