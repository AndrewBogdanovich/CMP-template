package com.pp.food.app.data.location

import com.pp.food.app.domain.address.DeviceLocationProvider
import com.pp.food.app.domain.address.GeoPoint
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.useContents
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import platform.CoreLocation.CLLocation
import platform.CoreLocation.CLLocationManager
import platform.CoreLocation.CLLocationManagerDelegateProtocol
import platform.CoreLocation.kCLAuthorizationStatusAuthorizedAlways
import platform.CoreLocation.kCLAuthorizationStatusAuthorizedWhenInUse
import platform.CoreLocation.kCLLocationAccuracyHundredMeters
import platform.darwin.NSObject
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue
import kotlin.coroutines.resume

class IosDeviceLocationProvider : DeviceLocationProvider {
    @OptIn(ExperimentalForeignApi::class)
    override suspend fun currentOrNull(): GeoPoint? =
        withTimeoutOrNull(4_000L) {
            suspendCancellableCoroutine { cont ->
                dispatch_async(dispatch_get_main_queue()) {
                    val manager = CLLocationManager()
                    manager.desiredAccuracy = kCLLocationAccuracyHundredMeters
                    val delegate = object : NSObject(), CLLocationManagerDelegateProtocol {
                        override fun locationManager(manager: CLLocationManager, didUpdateLocations: List<*>) {
                            val location = didUpdateLocations.lastOrNull() as? CLLocation
                            manager.stopUpdatingLocation()
                            if (location != null && cont.isActive) {
                                location.coordinate.useContents {
                                    cont.resume(GeoPoint(latitude = latitude, longitude = longitude))
                                }
                            } else if (cont.isActive) {
                                cont.resume(null)
                            }
                        }

                        override fun locationManager(manager: CLLocationManager, didFailWithError: platform.Foundation.NSError) {
                            manager.stopUpdatingLocation()
                            if (cont.isActive) cont.resume(null)
                        }
                    }
                    manager.delegate = delegate
                    cont.invokeOnCancellation {
                        manager.stopUpdatingLocation()
                        manager.delegate = null
                    }
                    val status = CLLocationManager.authorizationStatus()
                    if (
                        status != kCLAuthorizationStatusAuthorizedWhenInUse &&
                        status != kCLAuthorizationStatusAuthorizedAlways
                    ) {
                        manager.requestWhenInUseAuthorization()
                    }
                    manager.requestLocation()
                }
            }
        }
}
