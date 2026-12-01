package com.pp.food.app.data.catalog

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class YandexEdaRetailMapperTest {
    @Test
    fun skipsBlankName() {
        val mapped = YandexEdaRetailMapper.mapItem(
            MenuItemDto(
                id = 1,
                name = "  ",
                decimalPrice = "1.00",
            ),
        )
        assertNull(mapped)
    }

    @Test
    fun prefersPromoDecimalPriceAndSubstitutesImageSize() {
        val mapped = YandexEdaRetailMapper.mapItem(
            MenuItemDto(
                publicId = "sku-1",
                name = "Молоко",
                decimalPrice = "4.15",
                decimalPromoPrice = "3.50",
                picture = MenuPictureDto(
                    url = "https://example.com/img/{w}x{h}",
                ),
            ),
        )
        assertEquals("sku-1", mapped?.id)
        assertEquals("Молоко", mapped?.name)
        assertEquals("3.50 р.", mapped?.priceLabel)
        assertEquals("https://example.com/img/400x400", mapped?.imageUrl)
    }

    @Test
    fun fallsBackToUnavailablePrice() {
        val mapped = YandexEdaRetailMapper.mapItem(
            MenuItemDto(
                id = 7,
                name = "Хлеб",
            ),
        )
        assertEquals("7", mapped?.id)
        assertEquals("Цена недоступна", mapped?.priceLabel)
        assertNull(mapped?.imageUrl)
    }
}
