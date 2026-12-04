package com.pp.food.app.domain.catalog

import com.pp.food.app.domain.address.GeoPoint

interface ProductRepository {
    suspend fun loadFirstPage(
        slug: RetailPlaceSlug,
        location: GeoPoint,
    ): ProductListPage

    suspend fun loadNextPage(
        slug: RetailPlaceSlug,
        location: GeoPoint,
        cursor: ProductListCursor,
    ): ProductListPage
}
