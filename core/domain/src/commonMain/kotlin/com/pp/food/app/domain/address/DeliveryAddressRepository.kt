package com.pp.food.app.domain.address

import kotlinx.coroutines.flow.Flow

interface DeliveryAddressRepository {
    fun observeAll(): Flow<List<DeliveryAddress>>
    fun observeActive(): Flow<DeliveryAddress?>
    suspend fun count(): Int
    suspend fun saveAsActive(draft: NewDeliveryAddress): DeliveryAddress
    suspend fun setActive(id: Long)
    suspend fun delete(id: Long)
}
