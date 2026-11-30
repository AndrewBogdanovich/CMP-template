package com.pp.food.app.data.address

import com.pp.food.app.domain.address.AddressSuggestion
import com.pp.food.app.domain.address.GeoPoint

internal fun PhotonFeature.toSuggestion(): AddressSuggestion? {
    val coords = geometry?.coordinates ?: return null
    if (coords.size < 2) return null
    val lon = coords[0]
    val lat = coords[1]
    val props = properties ?: return null
    val city = props.city
        ?: props.town
        ?: props.village
        ?: props.locality
        ?: props.district
    val street = props.street
        ?: props.name?.takeIf {
            props.type.equals("street", ignoreCase = true) ||
                props.osm_value.equals("residential", ignoreCase = true) ||
                props.street == null
        }
    val house = props.housenumber
    val label = buildList {
        street?.let { add(it) }
        house?.let { add(it) }
        city?.let { add(it) }
        if (isEmpty()) props.name?.let { add(it) }
    }.joinToString(", ").ifBlank { "${lat}, ${lon}" }

    return AddressSuggestion(
        label = label,
        city = city,
        street = street ?: props.name,
        house = house,
        building = null,
        point = GeoPoint(latitude = lat, longitude = lon),
        countryCode = props.countryCode?.uppercase(),
    )
}
