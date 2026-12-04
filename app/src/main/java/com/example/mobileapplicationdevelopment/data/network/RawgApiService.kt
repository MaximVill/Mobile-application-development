package com.example.mobileapplicationdevelopment.data.network

import com.example.mobileapplicationdevelopment.data.model.RawgGameDetailDto
import com.example.mobileapplicationdevelopment.data.model.RawgGamesResponseDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Retrofit API service for RAWG Video Games Database.
 */
interface RawgApiService {

    @GET("games")
    suspend fun searchGames(
        @Query("key") apiKey: String,
        @Query("search") query: String? = null,
        @Query("ordering") ordering: String? = null,
        @Query("page_size") pageSize: Int = DEFAULT_PAGE_SIZE
    ): RawgGamesResponseDto

    @GET("games/{id}")
    suspend fun getGameDetails(
        @Path("id") gameId: Int,
        @Query("key") apiKey: String
    ): RawgGameDetailDto

    companion object {
        const val BASE_URL = "https://api.rawg.io/api/"
        const val DEFAULT_PAGE_SIZE = 20
    }
}
