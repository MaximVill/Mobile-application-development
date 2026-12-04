package com.example.mobileapplicationdevelopment.data.repository

import com.example.mobileapplicationdevelopment.data.local.DealDao
import com.example.mobileapplicationdevelopment.data.local.DealEntity
import com.example.mobileapplicationdevelopment.data.network.CheapSharkApiService
import com.example.mobileapplicationdevelopment.util.Result
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlin.math.roundToInt

/**
 * Single source of truth for game deals and store price comparisons.
 */
interface DealsRepository {
    fun observeDeals(): Flow<List<DealEntity>>
    suspend fun refreshDeals(query: String? = null, forceRefresh: Boolean = false): Result<List<DealEntity>>
}

class OfflineFirstDealsRepository(
    private val cheapSharkApiService: CheapSharkApiService,
    private val dealDao: DealDao,
    private val clock: () -> Long = { System.currentTimeMillis() }
) : DealsRepository {

    @Volatile
    private var storesCache: Map<String, String> = emptyMap()

    override fun observeDeals(): Flow<List<DealEntity>> = dealDao.observeDeals()

    override suspend fun refreshDeals(
        query: String?,
        forceRefresh: Boolean
    ): Result<List<DealEntity>> {
        val trimmedQuery = query?.trim().orEmpty()
        val now = clock()

        if (!forceRefresh && trimmedQuery.isBlank()) {
            val latestCachedAt = dealDao.getLatestCachedAt() ?: 0L
            if (latestCachedAt > 0L && (now - latestCachedAt) < CACHE_TTL_MS) {
                val cached = dealDao.observeDeals().first()
                if (cached.isNotEmpty()) {
                    return Result.Success(cached)
                }
            }
        }

        return try {
            val stores = getStoresMap()
            val dealsDto = cheapSharkApiService.getTopDeals(
                title = trimmedQuery.ifBlank { null }
            )
            val entities = dealsDto.map { dto ->
                DealEntity(
                    dealId = dto.dealID,
                    title = dto.title,
                    storeId = dto.storeID,
                    storeName = stores[dto.storeID] ?: "Store #${dto.storeID}",
                    gameId = dto.gameID,
                    salePrice = dto.salePrice,
                    normalPrice = dto.normalPrice,
                    savingsPercent = dto.savings.toDoubleOrNull()?.roundToInt() ?: 0,
                    thumb = dto.thumb.orEmpty(),
                    dealUrl = "${CheapSharkApiService.DEAL_REDIRECT_PREFIX}${dto.dealID}",
                    cachedAt = now
                )
            }
            dealDao.replaceAllDeals(entities)
            Result.Success(entities)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.Error(
                message = e.localizedMessage ?: "Не удалось загрузить скидки",
                throwable = e
            )
        }
    }

    private suspend fun getStoresMap(): Map<String, String> {
        if (storesCache.isNotEmpty()) return storesCache
        val fetched = runCatching { cheapSharkApiService.getStores() }.getOrDefault(emptyList())
        if (fetched.isNotEmpty()) {
            storesCache = fetched.associate { it.storeID to it.storeName }
        }
        return storesCache
    }

    companion object {
        const val CACHE_TTL_MS = 15 * 60 * 1000L
    }
}
