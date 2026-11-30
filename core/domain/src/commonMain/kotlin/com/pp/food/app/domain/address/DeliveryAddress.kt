package com.pp.food.app.domain.address

data class DeliveryAddress(
    val id: Long,
    val city: String,
    val street: String,
    val house: String,
    val building: String?,
    val latitude: Double,
    val longitude: Double,
    val isActive: Boolean,
    val createdAtEpochMs: Long,
) {
    fun displayLine(): String {
        val base = "$city, $street, $house"
        val corpus = building?.takeIf { it.isNotBlank() }
        return if (corpus != null) "$base, корпус $corpus" else base
    }
}
