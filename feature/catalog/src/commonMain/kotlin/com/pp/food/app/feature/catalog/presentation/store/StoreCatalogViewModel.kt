package com.pp.food.app.feature.catalog.presentation.store

import androidx.lifecycle.ViewModel
import com.arkivanov.mvikotlin.extensions.coroutines.stateFlow
import com.pp.food.app.domain.catalog.RetailPlaceSlug
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.StateFlow

class StoreCatalogViewModel(
    storeCatalogStoreFactory: StoreCatalogStoreFactory,
    slug: RetailPlaceSlug,
) : ViewModel() {
    private val store = storeCatalogStoreFactory.create(slug)

    @OptIn(ExperimentalCoroutinesApi::class)
    val state: StateFlow<StoreCatalogStore.State> = store.stateFlow

    fun onIntent(intent: StoreCatalogStore.Intent) {
        store.accept(intent)
    }

    override fun onCleared() {
        store.dispose()
        super.onCleared()
    }
}
