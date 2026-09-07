package com.template.app.feature.example

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.koin.compose.viewmodel.koinViewModel

/** Example screen: renders the three states a repository-backed screen typically has. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExampleScreen(viewModel: ExampleViewModel = koinViewModel()) {
    val state by viewModel.uiState.collectAsState()

    Scaffold(topBar = { TopAppBar(title = { Text("Example") }) }) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp)) {
            when (val s = state) {
                is ExampleUiState.Loading -> CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                )
                is ExampleUiState.Success -> Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    s.lastUpdatedAt?.let { Text("Last updated: $it", style = MaterialTheme.typography.bodySmall) }
                    Button(onClick = viewModel::refresh) { Text("Refresh") }
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(s.items) { item -> Text(item.content, style = MaterialTheme.typography.bodyMedium) }
                    }
                }
                is ExampleUiState.Error -> Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text("Couldn't refresh: ${s.message}")
                    Button(onClick = viewModel::refresh) { Text("Retry") }
                }
            }
        }
    }
}
