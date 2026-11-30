package com.pp.food.app.domain.address

interface DeviceLocationProvider {
    suspend fun currentOrNull(): GeoPoint?
}
