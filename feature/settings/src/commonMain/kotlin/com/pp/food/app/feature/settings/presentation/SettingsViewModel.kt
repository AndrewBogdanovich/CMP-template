package com.pp.food.app.feature.settings.presentation

import androidx.lifecycle.ViewModel
import com.arkivanov.mvikotlin.extensions.coroutines.stateFlow
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.StateFlow

class SettingsViewModel(
    settingsStoreFactory: SettingsStoreFactory,
) : ViewModel() {
    private val store = settingsStoreFactory.create()

    @OptIn(ExperimentalCoroutinesApi::class)
    val state: StateFlow<SettingsStore.State> = store.stateFlow

    fun onIntent(intent: SettingsStore.Intent) {
        store.accept(intent)
    }

    override fun onCleared() {
        store.dispose()
        super.onCleared()
    }
}
