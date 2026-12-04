package com.example.mobileapplicationdevelopment.data.repository

import com.example.mobileapplicationdevelopment.data.local.GiveawayDao
import com.example.mobileapplicationdevelopment.data.local.GiveawayEntity
import com.example.mobileapplicationdevelopment.data.local.NewsDao
import com.example.mobileapplicationdevelopment.data.local.NewsEntity
import com.example.mobileapplicationdevelopment.data.network.GiveawaysRemoteDataSource
import com.example.mobileapplicationdevelopment.data.network.NewsRemoteDataSource
import com.example.mobileapplicationdevelopment.util.Result
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

/**
 * Single source of truth for gaming news and active giveaways.
 */
interface FeedRepository {
    fun observeNews(): Flow<List<NewsEntity>>
    fun observeGiveaways(): Flow<List<GiveawayEntity>>
    suspend fun refreshNews(forceRefresh: Boolean = false): Result<List<NewsEntity>>
    suspend fun refreshGiveaways(forceRefresh: Boolean = false): Result<List<GiveawayEntity>>
}

class OfflineFirstFeedRepository(
    private val newsRemoteDataSource: NewsRemoteDataSource,
    private val giveawaysRemoteDataSource: GiveawaysRemoteDataSource,
    private val newsDao: NewsDao,
    private val giveawayDao: GiveawayDao,
    private val clock: () -> Long = { System.currentTimeMillis() }
) : FeedRepository {

    override fun observeNews(): Flow<List<NewsEntity>> = newsDao.observeNews()

    override fun observeGiveaways(): Flow<List<GiveawayEntity>> = giveawayDao.observeGiveaways()

    override suspend fun refreshNews(forceRefresh: Boolean): Result<List<NewsEntity>> {
        val now = clock()
        if (!forceRefresh) {
            val latestCachedAt = newsDao.getLatestCachedAt() ?: 0L
            if (latestCachedAt > 0L && (now - latestCachedAt) < CACHE_TTL_MS) {
                val cached = newsDao.observeNews().first()
                if (cached.isNotEmpty()) {
                    return Result.Success(cached)
                }
            }
        }

        return try {
            val remote = newsRemoteDataSource.getLatestNews()
            val entities = remote.map { item ->
                NewsEntity(
                    link = item.link,
                    title = item.title,
                    pubDate = item.pubDate,
                    source = item.source,
                    cachedAt = now
                )
            }
            newsDao.replaceAllNews(entities)
            Result.Success(entities)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.Error(
                message = e.localizedMessage ?: "Не удалось загрузить новости",
                throwable = e
            )
        }
    }

    override suspend fun refreshGiveaways(forceRefresh: Boolean): Result<List<GiveawayEntity>> {
        val now = clock()
        if (!forceRefresh) {
            val latestCachedAt = giveawayDao.getLatestCachedAt() ?: 0L
            if (latestCachedAt > 0L && (now - latestCachedAt) < CACHE_TTL_MS) {
                val cached = giveawayDao.observeGiveaways().first()
                if (cached.isNotEmpty()) {
                    return Result.Success(cached)
                }
            }
        }

        return try {
            val remote = giveawaysRemoteDataSource.getGiveaways()
            val entities = remote.map { item ->
                GiveawayEntity(
                    link = item.link,
                    title = item.title,
                    cachedAt = now
                )
            }
            giveawayDao.replaceAllGiveaways(entities)
            Result.Success(entities)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.Error(
                message = e.localizedMessage ?: "Не удалось загрузить раздачи",
                throwable = e
            )
        }
    }

    companion object {
        const val CACHE_TTL_MS = 15 * 60 * 1000L
    }
}
