package com.pp.food.app.feature.settings.presentation

import com.arkivanov.mvikotlin.core.store.Reducer
import com.arkivanov.mvikotlin.core.store.SimpleBootstrapper
import com.arkivanov.mvikotlin.core.store.Store
import com.arkivanov.mvikotlin.core.store.StoreFactory
import com.arkivanov.mvikotlin.extensions.coroutines.CoroutineExecutor
import com.pp.food.app.domain.settings.ThemeMode
import com.pp.food.app.domain.settings.ThemeRepository
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

interface SettingsStore : Store<SettingsStore.Intent, SettingsStore.State, Nothing> {
    sealed interface Intent {
        data class SelectTheme(val mode: ThemeMode) : Intent
    }

    data class State(
        val themeMode: ThemeMode = ThemeMode.System,
    )
}

class SettingsStoreFactory(
    private val storeFactory: StoreFactory,
    private val themeRepository: ThemeRepository,
) {
    fun create(): SettingsStore =
        object :
            SettingsStore,
            Store<SettingsStore.Intent, SettingsStore.State, Nothing> by storeFactory.create(
                name = "SettingsStore",
                initialState = SettingsStore.State(),
                bootstrapper = SimpleBootstrapper(Action.Init),
                executorFactory = ::ExecutorImpl,
                reducer = ReducerImpl,
            ) {}

    private sealed interface Action {
        data object Init : Action
    }

    private sealed interface Msg {
        data class ThemeChanged(val mode: ThemeMode) : Msg
    }

    private inner class ExecutorImpl :
        CoroutineExecutor<SettingsStore.Intent, Action, SettingsStore.State, Msg, Nothing>() {
        override fun executeAction(action: Action) {
            when (action) {
                Action.Init -> onInit()
            }
        }

        override fun executeIntent(intent: SettingsStore.Intent) {
            when (intent) {
                is SettingsStore.Intent.SelectTheme -> onSelectTheme(intent.mode)
            }
        }

        private fun onInit() {
            scope.launch {
                themeRepository.observeThemeMode().collectLatest { mode ->
                    dispatch(Msg.ThemeChanged(mode))
                }
            }
        }

        private fun onSelectTheme(mode: ThemeMode) {
            scope.launch {
                themeRepository.setThemeMode(mode)
            }
        }
    }

    private object ReducerImpl : Reducer<SettingsStore.State, Msg> {
        override fun SettingsStore.State.reduce(msg: Msg): SettingsStore.State =
            when (msg) {
                is Msg.ThemeChanged -> copy(themeMode = msg.mode)
            }
    }
}
