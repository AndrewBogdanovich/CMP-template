package com.pp.food.app.data.catalog

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class MenuGoodsRequest(
    val slug: String,
    val latitude: Double? = null,
    val longitude: Double? = null,
)

@Serializable
internal data class MenuGoodsResponse(
    val payload: MenuGoodsPayload? = null,
)

@Serializable
internal data class MenuGoodsPayload(
    val categories: List<MenuCategoryDto> = emptyList(),
)

@Serializable
internal data class GetCategoriesRequest(
    val slug: String,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val categories: List<GetCategorySpec>,
)

@Serializable
internal data class GetCategorySpec(
    val id: Long,
    @SerialName("min_items_count") val minItemsCount: Int,
    @SerialName("max_items_count") val maxItemsCount: Int,
)

@Serializable
internal data class GetCategoriesResponse(
    val categories: List<MenuCategoryDto> = emptyList(),
)

@Serializable
internal data class MenuCategoryDto(
    val id: Long? = null,
    val uid: String? = null,
    val name: String? = null,
    val items: List<MenuItemDto> = emptyList(),
)

@Serializable
internal data class MenuItemDto(
    val id: Long? = null,
    @SerialName("public_id") val publicId: String? = null,
    val uid: String? = null,
    val name: String? = null,
    val price: Int? = null,
    val decimalPrice: String? = null,
    val promoPrice: Int? = null,
    val decimalPromoPrice: String? = null,
    val picture: MenuPictureDto? = null,
)

@Serializable
internal data class MenuPictureDto(
    val url: String? = null,
)
