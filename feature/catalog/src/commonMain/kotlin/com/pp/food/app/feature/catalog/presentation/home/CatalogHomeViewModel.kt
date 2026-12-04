package com.pp.food.app.feature.catalog.presentation.home

import androidx.lifecycle.ViewModel
import com.arkivanov.mvikotlin.extensions.coroutines.labels
import com.arkivanov.mvikotlin.extensions.coroutines.stateFlow
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

class CatalogHomeViewModel(
    catalogHomeStoreFactory: CatalogHomeStoreFactory,
) : ViewModel() {
    private val store = catalogHomeStoreFactory.create()

    @OptIn(ExperimentalCoroutinesApi::class)
    val state: StateFlow<CatalogHomeStore.State> = store.stateFlow

    val labels: Flow<CatalogHomeStore.Label> = store.labels

    fun onIntent(intent: CatalogHomeStore.Intent) {
        store.accept(intent)
    }

    override fun onCleared() {
        store.dispose()
        super.onCleared()
    }
}
