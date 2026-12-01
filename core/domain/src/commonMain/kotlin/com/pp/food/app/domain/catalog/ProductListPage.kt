package com.pp.food.app.domain.catalog

data class ProductListCursor(
    val categoryIndex: Int,
    val rootCategoryIds: List<Long>,
)

data class ProductListPage(
    val products: List<EvrooptProduct>,
    val nextCursor: ProductListCursor?,
    val hasMore: Boolean,
)
