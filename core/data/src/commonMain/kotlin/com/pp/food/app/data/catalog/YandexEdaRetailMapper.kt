package com.pp.food.app.data.catalog

import com.pp.food.app.domain.catalog.EvrooptProduct

internal object YandexEdaRetailMapper {
    private const val PRICE_UNAVAILABLE = "Цена недоступна"
    private const val IMAGE_SIZE = "400x400"

    fun mapItems(items: List<MenuItemDto>): List<EvrooptProduct> =
        items.mapNotNull { item -> mapItem(item) }

    fun mapItem(item: MenuItemDto): EvrooptProduct? {
        val name = item.name?.trim().orEmpty()
        if (name.isEmpty()) return null
        val id = resolveId(item) ?: return null
        return EvrooptProduct(
            id = id,
            name = name,
            priceLabel = formatPrice(item),
            imageUrl = resolveImageUrl(item.picture?.url),
        )
    }

    private fun resolveId(item: MenuItemDto): String? {
        item.publicId?.takeIf { it.isNotBlank() }?.let { return it }
        item.uid?.takeIf { it.isNotBlank() }?.let { return it }
        return item.id?.toString()
    }

    private fun formatPrice(item: MenuItemDto): String {
        val promo = item.decimalPromoPrice?.trim().orEmpty()
        if (promo.isNotEmpty()) return "$promo р."
        val decimal = item.decimalPrice?.trim().orEmpty()
        if (decimal.isNotEmpty()) return "$decimal р."
        item.promoPrice?.let { return "$it р." }
        item.price?.let { return "$it р." }
        return PRICE_UNAVAILABLE
    }

    private fun resolveImageUrl(raw: String?): String? {
        val url = raw?.trim().orEmpty()
        if (url.isEmpty()) return null
        return url.replace("{w}x{h}", IMAGE_SIZE)
    }
}
