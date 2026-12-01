package com.pp.food.app.domain.catalog

interface ProductRepository {
    suspend fun loadFirstPage(): ProductListPage

    suspend fun loadNextPage(cursor: ProductListCursor): ProductListPage
}
