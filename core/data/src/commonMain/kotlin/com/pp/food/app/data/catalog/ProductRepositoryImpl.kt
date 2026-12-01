package com.pp.food.app.data.catalog

import com.pp.food.app.data.log.AppLogger
import com.pp.food.app.domain.DomainDispatchers
import com.pp.food.app.domain.catalog.EvrooptProduct
import com.pp.food.app.domain.catalog.ProductListCursor
import com.pp.food.app.domain.catalog.ProductListPage
import com.pp.food.app.domain.catalog.ProductRepository
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import kotlinx.coroutines.withContext

class ProductRepositoryImpl(
    private val httpClient: HttpClient,
    private val dispatchers: DomainDispatchers,
) : ProductRepository {
    override suspend fun loadFirstPage(): ProductListPage =
        withContext(dispatchers.io) {
            val rootIds = fetchRootCategoryIds()
            if (rootIds.isEmpty()) {
                return@withContext ProductListPage(
                    products = emptyList(),
                    nextCursor = null,
                    hasMore = false,
                )
            }
            loadFromIndex(rootIds, startIndex = 0)
        }

    override suspend fun loadNextPage(cursor: ProductListCursor): ProductListPage =
        withContext(dispatchers.io) {
            if (cursor.categoryIndex < 0 ||
                cursor.categoryIndex > cursor.rootCategoryIds.size ||
                cursor.rootCategoryIds.isEmpty()
            ) {
                error("Invalid product list cursor")
            }
            if (cursor.categoryIndex >= cursor.rootCategoryIds.size) {
                return@withContext ProductListPage(
                    products = emptyList(),
                    nextCursor = null,
                    hasMore = false,
                )
            }
            loadFromIndex(cursor.rootCategoryIds, startIndex = cursor.categoryIndex)
        }

    private suspend fun loadFromIndex(
        rootCategoryIds: List<Long>,
        startIndex: Int,
    ): ProductListPage {
        var index = startIndex
        var emptySkips = 0
        while (index < rootCategoryIds.size && emptySkips < MAX_EMPTY_CATEGORY_SKIPS) {
            val categoryId = rootCategoryIds[index]
            val products = fetchCategoryProducts(categoryId)
            val nextIndex = index + 1
            val nextCursor =
                if (nextIndex < rootCategoryIds.size) {
                    ProductListCursor(categoryIndex = nextIndex, rootCategoryIds = rootCategoryIds)
                } else {
                    null
                }
            if (products.isNotEmpty()) {
                return ProductListPage(
                    products = products,
                    nextCursor = nextCursor,
                    hasMore = nextCursor != null,
                )
            }
            index = nextIndex
            emptySkips++
        }
        val nextCursor =
            if (index < rootCategoryIds.size) {
                ProductListCursor(categoryIndex = index, rootCategoryIds = rootCategoryIds)
            } else {
                null
            }
        return ProductListPage(
            products = emptyList(),
            nextCursor = nextCursor,
            hasMore = nextCursor != null,
        )
    }

    private suspend fun fetchRootCategoryIds(): List<Long> {
        val response = httpClient.post("$BASE_URL/api/v2/menu/goods") {
            applyRetailHeaders()
            contentType(ContentType.Application.Json)
            setBody(
                MenuGoodsRequest(
                    slug = PLACE_SLUG,
                    latitude = LATITUDE,
                    longitude = LONGITUDE,
                ),
            )
        }
        if (!response.status.isSuccess()) {
            val body = response.bodyAsText()
            AppLogger.e("menu/goods failed: HTTP ${response.status}, $body")
            error("Не удалось загрузить каталог Евроопт")
        }
        val parsed: MenuGoodsResponse = response.body()
        return parsed.payload
            ?.categories
            .orEmpty()
            .mapNotNull { it.id }
            .distinct()
    }

    private suspend fun fetchCategoryProducts(categoryId: Long): List<EvrooptProduct> {
        val response = httpClient.post("$BASE_URL/api/v2/menu/goods/get-categories") {
            applyRetailHeaders()
            contentType(ContentType.Application.Json)
            setBody(
                GetCategoriesRequest(
                    slug = PLACE_SLUG,
                    latitude = LATITUDE,
                    longitude = LONGITUDE,
                    categories = listOf(
                        GetCategorySpec(
                            id = categoryId,
                            minItemsCount = 1,
                            maxItemsCount = PAGE_SIZE,
                        ),
                    ),
                ),
            )
        }
        if (!response.status.isSuccess()) {
            val body = response.bodyAsText()
            AppLogger.e("get-categories failed for $categoryId: HTTP ${response.status}, $body")
            error("Не удалось загрузить товары")
        }
        val parsed: GetCategoriesResponse = response.body()
        val items = parsed.categories.flatMap { it.items }
        return YandexEdaRetailMapper.mapItems(items)
    }

    private fun io.ktor.client.request.HttpRequestBuilder.applyRetailHeaders() {
        header("x-platform", "desktop")
        header("X-Device-Id", DEVICE_ID)
        header("latitude", LATITUDE.toString())
        header("longitude", LONGITUDE.toString())
    }

    private companion object {
        const val BASE_URL = "https://eda.yandex.by"
        const val PLACE_SLUG = "evroopt"
        const val LATITUDE = 53.93302
        const val LONGITUDE = 27.472979
        const val PAGE_SIZE = 30
        const val MAX_EMPTY_CATEGORY_SKIPS = 5
        const val DEVICE_ID = "food-app-poc-1"
    }
}
