package com.example.mobileapplicationdevelopment.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Response wrapper for RAWG `/games` endpoint.
 */
@Serializable
data class RawgGamesResponseDto(
    val count: Int = 0,
    val results: List<RawgGameDto> = emptyList()
)

/**
 * Game summary item returned by RAWG search/list endpoints.
 */
@Serializable
data class RawgGameDto(
    val id: Int,
    val name: String,
    val released: String? = null,
    @SerialName("background_image")
    val backgroundImage: String? = null,
    val rating: Double = 0.0,
    val metacritic: Int? = null,
    val genres: List<RawgGenreDto> = emptyList(),
    val platforms: List<RawgPlatformWrapperDto> = emptyList()
)

/**
 * Detailed game information returned by RAWG `/games/{id}` endpoint.
 */
@Serializable
data class RawgGameDetailDto(
    val id: Int,
    val name: String,
    @SerialName("description_raw")
    val descriptionRaw: String? = null,
    val released: String? = null,
    @SerialName("background_image")
    val backgroundImage: String? = null,
    val rating: Double = 0.0,
    val metacritic: Int? = null,
    val website: String? = null,
    val genres: List<RawgGenreDto> = emptyList(),
    val platforms: List<RawgPlatformWrapperDto> = emptyList(),
    val developers: List<RawgDeveloperDto> = emptyList()
)

@Serializable
data class RawgGenreDto(
    val id: Int = 0,
    val name: String
)

@Serializable
data class RawgPlatformWrapperDto(
    val platform: RawgPlatformDto
)

@Serializable
data class RawgPlatformDto(
    val id: Int = 0,
    val name: String
)

@Serializable
data class RawgDeveloperDto(
    val id: Int = 0,
    val name: String
)
