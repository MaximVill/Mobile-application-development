package com.example.mobileapplicationdevelopment.data.model

import kotlinx.serialization.Serializable

/**
 * Game search item returned by CheapShark `/games?title=...`.
 */
@Serializable
data class CheapSharkGameSearchDto(
    val gameID: String,
    val external: String,
    val cheapest: String,
    val thumb: String? = null
)

/**
 * Detailed deals response returned by CheapShark `/games?id=...`.
 */
@Serializable
data class CheapSharkGameDealsResponseDto(
    val info: CheapSharkGameInfoDto? = null,
    val deals: List<CheapSharkGameDealDto> = emptyList()
)

@Serializable
data class CheapSharkGameInfoDto(
    val title: String,
    val thumb: String? = null
)

@Serializable
data class CheapSharkGameDealDto(
    val storeID: String,
    val dealID: String,
    val price: String,
    val retailPrice: String,
    val savings: String
)

/**
 * Deal item returned by CheapShark `/deals`.
 */
@Serializable
data class CheapSharkDealDto(
    val dealID: String,
    val title: String,
    val storeID: String,
    val gameID: String,
    val salePrice: String,
    val normalPrice: String,
    val savings: String,
    val thumb: String? = null,
    val steamAppID: String? = null
)

/**
 * Store metadata returned by CheapShark `/stores`.
 */
@Serializable
data class CheapSharkStoreDto(
    val storeID: String,
    val storeName: String,
    val isActive: Int = 1
)
