package com.pp.food.app.data.address

import com.pp.food.app.data.log.AppLogger
import com.pp.food.app.domain.DomainDispatchers
import com.pp.food.app.domain.address.AddressSuggestion
import com.pp.food.app.domain.address.GeoPoint
import com.pp.food.app.domain.address.GeocodingRepository
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpHeaders
import io.ktor.http.isSuccess
import kotlinx.coroutines.withContext

class GeocodingRepositoryImpl(
    private val httpClient: HttpClient,
    private val dispatchers: DomainDispatchers,
) : GeocodingRepository {
    override suspend fun suggest(query: String, bias: GeoPoint?): List<AddressSuggestion> =
        withContext(dispatchers.io) {
            val trimmed = query.trim()
            if (trimmed.length < 3) return@withContext emptyList()
            val response = httpClient.get("$PHOTON_BASE/api/") {
                header(HttpHeaders.UserAgent, USER_AGENT)
                parameter("q", trimmed)
                parameter("countrycode", "BY")
                parameter("limit", 8)
                if (bias != null) {
                    parameter("lat", formatCoord(bias.latitude))
                    parameter("lon", formatCoord(bias.longitude))
                }
            }
            if (!response.status.isSuccess()) {
                AppLogger.e("Photon suggest failed: HTTP ${response.status}, ${response.bodyAsText()}")
                return@withContext emptyList()
            }
            val parsed: PhotonResponse = response.body()
            parsed.features.mapNotNull { feature ->
                feature.toSuggestion()?.takeIf { suggestion ->
                    suggestion.countryCode == null || suggestion.countryCode == "BY"
                }
            }
        }

    override suspend fun reverse(point: GeoPoint): AddressSuggestion? =
        withContext(dispatchers.io) {
            if (!isLikelyBelarus(point)) {
                AppLogger.i("Reverse skipped, point outside BY bbox: ${formatCoord(point.latitude)}, ${formatCoord(point.longitude)}")
                return@withContext null
            }

            val photon = reversePhoton(point)
            if (photon != null) return@withContext photon

            // Photon often returns empty for some building-less taps; Nominatim fills gaps.
            reverseNominatim(point)
        }

    private suspend fun reversePhoton(point: GeoPoint): AddressSuggestion? {
        val response = httpClient.get("$PHOTON_BASE/reverse") {
            header(HttpHeaders.UserAgent, USER_AGENT)
            parameter("lat", formatCoord(point.latitude))
            parameter("lon", formatCoord(point.longitude))
        }
        if (!response.status.isSuccess()) {
            AppLogger.e("Photon reverse failed: HTTP ${response.status}, ${response.bodyAsText()}")
            return null
        }
        val parsed: PhotonResponse = response.body()
        val suggestion = parsed.features.firstOrNull()?.toSuggestion()
        if (suggestion == null) {
            AppLogger.i(
                "Photon reverse empty at ${formatCoord(point.latitude)}, ${formatCoord(point.longitude)}",
            )
            return null
        }
        return suggestion.takeIf { it.countryCode == null || it.countryCode == "BY" }
    }

    private suspend fun reverseNominatim(point: GeoPoint): AddressSuggestion? {
        val response = httpClient.get("$NOMINATIM_BASE/reverse") {
            header(HttpHeaders.UserAgent, USER_AGENT)
            parameter("lat", formatCoord(point.latitude))
            parameter("lon", formatCoord(point.longitude))
            parameter("format", "json")
            parameter("addressdetails", 1)
        }
        if (!response.status.isSuccess()) {
            AppLogger.e("Nominatim reverse failed: HTTP ${response.status}, ${response.bodyAsText()}")
            return null
        }
        val parsed: NominatimReverseResponse = response.body()
        val address = parsed.address ?: return null
        val country = address.countryCode?.uppercase()
        if (country != null && country != "BY") return null
        val city = address.city ?: address.town ?: address.village ?: address.municipality
        val street = address.road
        val house = address.houseNumber
        val lat = parsed.lat?.toDoubleOrNull() ?: point.latitude
        val lon = parsed.lon?.toDoubleOrNull() ?: point.longitude
        return AddressSuggestion(
            label = parsed.displayName
                ?: listOfNotNull(street, house, city).joinToString(", "),
            city = city,
            street = street,
            house = house,
            building = null,
            point = GeoPoint(latitude = lat, longitude = lon),
            countryCode = country ?: "BY",
        )
    }

    private fun isLikelyBelarus(point: GeoPoint): Boolean =
        point.latitude in 51.2..56.2 && point.longitude in 23.1..32.8

    private fun formatCoord(value: Double): String =
        value.toString().replace(',', '.')

    private companion object {
        const val PHOTON_BASE = "https://photon.komoot.io"
        const val NOMINATIM_BASE = "https://nominatim.openstreetmap.org"
        const val USER_AGENT = "FoodApp/1.0 (delivery-addresses; CMP)"
    }
}
