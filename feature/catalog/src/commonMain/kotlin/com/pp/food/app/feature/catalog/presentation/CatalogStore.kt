package com.pp.food.app.feature.catalog.presentation

import com.arkivanov.mvikotlin.core.store.Reducer
import com.arkivanov.mvikotlin.core.store.SimpleBootstrapper
import com.arkivanov.mvikotlin.core.store.Store
import com.arkivanov.mvikotlin.core.store.StoreFactory
import com.arkivanov.mvikotlin.extensions.coroutines.CoroutineExecutor
import com.pp.food.app.domain.catalog.EvrooptProduct
import com.pp.food.app.domain.catalog.ProductListCursor
import com.pp.food.app.domain.catalog.ProductListPage
import com.pp.food.app.domain.catalog.ProductRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch

interface CatalogStore : Store<CatalogStore.Intent, CatalogStore.State, Nothing> {
    sealed interface Intent {
        data object Retry : Intent
        data object LoadMore : Intent
        data object RetryLoadMore : Intent
    }

    data class State(
        val products: List<EvrooptProduct> = emptyList(),
        val isInitialLoading: Boolean = true,
        val isLoadingMore: Boolean = false,
        val initialError: String? = null,
        val loadMoreError: String? = null,
        val cursor: ProductListCursor? = null,
        val hasMore: Boolean = false,
        val isEmpty: Boolean = false,
    )
}

class CatalogStoreFactory(
    private val storeFactory: StoreFactory,
    private val productRepository: ProductRepository,
) {
    fun create(): CatalogStore =
        object :
            CatalogStore,
            Store<CatalogStore.Intent, CatalogStore.State, Nothing> by storeFactory.create(
                name = "CatalogStore",
                initialState = CatalogStore.State(),
                bootstrapper = SimpleBootstrapper(Action.Init),
                executorFactory = ::ExecutorImpl,
                reducer = ReducerImpl,
            ) {}

    private sealed interface Action {
        data object Init : Action
    }

    private sealed interface Msg {
        data object InitialLoading : Msg
        data class InitialLoaded(
            val products: List<EvrooptProduct>,
            val cursor: ProductListCursor?,
            val hasMore: Boolean,
        ) : Msg

        data class InitialFailed(val message: String) : Msg
        data object LoadingMore : Msg
        data class MoreLoaded(
            val products: List<EvrooptProduct>,
            val cursor: ProductListCursor?,
            val hasMore: Boolean,
        ) : Msg

        data class LoadMoreFailed(val message: String) : Msg
    }

    private inner class ExecutorImpl :
        CoroutineExecutor<CatalogStore.Intent, Action, CatalogStore.State, Msg, Nothing>() {
        private var firstPageJob: Job? = null
        private var loadMoreJob: Job? = null

        override fun executeAction(action: Action) {
            when (action) {
                Action.Init -> onLoadFirstPage()
            }
        }

        override fun executeIntent(intent: CatalogStore.Intent) {
            when (intent) {
                CatalogStore.Intent.Retry -> onLoadFirstPage()
                CatalogStore.Intent.LoadMore -> onLoadMore()
                CatalogStore.Intent.RetryLoadMore -> onLoadMore()
            }
        }

        private fun onLoadFirstPage() {
            firstPageJob?.cancel()
            loadMoreJob?.cancel()
            dispatch(Msg.InitialLoading)
            firstPageJob = scope.launch {
                runCatching { loadUntilNonEmptyOrEnd(startWithFirstPage = true) }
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
            if (!current.hasMore || current.isLoadingMore || current.isInitialLoading) return
            val cursor = current.cursor ?: return
            loadMoreJob?.cancel()
            dispatch(Msg.LoadingMore)
            loadMoreJob = scope.launch {
                runCatching { loadUntilNonEmptyOrEnd(startWithFirstPage = false, startCursor = cursor) }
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

        /**
         * Skips empty category pages so the UI does not flash an empty list while more pages exist.
         */
        private suspend fun loadUntilNonEmptyOrEnd(
            startWithFirstPage: Boolean,
            startCursor: ProductListCursor? = null,
        ): ProductListPage {
            var page =
                if (startWithFirstPage) {
                    productRepository.loadFirstPage()
                } else {
                    productRepository.loadNextPage(requireNotNull(startCursor))
                }
            while (page.products.isEmpty() && page.hasMore) {
                val next = page.nextCursor ?: break
                page = productRepository.loadNextPage(next)
            }
            return page
        }
    }

    private object ReducerImpl : Reducer<CatalogStore.State, Msg> {
        override fun CatalogStore.State.reduce(msg: Msg): CatalogStore.State =
            when (msg) {
                Msg.InitialLoading ->
                    copy(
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
            existing: List<EvrooptProduct>,
            incoming: List<EvrooptProduct>,
        ): List<EvrooptProduct> {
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
