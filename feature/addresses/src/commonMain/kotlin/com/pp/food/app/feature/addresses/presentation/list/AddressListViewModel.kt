package com.pp.food.app.feature.addresses.presentation.list

import androidx.lifecycle.ViewModel
import com.arkivanov.mvikotlin.extensions.coroutines.labels
import com.arkivanov.mvikotlin.extensions.coroutines.stateFlow
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

class AddressListViewModel(
    storeFactory: AddressListStoreFactory,
) : ViewModel() {
    private val store = storeFactory.create()

    @OptIn(ExperimentalCoroutinesApi::class)
    val state: StateFlow<AddressListStore.State> = store.stateFlow

    val labels: Flow<AddressListStore.Label> = store.labels

    fun onIntent(intent: AddressListStore.Intent) {
        store.accept(intent)
    }

    override fun onCleared() {
        store.dispose()
        super.onCleared()
    }
}
