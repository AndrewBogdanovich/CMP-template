package com.pp.food.app.data.catalog

import com.pp.food.app.domain.catalog.ProductListCursor
import com.pp.food.app.domain.catalog.ProductListPage
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ProductListCursorTest {
    @Test
    fun hasMoreWhenNextCursorPresent() {
        val ids = listOf(1L, 2L, 3L)
        val page = ProductListPage(
            products = emptyList(),
            nextCursor = ProductListCursor(categoryIndex = 1, rootCategoryIds = ids),
            hasMore = true,
        )
        assertTrue(page.hasMore)
        assertEquals(1, page.nextCursor?.categoryIndex)
        assertEquals(ids, page.nextCursor?.rootCategoryIds)
    }

    @Test
    fun noMoreWhenCursorNull() {
        val page = ProductListPage(
            products = emptyList(),
            nextCursor = null,
            hasMore = false,
        )
        assertFalse(page.hasMore)
    }
}
