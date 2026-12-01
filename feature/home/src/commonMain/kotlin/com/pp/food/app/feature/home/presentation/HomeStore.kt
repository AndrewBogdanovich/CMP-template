package com.pp.food.app.feature.home.presentation

import com.arkivanov.mvikotlin.core.store.Reducer
import com.arkivanov.mvikotlin.core.store.Store
import com.arkivanov.mvikotlin.core.store.StoreFactory
import com.arkivanov.mvikotlin.core.store.SimpleBootstrapper
import com.arkivanov.mvikotlin.extensions.coroutines.CoroutineExecutor
import com.pp.food.app.domain.address.DeliveryAddress
import com.pp.food.app.domain.address.DeliveryAddressRepository
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

interface HomeStore : Store<HomeStore.Intent, HomeStore.State, HomeStore.Label> {
    sealed interface Intent {
        data object OpenAddresses : Intent
        data object OpenCatalog : Intent
    }

    data class State(
        val currentAddressLine: String? = null,
        val hasActiveAddress: Boolean = false,
    )

    sealed interface Label {
        data object OpenAddressList : Label
        data object OpenCatalog : Label
    }
}

class HomeStoreFactory(
    private val storeFactory: StoreFactory,
    private val deliveryAddressRepository: DeliveryAddressRepository,
) {
    fun create(): HomeStore =
        object :
            HomeStore,
            Store<HomeStore.Intent, HomeStore.State, HomeStore.Label> by storeFactory.create(
                name = "HomeStore",
                initialState = HomeStore.State(),
                bootstrapper = SimpleBootstrapper(Action.Init),
                executorFactory = ::ExecutorImpl,
                reducer = ReducerImpl,
            ) {}

    private sealed interface Action {
        data object Init : Action
    }

    private sealed interface Msg {
        data class ActiveChanged(val address: DeliveryAddress?) : Msg
    }

    private inner class ExecutorImpl :
        CoroutineExecutor<HomeStore.Intent, Action, HomeStore.State, Msg, HomeStore.Label>() {
        override fun executeAction(action: Action) {
            when (action) {
                Action.Init -> observeActiveAddress()
            }
        }

        override fun executeIntent(intent: HomeStore.Intent) {
            when (intent) {
                HomeStore.Intent.OpenAddresses -> onOpenAddresses()
                HomeStore.Intent.OpenCatalog -> onOpenCatalog()
            }
        }

        private fun observeActiveAddress() {
            scope.launch {
                deliveryAddressRepository.observeActive().collectLatest { address ->
                    dispatch(Msg.ActiveChanged(address))
                }
            }
        }

        private fun onOpenAddresses() {
            publish(HomeStore.Label.OpenAddressList)
        }

        private fun onOpenCatalog() {
            publish(HomeStore.Label.OpenCatalog)
        }
    }

    private object ReducerImpl : Reducer<HomeStore.State, Msg> {
        override fun HomeStore.State.reduce(msg: Msg): HomeStore.State =
            when (msg) {
                is Msg.ActiveChanged ->
                    copy(
                        currentAddressLine = msg.address?.displayLine(),
                        hasActiveAddress = msg.address != null,
                    )
            }
    }
}
