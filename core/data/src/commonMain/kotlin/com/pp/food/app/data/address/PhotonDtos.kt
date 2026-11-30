package com.pp.food.app.data.address

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class PhotonResponse(
    val features: List<PhotonFeature> = emptyList(),
)

@Serializable
internal data class PhotonFeature(
    val geometry: PhotonGeometry? = null,
    val properties: PhotonProperties? = null,
)

@Serializable
internal data class PhotonGeometry(
    val coordinates: List<Double> = emptyList(),
)

@Serializable
internal data class PhotonProperties(
    val name: String? = null,
    val street: String? = null,
    val housenumber: String? = null,
    val city: String? = null,
    val locality: String? = null,
    val district: String? = null,
    val town: String? = null,
    val village: String? = null,
    val country: String? = null,
    @SerialName("countrycode") val countryCode: String? = null,
    val type: String? = null,
    val osm_value: String? = null,
)
