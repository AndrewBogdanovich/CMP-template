package com.pp.food.app.feature.addresses.presentation.picker

import com.arkivanov.mvikotlin.core.store.Reducer
import com.arkivanov.mvikotlin.core.store.SimpleBootstrapper
import com.arkivanov.mvikotlin.core.store.Store
import com.arkivanov.mvikotlin.core.store.StoreFactory
import com.arkivanov.mvikotlin.extensions.coroutines.CoroutineExecutor
import com.pp.food.app.domain.address.AddressRepositoryException
import com.pp.food.app.domain.address.AddressSuggestion
import com.pp.food.app.domain.address.DeliveryAddressRepository
import com.pp.food.app.domain.address.DeviceLocationProvider
import com.pp.food.app.domain.address.GeoPoint
import com.pp.food.app.domain.address.GeocodingRepository
import com.pp.food.app.domain.address.NewDeliveryAddress
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

interface AddressPickerStore : Store<AddressPickerStore.Intent, AddressPickerStore.State, AddressPickerStore.Label> {
    sealed interface Intent {
        data class QueryChanged(val query: String) : Intent
        data class SuggestionSelected(val suggestion: AddressSuggestion) : Intent
        data class PinChanged(val point: GeoPoint, val resolveAddress: Boolean) : Intent
        data object Save : Intent
    }

    data class State(
        val query: String = "",
        val suggestions: List<AddressSuggestion> = emptyList(),
        val pin: GeoPoint = MINSK,
        val city: String? = null,
        val street: String? = null,
        val house: String? = null,
        val building: String? = null,
        val isResolving: Boolean = false,
        val isSaving: Boolean = false,
        val error: String? = null,
        val cameraEpoch: Long = 0L,
    ) {
        val canSave: Boolean
            get() = !city.isNullOrBlank() && !street.isNullOrBlank() && !house.isNullOrBlank() && !isSaving
    }

    sealed interface Label {
        data object NavigateHome : Label
    }

    companion object {
        val MINSK = GeoPoint(latitude = 53.9045, longitude = 27.5615)
    }
}

class AddressPickerStoreFactory(
    private val storeFactory: StoreFactory,
    private val geocodingRepository: GeocodingRepository,
    private val deliveryAddressRepository: DeliveryAddressRepository,
    private val deviceLocationProvider: DeviceLocationProvider,
) {
    fun create(): AddressPickerStore =
        object :
            AddressPickerStore,
            Store<AddressPickerStore.Intent, AddressPickerStore.State, AddressPickerStore.Label> by storeFactory.create(
                name = "AddressPickerStore",
                initialState = AddressPickerStore.State(),
                bootstrapper = SimpleBootstrapper(Action.Init),
                executorFactory = ::ExecutorImpl,
                reducer = ReducerImpl,
            ) {}

    private sealed interface Action {
        data object Init : Action
    }

    private sealed interface Msg {
        data class PinOnly(val point: GeoPoint) : Msg
        data class DraftFromSuggestion(val suggestion: AddressSuggestion) : Msg
        data class Query(val query: String) : Msg
        data class Suggestions(val items: List<AddressSuggestion>) : Msg
        data class Resolving(val value: Boolean) : Msg
        data class Saving(val value: Boolean) : Msg
        data class Error(val message: String?) : Msg
        data class ClearedFields(val point: GeoPoint) : Msg
    }

    private inner class ExecutorImpl :
        CoroutineExecutor<AddressPickerStore.Intent, Action, AddressPickerStore.State, Msg, AddressPickerStore.Label>() {
        private var searchJob: Job? = null
        private var reverseJob: Job? = null
        private var searchGeneration = 0L
        private var reverseGeneration = 0L

        override fun executeAction(action: Action) {
            when (action) {
                Action.Init -> {
                    scope.launch {
                        val location = runCatching { deviceLocationProvider.currentOrNull() }.getOrNull()
                        val start =
                            location?.takeIf {
                                it.latitude in 51.2..56.2 && it.longitude in 23.1..32.8
                            } ?: AddressPickerStore.MINSK
                        dispatch(Msg.PinOnly(start))
                    }
                }
            }
        }

        override fun executeIntent(intent: AddressPickerStore.Intent) {
            when (intent) {
                is AddressPickerStore.Intent.QueryChanged -> {
                    dispatch(Msg.Query(intent.query))
                    searchJob?.cancel()
                    val generation = ++searchGeneration
                    searchJob = scope.launch {
                        delay(300)
                        if (intent.query.trim().length < 3) {
                            if (generation == searchGeneration) {
                                dispatch(Msg.Suggestions(emptyList()))
                            }
                            return@launch
                        }
                        try {
                            val list = geocodingRepository.suggest(intent.query, state().pin)
                            if (generation == searchGeneration) {
                                dispatch(Msg.Suggestions(list))
                                dispatch(
                                    Msg.Error(
                                        if (list.isEmpty()) "Адреса не найдены" else null,
                                    ),
                                )
                            }
                        } catch (cancelled: kotlinx.coroutines.CancellationException) {
                            throw cancelled
                        } catch (_: Exception) {
                            if (generation == searchGeneration) {
                                dispatch(Msg.Suggestions(emptyList()))
                                dispatch(Msg.Error("Не удалось выполнить поиск. Проверьте сеть."))
                            }
                        }
                    }
                }
                is AddressPickerStore.Intent.SuggestionSelected -> {
                    dispatch(Msg.DraftFromSuggestion(intent.suggestion))
                }
                is AddressPickerStore.Intent.PinChanged -> {
                    if (!intent.resolveAddress) {
                        dispatch(Msg.PinOnly(intent.point))
                        return
                    }
                    dispatch(Msg.ClearedFields(intent.point))
                    reverseJob?.cancel()
                    val generation = ++reverseGeneration
                    reverseJob = scope.launch {
                        dispatch(Msg.Resolving(true))
                        runCatching { geocodingRepository.reverse(intent.point) }
                            .onSuccess { suggestion ->
                                if (generation != reverseGeneration) return@onSuccess
                                if (suggestion == null) {
                                    val inBelarus =
                                        intent.point.latitude in 51.2..56.2 &&
                                            intent.point.longitude in 23.1..32.8
                                    dispatch(
                                        Msg.Error(
                                            if (inBelarus) {
                                                "Не удалось определить адрес в этой точке. Попробуйте другую точку или поиск."
                                            } else {
                                                "Точка вне Беларуси. Переместите карту в Беларусь."
                                            },
                                        ),
                                    )
                                } else {
                                    dispatch(Msg.DraftFromSuggestion(suggestion))
                                    dispatch(Msg.Error(null))
                                }
                            }
                            .onFailure {
                                if (generation == reverseGeneration) {
                                    dispatch(Msg.Error("Не удалось определить адрес. Проверьте сеть."))
                                }
                            }
                        if (generation == reverseGeneration) {
                            dispatch(Msg.Resolving(false))
                        }
                    }
                }
                AddressPickerStore.Intent.Save -> {
                    val current = state()
                    if (!current.canSave) {
                        dispatch(Msg.Error("Нужны город, улица и дом"))
                        return
                    }
                    scope.launch {
                        dispatch(Msg.Saving(true))
                        runCatching {
                            deliveryAddressRepository.saveAsActive(
                                NewDeliveryAddress(
                                    city = current.city.orEmpty(),
                                    street = current.street.orEmpty(),
                                    house = current.house.orEmpty(),
                                    building = current.building,
                                    latitude = current.pin.latitude,
                                    longitude = current.pin.longitude,
                                ),
                            )
                        }.onSuccess {
                            publish(AddressPickerStore.Label.NavigateHome)
                        }.onFailure { error ->
                            val message = when (error) {
                                is AddressRepositoryException.LimitReached ->
                                    "Можно сохранить не больше 10 адресов"
                                is AddressRepositoryException.Validation -> error.message
                                else -> error.message ?: "Не удалось сохранить адрес"
                            }
                            dispatch(Msg.Error(message))
                        }
                        dispatch(Msg.Saving(false))
                    }
                }
            }
        }
    }

    private object ReducerImpl : Reducer<AddressPickerStore.State, Msg> {
        override fun AddressPickerStore.State.reduce(msg: Msg): AddressPickerStore.State =
            when (msg) {
                is Msg.PinOnly -> copy(pin = msg.point, cameraEpoch = cameraEpoch + 1, error = null)
                is Msg.ClearedFields ->
                    copy(
                        pin = msg.point,
                        city = null,
                        street = null,
                        house = null,
                        building = null,
                        suggestions = emptyList(),
                        cameraEpoch = cameraEpoch + 1,
                    )
                is Msg.DraftFromSuggestion ->
                    copy(
                        pin = msg.suggestion.point,
                        city = msg.suggestion.city,
                        street = msg.suggestion.street,
                        house = msg.suggestion.house,
                        building = msg.suggestion.building,
                        suggestions = emptyList(),
                        query = msg.suggestion.label,
                        cameraEpoch = cameraEpoch + 1,
                    )
                is Msg.Query -> copy(query = msg.query)
                is Msg.Suggestions -> copy(suggestions = msg.items)
                is Msg.Resolving -> copy(isResolving = msg.value)
                is Msg.Saving -> copy(isSaving = msg.value)
                is Msg.Error -> copy(error = msg.message)
            }
    }
}
