package com.pp.food.app.feature.catalog.presentation.store

import com.arkivanov.mvikotlin.core.store.Reducer
import com.arkivanov.mvikotlin.core.store.SimpleBootstrapper
import com.arkivanov.mvikotlin.core.store.Store
import com.arkivanov.mvikotlin.core.store.StoreFactory
import com.arkivanov.mvikotlin.extensions.coroutines.CoroutineExecutor
import com.pp.food.app.domain.address.DeliveryAddressRepository
import com.pp.food.app.domain.address.GeoPoint
import com.pp.food.app.domain.catalog.CatalogProduct
import com.pp.food.app.domain.catalog.ProductListCursor
import com.pp.food.app.domain.catalog.ProductListPage
import com.pp.food.app.domain.catalog.ProductRepository
import com.pp.food.app.domain.catalog.RetailPlaceSlug
import com.pp.food.app.feature.catalog.presentation.home.CatalogStores
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

interface StoreCatalogStore :
    Store<StoreCatalogStore.Intent, StoreCatalogStore.State, Nothing> {
    sealed interface Intent {
        data object Retry : Intent
        data object LoadMore : Intent
        data object RetryLoadMore : Intent
    }

    data class State(
        val slug: RetailPlaceSlug,
        val title: String,
        val products: List<CatalogProduct> = emptyList(),
        val isInitialLoading: Boolean = false,
        val isLoadingMore: Boolean = false,
        val initialError: String? = null,
        val loadMoreError: String? = null,
        val addressRequired: Boolean = false,
        val cursor: ProductListCursor? = null,
        val hasMore: Boolean = false,
        val isEmpty: Boolean = false,
    )
}

class StoreCatalogStoreFactory(
    private val storeFactory: StoreFactory,
    private val productRepository: ProductRepository,
    private val deliveryAddressRepository: DeliveryAddressRepository,
) {
    fun create(slug: RetailPlaceSlug): StoreCatalogStore =
        object :
            StoreCatalogStore,
            Store<StoreCatalogStore.Intent, StoreCatalogStore.State, Nothing> by storeFactory.create(
                name = "StoreCatalogStore",
                initialState = StoreCatalogStore.State(
                    slug = slug,
                    title = CatalogStores.titleFor(slug),
                ),
                bootstrapper = SimpleBootstrapper(Action.Init),
                executorFactory = { ExecutorImpl(slug) },
                reducer = ReducerImpl,
            ) {}

    private sealed interface Action {
        data object Init : Action
    }

    private sealed interface Msg {
        data object AddressRequired : Msg
        data object InitialLoading : Msg
        data class InitialLoaded(
            val products: List<CatalogProduct>,
            val cursor: ProductListCursor?,
            val hasMore: Boolean,
        ) : Msg

        data class InitialFailed(val message: String) : Msg
        data object LoadingMore : Msg
        data class MoreLoaded(
            val products: List<CatalogProduct>,
            val cursor: ProductListCursor?,
            val hasMore: Boolean,
        ) : Msg

        data class LoadMoreFailed(val message: String) : Msg
    }

    private inner class ExecutorImpl(
        private val slug: RetailPlaceSlug,
    ) : CoroutineExecutor<StoreCatalogStore.Intent, Action, StoreCatalogStore.State, Msg, Nothing>() {
        private var firstPageJob: Job? = null
        private var loadMoreJob: Job? = null
        private var sessionLocation: GeoPoint? = null

        override fun executeAction(action: Action) {
            when (action) {
                Action.Init -> onLoadFirstPage()
            }
        }

        override fun executeIntent(intent: StoreCatalogStore.Intent) {
            when (intent) {
                StoreCatalogStore.Intent.Retry -> onLoadFirstPage()
                StoreCatalogStore.Intent.LoadMore -> onLoadMore()
                StoreCatalogStore.Intent.RetryLoadMore -> onLoadMore()
            }
        }

        private fun onLoadFirstPage() {
            firstPageJob?.cancel()
            loadMoreJob?.cancel()
            sessionLocation = null
            firstPageJob = scope.launch {
                val location = resolveLocation()
                if (location == null) {
                    dispatch(Msg.AddressRequired)
                    return@launch
                }
                sessionLocation = location
                dispatch(Msg.InitialLoading)
                runCatching {
                    loadUntilNonEmptyOrEnd(
                        location = location,
                        startWithFirstPage = true,
                    )
                }
                    .onSuccess { page ->
                        ensureActive()
                        dispatch(
                            Msg.InitialLoaded(
                                products = page.products,
                                cursor = page.nextCursor,
                                hasMore = page.hasMore,
                            ),
                        )
                    }
                    .onFailure { error ->
                        if (error is CancellationException) throw error
                        dispatch(
                            Msg.InitialFailed(
                                error.message?.takeIf { it.isNotBlank() }
                                    ?: "Не удалось загрузить каталог",
                            ),
                        )
                    }
            }
        }

        private fun onLoadMore() {
            val current = state()
            if (!current.hasMore ||
                current.isLoadingMore ||
                current.isInitialLoading ||
                current.addressRequired
            ) {
                return
            }
            val cursor = current.cursor ?: return
            val location = sessionLocation ?: return
            loadMoreJob?.cancel()
            dispatch(Msg.LoadingMore)
            loadMoreJob = scope.launch {
                runCatching {
                    loadUntilNonEmptyOrEnd(
                        location = location,
                        startWithFirstPage = false,
                        startCursor = cursor,
                    )
                }
                    .onSuccess { page ->
                        ensureActive()
                        dispatch(
                            Msg.MoreLoaded(
                                products = page.products,
                                cursor = page.nextCursor,
                                hasMore = page.hasMore,
                            ),
                        )
                    }
                    .onFailure { error ->
                        if (error is CancellationException) throw error
                        dispatch(
                            Msg.LoadMoreFailed(
                                error.message?.takeIf { it.isNotBlank() }
                                    ?: "Не удалось загрузить ещё товары",
                            ),
                        )
                    }
            }
        }

        private suspend fun resolveLocation(): GeoPoint? {
            val address = deliveryAddressRepository.observeActive().first() ?: return null
            return GeoPoint(
                latitude = address.latitude,
                longitude = address.longitude,
            )
        }

        /**
         * Skips empty category pages so the UI does not flash an empty list while more pages exist.
         */
        private suspend fun loadUntilNonEmptyOrEnd(
            location: GeoPoint,
            startWithFirstPage: Boolean,
            startCursor: ProductListCursor? = null,
        ): ProductListPage {
            var page =
                if (startWithFirstPage) {
                    productRepository.loadFirstPage(slug, location)
                } else {
                    productRepository.loadNextPage(slug, location, requireNotNull(startCursor))
                }
            while (page.products.isEmpty() && page.hasMore) {
                val next = page.nextCursor ?: break
                page = productRepository.loadNextPage(slug, location, next)
            }
            return page
        }
    }

    private object ReducerImpl : Reducer<StoreCatalogStore.State, Msg> {
        override fun StoreCatalogStore.State.reduce(msg: Msg): StoreCatalogStore.State =
            when (msg) {
                Msg.AddressRequired ->
                    copy(
                        addressRequired = true,
                        isInitialLoading = false,
                        initialError = null,
                        loadMoreError = null,
                        isEmpty = false,
                        products = emptyList(),
                        cursor = null,
                        hasMore = false,
                        isLoadingMore = false,
                    )

                Msg.InitialLoading ->
                    copy(
                        addressRequired = false,
                        isInitialLoading = true,
                        initialError = null,
                        loadMoreError = null,
                        isEmpty = false,
                        products = emptyList(),
                        cursor = null,
                        hasMore = false,
                        isLoadingMore = false,
                    )

                is Msg.InitialLoaded ->
                    copy(
                        addressRequired = false,
                        products = msg.products,
                        isInitialLoading = false,
                        initialError = null,
                        cursor = msg.cursor,
                        hasMore = msg.hasMore,
                        isEmpty = msg.products.isEmpty() && !msg.hasMore,
                        isLoadingMore = false,
                        loadMoreError = null,
                    )

                is Msg.InitialFailed ->
                    copy(
                        addressRequired = false,
                        isInitialLoading = false,
                        initialError = msg.message,
                        products = emptyList(),
                        isEmpty = false,
                        hasMore = false,
                        cursor = null,
                        isLoadingMore = false,
                    )

                Msg.LoadingMore ->
                    copy(
                        isLoadingMore = true,
                        loadMoreError = null,
                    )

                is Msg.MoreLoaded ->
                    copy(
                        products = appendUnique(products, msg.products),
                        cursor = msg.cursor,
                        hasMore = msg.hasMore,
                        isLoadingMore = false,
                        loadMoreError = null,
                    )

                is Msg.LoadMoreFailed ->
                    copy(
                        isLoadingMore = false,
                        loadMoreError = msg.message,
                    )
            }

        private fun appendUnique(
            existing: List<CatalogProduct>,
            incoming: List<CatalogProduct>,
        ): List<CatalogProduct> {
            if (incoming.isEmpty()) return existing
            val seen = existing.mapTo(mutableSetOf()) { it.id }
            val merged = existing.toMutableList()
            incoming.forEach { product ->
                if (seen.add(product.id)) {
                    merged += product
                }
            }
            return merged
        }
    }
}
