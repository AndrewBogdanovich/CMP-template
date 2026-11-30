package com.pp.food.app.feature.addresses.presentation.picker

import androidx.lifecycle.ViewModel
import com.arkivanov.mvikotlin.extensions.coroutines.labels
import com.arkivanov.mvikotlin.extensions.coroutines.stateFlow
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

class AddressPickerViewModel(
    storeFactory: AddressPickerStoreFactory,
) : ViewModel() {
    private val store = storeFactory.create()

    @OptIn(ExperimentalCoroutinesApi::class)
    val state: StateFlow<AddressPickerStore.State> = store.stateFlow

    val labels: Flow<AddressPickerStore.Label> = store.labels

    fun onIntent(intent: AddressPickerStore.Intent) {
        store.accept(intent)
    }

    override fun onCleared() {
        store.dispose()
        super.onCleared()
    }
}
