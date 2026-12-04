package com.example.mobileapplicationdevelopment.data.model

/**
 * Parsed gaming news item from RSS feed.
 */
data class NewsItemDto(
    val title: String,
    val link: String,
    val pubDate: String = "",
    val source: String = ""
)

/**
 * Parsed free game giveaway item.
 */
data class GiveawayItemDto(
    val title: String,
    val link: String
)
