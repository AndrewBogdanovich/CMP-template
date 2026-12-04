package com.pp.food.app.domain.catalog

enum class RetailPlaceSlug(val value: String) {
    Evroopt("evroopt"),
    EvrooptSuper("evroopt_super"),
    ;

    companion object {
        fun fromValue(raw: String): RetailPlaceSlug? =
            entries.firstOrNull { it.value == raw }
    }
}
