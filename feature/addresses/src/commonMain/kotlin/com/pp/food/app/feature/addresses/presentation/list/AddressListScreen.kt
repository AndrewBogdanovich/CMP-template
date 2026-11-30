package com.pp.food.app.feature.addresses.presentation.list

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.flow.collectLatest
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun AddressListScreen(
    onOpenPicker: () -> Unit,
    onNavigateHome: () -> Unit,
    viewModel: AddressListViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.labels.collectLatest { label ->
            when (label) {
                AddressListStore.Label.OpenPicker -> onOpenPicker()
                AddressListStore.Label.NavigateHome -> onNavigateHome()
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Адреса доставки", style = MaterialTheme.typography.headlineSmall)

        if (state.addresses.isEmpty()) {
            Text(
                text = "Пока нет сохранённых адресов",
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(top = 24.dp),
            )
            Button(
                onClick = { viewModel.onIntent(AddressListStore.Intent.AddAddress) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Добавить адрес")
            }
        } else {
            if (state.canAdd) {
                Button(
                    onClick = { viewModel.onIntent(AddressListStore.Intent.AddAddress) },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Добавить адрес")
                }
            } else {
                Text(
                    text = "Достигнут лимит 10 адресов",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(state.addresses, key = { it.id }) { address ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                viewModel.onIntent(AddressListStore.Intent.SelectActive(address.id))
                            }
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(address.displayLine(), style = MaterialTheme.typography.bodyLarge)
                            if (address.isActive) {
                                Text("Активный", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                        TextButton(
                            onClick = {
                                viewModel.onIntent(AddressListStore.Intent.Delete(address.id))
                            },
                        ) {
                            Text("Удалить")
                        }
                    }
                }
            }
        }

        state.error?.let { error ->
            Text(error, color = MaterialTheme.colorScheme.error)
        }
    }
}
