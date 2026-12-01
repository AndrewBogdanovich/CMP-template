package com.pp.food.app.feature.catalog.presentation

import androidx.lifecycle.ViewModel
import com.arkivanov.mvikotlin.extensions.coroutines.stateFlow
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.StateFlow

class CatalogViewModel(
    catalogStoreFactory: CatalogStoreFactory,
) : ViewModel() {
    private val store = catalogStoreFactory.create()

    @OptIn(ExperimentalCoroutinesApi::class)
    val state: StateFlow<CatalogStore.State> = store.stateFlow

    fun onIntent(intent: CatalogStore.Intent) {
        store.accept(intent)
    }

    override fun onCleared() {
        store.dispose()
        super.onCleared()
    }
}
