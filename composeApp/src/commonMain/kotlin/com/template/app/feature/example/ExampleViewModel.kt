package com.template.app.feature.example

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

sealed interface ExampleUiState {
    data object Loading : ExampleUiState
    data class Success(val items: List<ExampleItem>, val lastUpdatedAt: Instant?) : ExampleUiState
    data class Error(val message: String) : ExampleUiState
}

/** Example implementation of the ViewModel side of the pattern: loads on init, exposes a single refresh() intent. */
@OptIn(ExperimentalTime::class)
class ExampleViewModel(private val repository: ExampleRepository) : ViewModel() {
    private val _uiState = MutableStateFlow<ExampleUiState>(ExampleUiState.Loading)
    val uiState: StateFlow<ExampleUiState> = _uiState.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        _uiState.value = ExampleUiState.Loading
        viewModelScope.launch {
            repository.refresh().fold(
                onSuccess = {
                    _uiState.value = ExampleUiState.Success(
                        items = repository.observeCached().first(),
                        lastUpdatedAt = repository.lastUpdatedAt.first(),
                    )
                },
                onFailure = { error ->
                    _uiState.value = ExampleUiState.Error(error.message ?: "Unknown error")
                },
            )
        }
    }
}
