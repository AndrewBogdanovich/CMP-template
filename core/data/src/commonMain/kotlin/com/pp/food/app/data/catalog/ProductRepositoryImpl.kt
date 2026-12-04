package com.pp.food.app.data.catalog

import com.pp.food.app.data.log.AppLogger
import com.pp.food.app.domain.DomainDispatchers
import com.pp.food.app.domain.address.GeoPoint
import com.pp.food.app.domain.catalog.CatalogProduct
import com.pp.food.app.domain.catalog.ProductListCursor
import com.pp.food.app.domain.catalog.ProductListPage
import com.pp.food.app.domain.catalog.ProductRepository
import com.pp.food.app.domain.catalog.RetailPlaceSlug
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
    override suspend fun loadFirstPage(
        slug: RetailPlaceSlug,
        location: GeoPoint,
    ): ProductListPage =
        withContext(dispatchers.io) {
            val rootIds = fetchRootCategoryIds(slug, location)
            if (rootIds.isEmpty()) {
                return@withContext ProductListPage(
                    products = emptyList(),
                    nextCursor = null,
                    hasMore = false,
                )
            }
            loadFromIndex(slug, location, rootIds, startIndex = 0)
        }

    override suspend fun loadNextPage(
        slug: RetailPlaceSlug,
        location: GeoPoint,
        cursor: ProductListCursor,
    ): ProductListPage =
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
            loadFromIndex(slug, location, cursor.rootCategoryIds, startIndex = cursor.categoryIndex)
        }

    private suspend fun loadFromIndex(
        slug: RetailPlaceSlug,
        location: GeoPoint,
        rootCategoryIds: List<Long>,
        startIndex: Int,
    ): ProductListPage {
        var index = startIndex
        var emptySkips = 0
        while (index < rootCategoryIds.size && emptySkips < MAX_EMPTY_CATEGORY_SKIPS) {
            val categoryId = rootCategoryIds[index]
            val products = fetchCategoryProducts(slug, location, categoryId)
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

    private suspend fun fetchRootCategoryIds(
        slug: RetailPlaceSlug,
        location: GeoPoint,
    ): List<Long> {
        val response = httpClient.post("$BASE_URL/api/v2/menu/goods") {
            applyRetailHeaders(location)
            contentType(ContentType.Application.Json)
            setBody(
                MenuGoodsRequest(
                    slug = slug.value,
                    latitude = location.latitude,
                    longitude = location.longitude,
                ),
            )
        }
        if (!response.status.isSuccess()) {
            val body = response.bodyAsText()
            AppLogger.e("menu/goods failed: HTTP ${response.status}, $body")
            error("Не удалось загрузить каталог")
        }
        val parsed: MenuGoodsResponse = response.body()
        return parsed.payload
            ?.categories
            .orEmpty()
            .mapNotNull { it.id }
            .distinct()
    }

    private suspend fun fetchCategoryProducts(
        slug: RetailPlaceSlug,
        location: GeoPoint,
        categoryId: Long,
    ): List<CatalogProduct> {
        val response = httpClient.post("$BASE_URL/api/v2/menu/goods/get-categories") {
            applyRetailHeaders(location)
            contentType(ContentType.Application.Json)
            setBody(
                GetCategoriesRequest(
                    slug = slug.value,
                    latitude = location.latitude,
                    longitude = location.longitude,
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

    private fun io.ktor.client.request.HttpRequestBuilder.applyRetailHeaders(location: GeoPoint) {
        header("x-platform", "desktop")
        header("X-Device-Id", DEVICE_ID)
        header("latitude", location.latitude.toString())
        header("longitude", location.longitude.toString())
    }

    private companion object {
        const val BASE_URL = "https://eda.yandex.by"
        const val PAGE_SIZE = 30
        const val MAX_EMPTY_CATEGORY_SKIPS = 5
        const val DEVICE_ID = "food-app-poc-1"
    }
}
