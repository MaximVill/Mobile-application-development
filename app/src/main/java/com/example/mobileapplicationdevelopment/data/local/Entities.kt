package com.example.mobileapplicationdevelopment.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Cached game record in Room. [isFavorite] is preserved across search cache refreshes.
 */
@Entity(tableName = "games")
data class GameEntity(
    @PrimaryKey
    val id: Int,
    val name: String,
    val released: String,
    val backgroundImage: String,
    val rating: Double,
    val metacritic: Int?,
    val genres: String,
    val platforms: String,
    val description: String = "",
    val developers: String = "",
    val website: String = "",
    val isFavorite: Boolean = false,
    val searchQuery: String = "",
    val cachedAt: Long
)

/**
 * Cached price deal from CheapShark.
 */
@Entity(tableName = "deals")
data class DealEntity(
    @PrimaryKey
    val dealId: String,
    val title: String,
    val storeId: String,
    val storeName: String,
    val gameId: String,
    val salePrice: String,
    val normalPrice: String,
    val savingsPercent: Int,
    val thumb: String,
    val dealUrl: String,
    val cachedAt: Long
)

/**
 * Cached gaming news item from StopGame / PlayGround RSS.
 */
@Entity(tableName = "news")
data class NewsEntity(
    @PrimaryKey
    val link: String,
    val title: String,
    val pubDate: String,
    val source: String,
    val cachedAt: Long
)

/**
 * Cached free game giveaway from FreeSteam.
 */
@Entity(tableName = "giveaways")
data class GiveawayEntity(
    @PrimaryKey
    val link: String,
    val title: String,
    val cachedAt: Long
)
