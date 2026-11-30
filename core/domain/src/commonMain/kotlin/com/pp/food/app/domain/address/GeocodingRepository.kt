package com.pp.food.app.domain.address

interface GeocodingRepository {
    suspend fun suggest(query: String, bias: GeoPoint?): List<AddressSuggestion>
    suspend fun reverse(point: GeoPoint): AddressSuggestion?
}
