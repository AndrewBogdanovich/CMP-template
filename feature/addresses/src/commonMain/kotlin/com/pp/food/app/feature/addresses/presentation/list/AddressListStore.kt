package com.pp.food.app.feature.addresses.presentation.list

import com.arkivanov.mvikotlin.core.store.Reducer
import com.arkivanov.mvikotlin.core.store.SimpleBootstrapper
import com.arkivanov.mvikotlin.core.store.Store
import com.arkivanov.mvikotlin.core.store.StoreFactory
import com.arkivanov.mvikotlin.extensions.coroutines.CoroutineExecutor
import com.pp.food.app.domain.address.DeliveryAddress
import com.pp.food.app.domain.address.DeliveryAddressRepository
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

interface AddressListStore : Store<AddressListStore.Intent, AddressListStore.State, AddressListStore.Label> {
    sealed interface Intent {
        data object AddAddress : Intent
        data class SelectActive(val id: Long) : Intent
        data class Delete(val id: Long) : Intent
    }

    data class State(
        val addresses: List<DeliveryAddress> = emptyList(),
        val canAdd: Boolean = true,
        val error: String? = null,
    )

    sealed interface Label {
        data object OpenPicker : Label
        data object NavigateHome : Label
    }
}

class AddressListStoreFactory(
    private val storeFactory: StoreFactory,
    private val deliveryAddressRepository: DeliveryAddressRepository,
) {
    fun create(): AddressListStore =
        object :
            AddressListStore,
            Store<AddressListStore.Intent, AddressListStore.State, AddressListStore.Label> by storeFactory.create(
                name = "AddressListStore",
                initialState = AddressListStore.State(),
                bootstrapper = SimpleBootstrapper(Action.Init),
                executorFactory = ::ExecutorImpl,
                reducer = ReducerImpl,
            ) {}

    private sealed interface Action {
        data object Init : Action
    }

    private sealed interface Msg {
        data class Loaded(val addresses: List<DeliveryAddress>) : Msg
        data class Error(val message: String?) : Msg
    }

    private inner class ExecutorImpl :
        CoroutineExecutor<AddressListStore.Intent, Action, AddressListStore.State, Msg, AddressListStore.Label>() {
        override fun executeAction(action: Action) {
            when (action) {
                Action.Init -> observeAddresses()
            }
        }

        override fun executeIntent(intent: AddressListStore.Intent) {
            when (intent) {
                AddressListStore.Intent.AddAddress -> onAddAddress()
                is AddressListStore.Intent.SelectActive -> onSelectActive(intent.id)
                is AddressListStore.Intent.Delete -> onDelete(intent.id)
            }
        }

        private fun observeAddresses() {
            scope.launch {
                deliveryAddressRepository.observeAll().collectLatest { list ->
                    dispatch(Msg.Loaded(list))
                }
            }
        }

        private fun onAddAddress() {
            if (state().canAdd) {
                publish(AddressListStore.Label.OpenPicker)
            } else {
                dispatch(Msg.Error("Можно сохранить не больше 10 адресов"))
            }
        }

        private fun onSelectActive(id: Long) {
            scope.launch {
                runCatching { deliveryAddressRepository.setActive(id) }
                    .onSuccess { publish(AddressListStore.Label.NavigateHome) }
                    .onFailure { dispatch(Msg.Error(it.message ?: "Не удалось выбрать адрес")) }
            }
        }

        private fun onDelete(id: Long) {
            scope.launch {
                runCatching { deliveryAddressRepository.delete(id) }
                    .onFailure { dispatch(Msg.Error(it.message ?: "Не удалось удалить адрес")) }
            }
        }
    }

    private object ReducerImpl : Reducer<AddressListStore.State, Msg> {
        override fun AddressListStore.State.reduce(msg: Msg): AddressListStore.State =
            when (msg) {
                is Msg.Loaded ->
                    copy(
                        addresses = msg.addresses,
                        canAdd = msg.addresses.size < 10,
                        error = null,
                    )
                is Msg.Error -> copy(error = msg.message)
            }
    }
}
