package com.example.mobileapplicationdevelopment.data.repository

import com.example.mobileapplicationdevelopment.BuildConfig
import com.example.mobileapplicationdevelopment.data.local.DealEntity
import com.example.mobileapplicationdevelopment.data.local.GameDao
import com.example.mobileapplicationdevelopment.data.local.GameEntity
import com.example.mobileapplicationdevelopment.data.local.UserPreferencesRepository
import com.example.mobileapplicationdevelopment.data.model.RawgGameDetailDto
import com.example.mobileapplicationdevelopment.data.model.RawgGameDto
import com.example.mobileapplicationdevelopment.data.network.CheapSharkApiService
import com.example.mobileapplicationdevelopment.data.network.RawgApiService
import com.example.mobileapplicationdevelopment.util.Result
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlin.math.roundToInt

/**
 * Single source of truth for game catalog, details, favorites, and per-game price offers.
 */
interface GameRepository {
    fun observeGames(): Flow<List<GameEntity>>
    fun observeFavorites(): Flow<List<GameEntity>>
    fun observeGameById(gameId: Int): Flow<GameEntity?>
    suspend fun refreshGames(query: String, forceRefresh: Boolean = false): Result<List<GameEntity>>
    suspend fun getGameDetails(gameId: Int, forceRefresh: Boolean = false): Result<GameEntity>
    suspend fun toggleFavorite(gameId: Int)
    suspend fun getPriceOffersForGame(gameTitle: String): Result<List<DealEntity>>
}

class OfflineFirstGameRepository(
    private val rawgApiService: RawgApiService,
    private val cheapSharkApiService: CheapSharkApiService,
    private val gameDao: GameDao,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val clock: () -> Long = { System.currentTimeMillis() }
) : GameRepository {

    override fun observeGames(): Flow<List<GameEntity>> = gameDao.observeGames()

    override fun observeFavorites(): Flow<List<GameEntity>> = gameDao.observeFavorites()

    override fun observeGameById(gameId: Int): Flow<GameEntity?> = gameDao.observeGameById(gameId)

    override suspend fun refreshGames(
        query: String,
        forceRefresh: Boolean
    ): Result<List<GameEntity>> {
        val trimmedQuery = query.trim()
        val prefs = userPreferencesRepository.userPreferencesFlow.first()
        val now = clock()
        val isSameQuery = prefs.lastSearchQuery.equals(trimmedQuery, ignoreCase = true)
        val isCacheFresh = isSameQuery && (now - prefs.lastGamesSyncAt) < CACHE_TTL_MS

        if (!forceRefresh && isCacheFresh) {
            val cached = gameDao.observeGames().first()
            if (cached.isNotEmpty()) {
                return Result.Success(cached)
            }
        }

        val apiKey = resolveRawgApiKey(prefs.customRawgApiKey)
        if (apiKey.isBlank()) {
            return Result.Error("Не задан RAWG API ключ. Добавьте его в local.properties или в настройках.")
        }

        return try {
            val response = rawgApiService.searchGames(
                apiKey = apiKey,
                query = trimmedQuery.ifBlank { null },
                ordering = if (trimmedQuery.isBlank()) DEFAULT_ORDERING else null
            )
            val favoriteIds = gameDao.getFavoriteIds().toSet()
            val entities = response.results.map { dto ->
                dto.toEntity(
                    searchQuery = trimmedQuery,
                    isFavorite = dto.id in favoriteIds,
                    cachedAt = now
                )
            }
            gameDao.clearNonFavorites()
            gameDao.upsertGames(entities)
            userPreferencesRepository.saveLastSearchQuery(trimmedQuery)
            userPreferencesRepository.updateLastGamesSync(now)
            Result.Success(entities)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.Error(
                message = e.localizedMessage ?: "Не удалось загрузить список игр",
                throwable = e
            )
        }
    }

    override suspend fun getGameDetails(gameId: Int, forceRefresh: Boolean): Result<GameEntity> {
        val cached = gameDao.getGameById(gameId)
        val now = clock()
        if (!forceRefresh && cached != null && cached.description.isNotBlank() &&
            (now - cached.cachedAt) < CACHE_TTL_MS
        ) {
            return Result.Success(cached)
        }

        val prefs = userPreferencesRepository.userPreferencesFlow.first()
        val apiKey = resolveRawgApiKey(prefs.customRawgApiKey)
        if (apiKey.isBlank()) {
            return cached?.let { Result.Success(it) }
                ?: Result.Error("Не задан RAWG API ключ.")
        }

        return try {
            val detail = rawgApiService.getGameDetails(gameId = gameId, apiKey = apiKey)
            val entity = detail.toEntity(
                isFavorite = cached?.isFavorite ?: false,
                searchQuery = cached?.searchQuery.orEmpty(),
                cachedAt = now
            )
            gameDao.upsertGame(entity)
            Result.Success(entity)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.Error(
                message = e.localizedMessage ?: "Не удалось загрузить описание игры",
                throwable = e
            )
        }
    }

    override suspend fun toggleFavorite(gameId: Int) {
        val existing = gameDao.getGameById(gameId) ?: return
        gameDao.updateFavorite(gameId, !existing.isFavorite)
    }

    override suspend fun getPriceOffersForGame(gameTitle: String): Result<List<DealEntity>> {
        if (gameTitle.isBlank()) return Result.Success(emptyList())

        return try {
            val storesMap = cheapSharkApiService.getStores()
                .associate { it.storeID to it.storeName }
            val matchedGames = cheapSharkApiService.searchGamesByTitle(gameTitle)
            val firstGame = matchedGames.firstOrNull() ?: return Result.Success(emptyList())
            val dealsResponse = cheapSharkApiService.getGameDeals(firstGame.gameID)
            val now = clock()
            val offers = dealsResponse.deals.map { deal ->
                DealEntity(
                    dealId = deal.dealID,
                    title = dealsResponse.info?.title ?: gameTitle,
                    storeId = deal.storeID,
                    storeName = storesMap[deal.storeID] ?: "Store #${deal.storeID}",
                    gameId = firstGame.gameID,
                    salePrice = deal.price,
                    normalPrice = deal.retailPrice,
                    savingsPercent = deal.savings.toDoubleOrNull()?.roundToInt() ?: 0,
                    thumb = dealsResponse.info?.thumb.orEmpty(),
                    dealUrl = "${CheapSharkApiService.DEAL_REDIRECT_PREFIX}${deal.dealID}",
                    cachedAt = now
                )
            }.sortedBy { it.salePrice.toDoubleOrNull() ?: Double.MAX_VALUE }
            Result.Success(offers)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.Error(
                message = e.localizedMessage ?: "Не удалось получить цены в магазинах",
                throwable = e
            )
        }
    }

    private fun resolveRawgApiKey(customKey: String): String =
        customKey.ifBlank { BuildConfig.RAWG_API_KEY }

    private fun RawgGameDto.toEntity(
        searchQuery: String,
        isFavorite: Boolean,
        cachedAt: Long
    ): GameEntity = GameEntity(
        id = id,
        name = name,
        released = released.orEmpty(),
        backgroundImage = backgroundImage.orEmpty(),
        rating = rating,
        metacritic = metacritic,
        genres = genres.joinToString(", ") { it.name },
        platforms = platforms.joinToString(", ") { it.platform.name },
        isFavorite = isFavorite,
        searchQuery = searchQuery,
        cachedAt = cachedAt
    )

    private fun RawgGameDetailDto.toEntity(
        isFavorite: Boolean,
        searchQuery: String,
        cachedAt: Long
    ): GameEntity = GameEntity(
        id = id,
        name = name,
        released = released.orEmpty(),
        backgroundImage = backgroundImage.orEmpty(),
        rating = rating,
        metacritic = metacritic,
        genres = genres.joinToString(", ") { it.name },
        platforms = platforms.joinToString(", ") { it.platform.name },
        description = descriptionRaw.orEmpty(),
        developers = developers.joinToString(", ") { it.name },
        website = website.orEmpty(),
        isFavorite = isFavorite,
        searchQuery = searchQuery,
        cachedAt = cachedAt
    )

    companion object {
        const val CACHE_TTL_MS = 15 * 60 * 1000L
        private const val DEFAULT_ORDERING = "-added"
    }
}
