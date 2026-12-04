package com.pp.food.app.feature.catalog.presentation.home

import com.pp.food.app.domain.catalog.CatalogStoreCard
import com.pp.food.app.domain.catalog.RetailPlaceSlug

object CatalogStores {
    val cards: List<CatalogStoreCard> = listOf(
        CatalogStoreCard(
            slug = RetailPlaceSlug.Evroopt,
            title = "Евроопт",
            imageUrl = null,
        ),
        CatalogStoreCard(
            slug = RetailPlaceSlug.EvrooptSuper,
            title = "Евроопт Супер",
            imageUrl = null,
        ),
    )

    fun titleFor(slug: RetailPlaceSlug): String =
        cards.firstOrNull { it.slug == slug }?.title ?: slug.value
}
