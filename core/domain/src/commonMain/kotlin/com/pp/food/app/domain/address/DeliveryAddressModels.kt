package com.pp.food.app.domain.address

data class NewDeliveryAddress(
    val city: String,
    val street: String,
    val house: String,
    val building: String?,
    val latitude: Double,
    val longitude: Double,
)

sealed class AddressRepositoryException(message: String) : Exception(message) {
    class Validation(message: String) : AddressRepositoryException(message)
    class LimitReached : AddressRepositoryException("Maximum of 10 addresses reached")
    class NotFound : AddressRepositoryException("Address not found")
}
