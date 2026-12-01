package com.pp.food.app.feature.home.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.flow.collectLatest
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun HomeScreen(
    onOpenAddressList: () -> Unit,
    onOpenCatalog: () -> Unit,
    viewModel: HomeViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.labels.collectLatest { label ->
            when (label) {
                HomeStore.Label.OpenAddressList -> onOpenAddressList()
                HomeStore.Label.OpenCatalog -> onOpenCatalog()
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = if (state.hasActiveAddress) {
                "Текущий адрес: ${state.currentAddressLine}"
            } else {
                "Адрес не выбран"
            },
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.fillMaxWidth(),
        )
        Button(
            onClick = { viewModel.onIntent(HomeStore.Intent.OpenAddresses) },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Адреса доставки")
        }
        Button(
            onClick = { viewModel.onIntent(HomeStore.Intent.OpenCatalog) },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Евроопт")
        }
    }
}
