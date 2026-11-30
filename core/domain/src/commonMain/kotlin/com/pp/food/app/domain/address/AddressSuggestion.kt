package com.pp.food.app.domain.address

data class AddressSuggestion(
    val label: String,
    val city: String?,
    val street: String?,
    val house: String?,
    val building: String?,
    val point: GeoPoint,
    val countryCode: String?,
)
