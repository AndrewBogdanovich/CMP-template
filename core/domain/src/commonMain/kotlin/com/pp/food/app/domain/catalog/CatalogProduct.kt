package com.pp.food.app.domain.catalog

data class CatalogProduct(
    val id: String,
    val name: String,
    val priceLabel: String,
    val imageUrl: String?,
)
