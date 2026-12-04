package com.pp.food.app.domain.catalog

data class CatalogStoreCard(
    val slug: RetailPlaceSlug,
    val title: String,
    val imageUrl: String?,
)
