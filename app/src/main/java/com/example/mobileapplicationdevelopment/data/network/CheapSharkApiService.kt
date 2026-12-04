package com.example.mobileapplicationdevelopment.data.network

import com.example.mobileapplicationdevelopment.data.model.CheapSharkDealDto
import com.example.mobileapplicationdevelopment.data.model.CheapSharkGameDealsResponseDto
import com.example.mobileapplicationdevelopment.data.model.CheapSharkGameSearchDto
import com.example.mobileapplicationdevelopment.data.model.CheapSharkStoreDto
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Retrofit API service for CheapShark price comparison and deals.
 */
interface CheapSharkApiService {

    @GET("games")
    suspend fun searchGamesByTitle(
        @Query("title") title: String
    ): List<CheapSharkGameSearchDto>

    @GET("games")
    suspend fun getGameDeals(
        @Query("id") gameId: String
    ): CheapSharkGameDealsResponseDto

    @GET("deals")
    suspend fun getTopDeals(
        @Query("sortBy") sortBy: String = DEFAULT_SORT_BY,
        @Query("pageSize") pageSize: Int = DEFAULT_PAGE_SIZE,
        @Query("title") title: String? = null
    ): List<CheapSharkDealDto>

    @GET("stores")
    suspend fun getStores(): List<CheapSharkStoreDto>

    companion object {
        const val BASE_URL = "https://www.cheapshark.com/api/1.0/"
        const val DEAL_REDIRECT_PREFIX = "https://www.cheapshark.com/redirect?dealID="
        const val DEFAULT_SORT_BY = "Savings"
        const val DEFAULT_PAGE_SIZE = 25
    }
}
