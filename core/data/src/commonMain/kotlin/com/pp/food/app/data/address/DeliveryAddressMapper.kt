package com.pp.food.app.data.address

import com.pp.food.app.data.db.Delivery_address
import com.pp.food.app.domain.address.DeliveryAddress

internal fun Delivery_address.toDomain(): DeliveryAddress =
    DeliveryAddress(
        id = id,
        city = city,
        street = street,
        house = house,
        building = building?.takeIf { it.isNotBlank() },
        latitude = latitude,
        longitude = longitude,
        isActive = is_active != 0L,
        createdAtEpochMs = created_at_epoch_ms,
    )
