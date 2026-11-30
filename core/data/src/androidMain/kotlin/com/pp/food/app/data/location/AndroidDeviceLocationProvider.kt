package com.pp.food.app.data.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import android.os.Looper
import com.pp.food.app.domain.address.DeviceLocationProvider
import com.pp.food.app.domain.address.GeoPoint
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume

class AndroidDeviceLocationProvider(
    private val context: Context,
) : DeviceLocationProvider {
    override suspend fun currentOrNull(): GeoPoint? {
        val fine = context.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)
        val coarse = context.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION)
        if (fine != PackageManager.PERMISSION_GRANTED && coarse != PackageManager.PERMISSION_GRANTED) {
            return null
        }
        return withTimeoutOrNull(4_000L) { readLocation() }
    }

    @SuppressLint("MissingPermission")
    private suspend fun readLocation(): GeoPoint? {
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val last = manager.getProviders(true)
            .mapNotNull { provider -> manager.getLastKnownLocation(provider) }
            .maxByOrNull { it.time }
        if (last != null && System.currentTimeMillis() - last.time < 5 * 60_000L) {
            return GeoPoint(last.latitude, last.longitude)
        }
        val provider = when {
            manager.isProviderEnabled(LocationManager.GPS_PROVIDER) -> LocationManager.GPS_PROVIDER
            manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) -> LocationManager.NETWORK_PROVIDER
            else -> return last?.let { GeoPoint(it.latitude, it.longitude) }
        }
        return suspendCancellableCoroutine { cont ->
            val listener = object : android.location.LocationListener {
                override fun onLocationChanged(location: android.location.Location) {
                    manager.removeUpdates(this)
                    if (cont.isActive) {
                        cont.resume(GeoPoint(location.latitude, location.longitude))
                    }
                }
            }
            cont.invokeOnCancellation { manager.removeUpdates(listener) }
            runCatching {
                manager.requestLocationUpdates(provider, 0L, 0f, listener, Looper.getMainLooper())
            }.onFailure {
                if (cont.isActive) cont.resume(last?.let { GeoPoint(it.latitude, it.longitude) })
            }
        }
    }
}
