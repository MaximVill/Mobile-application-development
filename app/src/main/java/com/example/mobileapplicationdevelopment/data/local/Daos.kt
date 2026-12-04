package com.example.mobileapplicationdevelopment.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface GameDao {
    @Query("SELECT * FROM games ORDER BY isFavorite DESC, cachedAt DESC")
    fun observeGames(): Flow<List<GameEntity>>

    @Query("SELECT * FROM games WHERE isFavorite = 1 ORDER BY name ASC")
    fun observeFavorites(): Flow<List<GameEntity>>

    @Query("SELECT * FROM games WHERE id = :gameId")
    fun observeGameById(gameId: Int): Flow<GameEntity?>

    @Query("SELECT * FROM games WHERE id = :gameId")
    suspend fun getGameById(gameId: Int): GameEntity?

    @Query("SELECT id FROM games WHERE isFavorite = 1")
    suspend fun getFavoriteIds(): List<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertGames(games: List<GameEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertGame(game: GameEntity)

    @Query("UPDATE games SET isFavorite = :isFavorite WHERE id = :gameId")
    suspend fun updateFavorite(gameId: Int, isFavorite: Boolean)

    @Query("DELETE FROM games WHERE isFavorite = 0")
    suspend fun clearNonFavorites()
}

@Dao
interface DealDao {
    @Query("SELECT * FROM deals ORDER BY savingsPercent DESC, title ASC")
    fun observeDeals(): Flow<List<DealEntity>>

    @Query("SELECT MAX(cachedAt) FROM deals")
    suspend fun getLatestCachedAt(): Long?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(deals: List<DealEntity>)

    @Query("DELETE FROM deals")
    suspend fun clearAll()

    @Transaction
    suspend fun replaceAllDeals(deals: List<DealEntity>) {
        clearAll()
        if (deals.isNotEmpty()) {
            insertAll(deals)
        }
    }
}

@Dao
interface NewsDao {
    @Query("SELECT * FROM news ORDER BY cachedAt DESC")
    fun observeNews(): Flow<List<NewsEntity>>

    @Query("SELECT MAX(cachedAt) FROM news")
    suspend fun getLatestCachedAt(): Long?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<NewsEntity>)

    @Query("DELETE FROM news")
    suspend fun clearAll()

    @Transaction
    suspend fun replaceAllNews(items: List<NewsEntity>) {
        clearAll()
        if (items.isNotEmpty()) {
            insertAll(items)
        }
    }
}

@Dao
interface GiveawayDao {
    @Query("SELECT * FROM giveaways ORDER BY cachedAt DESC")
    fun observeGiveaways(): Flow<List<GiveawayEntity>>

    @Query("SELECT MAX(cachedAt) FROM giveaways")
    suspend fun getLatestCachedAt(): Long?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<GiveawayEntity>)

    @Query("DELETE FROM giveaways")
    suspend fun clearAll()

    @Transaction
    suspend fun replaceAllGiveaways(items: List<GiveawayEntity>) {
        clearAll()
        if (items.isNotEmpty()) {
            insertAll(items)
        }
    }
}
