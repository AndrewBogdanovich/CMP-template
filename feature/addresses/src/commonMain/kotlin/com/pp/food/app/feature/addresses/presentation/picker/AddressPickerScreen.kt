package com.pp.food.app.feature.addresses.presentation.picker

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pp.food.app.domain.address.GeoPoint
import kotlinx.coroutines.flow.collectLatest
import org.koin.compose.viewmodel.koinViewModel
import org.maplibre.compose.camera.CameraPosition
import org.maplibre.compose.camera.rememberCameraState
import org.maplibre.compose.map.MaplibreMap
import org.maplibre.compose.style.BaseStyle
import org.maplibre.compose.util.ClickResult
import org.maplibre.spatialk.geojson.Position

private const val OPEN_FREE_MAP_STYLE = "https://tiles.openfreemap.org/styles/liberty"

@Composable
fun AddressPickerScreen(
    onNavigateHome: () -> Unit,
    viewModel: AddressPickerViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.labels.collectLatest { label ->
            when (label) {
                AddressPickerStore.Label.NavigateHome -> onNavigateHome()
            }
        }
    }

    val cameraState = rememberCameraState(
        firstPosition = CameraPosition(
            target = Position(longitude = state.pin.longitude, latitude = state.pin.latitude),
            zoom = 14.0,
        ),
    )

    LaunchedEffect(state.cameraEpoch) {
        cameraState.animateTo(
            CameraPosition(
                target = Position(longitude = state.pin.longitude, latitude = state.pin.latitude),
                zoom = 15.0,
            ),
        )
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Выбор адреса", style = MaterialTheme.typography.headlineSmall)
        OutlinedTextField(
            value = state.query,
            onValueChange = { viewModel.onIntent(AddressPickerStore.Intent.QueryChanged(it)) },
            modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
            singleLine = true,
            label = { Text("Поиск адреса в Беларуси") },
        )
        if (state.suggestions.isNotEmpty()) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .padding(top = 4.dp),
            ) {
                items(state.suggestions, key = { it.label + it.point.latitude + it.point.longitude }) { item ->
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                viewModel.onIntent(AddressPickerStore.Intent.SuggestionSelected(item))
                            }
                            .padding(horizontal = 4.dp, vertical = 10.dp),
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(vertical = 12.dp),
        ) {
            MaplibreMap(
                modifier = Modifier.fillMaxSize(),
                baseStyle = BaseStyle.Uri(OPEN_FREE_MAP_STYLE),
                cameraState = cameraState,
                onMapClick = { position, _ ->
                    viewModel.onIntent(
                        AddressPickerStore.Intent.PinChanged(
                            point = GeoPoint(
                                latitude = position.latitude,
                                longitude = position.longitude,
                            ),
                            resolveAddress = true,
                        ),
                    )
                    ClickResult.Consume
                },
            )
            Text(
                text = "📍",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.align(Alignment.Center),
            )
        }
        TextButton(
            onClick = {
                val target = cameraState.position.target
                viewModel.onIntent(
                    AddressPickerStore.Intent.PinChanged(
                        point = GeoPoint(latitude = target.latitude, longitude = target.longitude),
                        resolveAddress = true,
                    ),
                )
            },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Взять точку с центра карты")
        }

        Text(
            text = buildString {
                append("Город: ${state.city ?: "—"}")
                append('\n')
                append("Улица: ${state.street ?: "—"}")
                append('\n')
                append("Дом: ${state.house ?: "—"}")
                append('\n')
                append("Корпус: ${state.building ?: "—"}")
                append('\n')
                append(
                    "Точка: ${state.pin.latitude.toString().replace(',', '.')}, " +
                        state.pin.longitude.toString().replace(',', '.'),
                )
            },
            style = MaterialTheme.typography.bodyMedium,
        )
        if (state.isResolving) {
            Text("Определяем адрес…", style = MaterialTheme.typography.bodySmall)
        }
        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Text(
            text = "Карта: OpenFreeMap / OpenStreetMap · Поиск: Photon",
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(top = 4.dp),
        )
        Button(
            onClick = { viewModel.onIntent(AddressPickerStore.Intent.Save) },
            enabled = state.canSave,
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
        ) {
            Text(if (state.isSaving) "Сохранение…" else "Сохранить")
        }
    }
}
