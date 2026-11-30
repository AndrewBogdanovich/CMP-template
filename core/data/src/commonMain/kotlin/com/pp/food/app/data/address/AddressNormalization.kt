package com.pp.food.app.data.address

internal fun displayPartOrNull(value: String?): String? {
    val trimmed = value?.trim()?.replace(Regex("\\s+"), " ").orEmpty()
    return trimmed.takeIf { it.isNotEmpty() }
}

internal fun normalizeAddressPart(value: String?): String? =
    displayPartOrNull(value)?.lowercase()
