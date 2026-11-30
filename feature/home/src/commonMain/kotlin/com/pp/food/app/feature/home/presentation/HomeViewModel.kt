package com.pp.food.app.feature.home.presentation

import androidx.lifecycle.ViewModel
import com.arkivanov.mvikotlin.extensions.coroutines.labels
import com.arkivanov.mvikotlin.extensions.coroutines.stateFlow
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

class HomeViewModel(
    homeStoreFactory: HomeStoreFactory,
) : ViewModel() {
    private val store = homeStoreFactory.create()

    @OptIn(ExperimentalCoroutinesApi::class)
    val state: StateFlow<HomeStore.State> = store.stateFlow

    val labels: Flow<HomeStore.Label> = store.labels

    fun onIntent(intent: HomeStore.Intent) {
        store.accept(intent)
    }

    override fun onCleared() {
        store.dispose()
        super.onCleared()
    }
}
