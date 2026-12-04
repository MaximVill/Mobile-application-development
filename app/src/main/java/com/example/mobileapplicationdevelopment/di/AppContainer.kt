package com.example.mobileapplicationdevelopment.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import com.example.mobileapplicationdevelopment.data.local.GameAssistantDatabase
import com.example.mobileapplicationdevelopment.data.local.UserPreferencesRepository
import com.example.mobileapplicationdevelopment.data.network.CheapSharkApiService
import com.example.mobileapplicationdevelopment.data.network.GiveawaysRemoteDataSource
import com.example.mobileapplicationdevelopment.data.network.NewsRemoteDataSource
import com.example.mobileapplicationdevelopment.data.network.RawgApiService
import com.example.mobileapplicationdevelopment.data.repository.DealsRepository
import com.example.mobileapplicationdevelopment.data.repository.FeedRepository
import com.example.mobileapplicationdevelopment.data.repository.GameRepository
import com.example.mobileapplicationdevelopment.data.repository.OfflineFirstDealsRepository
import com.example.mobileapplicationdevelopment.data.repository.OfflineFirstFeedRepository
import com.example.mobileapplicationdevelopment.data.repository.OfflineFirstGameRepository
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

private const val USER_PREFERENCES_NAME = "game_assistant_preferences"

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = USER_PREFERENCES_NAME
)

/**
 * Dependency injection container for the Game Assistant application.
 */
interface AppContainer {
    val gameRepository: GameRepository
    val dealsRepository: DealsRepository
    val feedRepository: FeedRepository
    val userPreferencesRepository: UserPreferencesRepository
}

/**
 * Default [AppContainer] providing Retrofit services, Room database, DataStore, and repositories.
 */
class AppDataContainer(private val context: Context) : AppContainer {

    private val json: Json by lazy {
        Json { ignoreUnknownKeys = true }
    }

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor { chain ->
                val original = chain.request()
                val request = if (original.header("User-Agent") == null) {
                    original.newBuilder()
                        .header("User-Agent", APP_USER_AGENT)
                        .build()
                } else {
                    original
                }
                chain.proceed(request)
            }
            .connectTimeout(NETWORK_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(NETWORK_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .build()
    }

    private val rawgApiService: RawgApiService by lazy {
        Retrofit.Builder()
            .baseUrl(RawgApiService.BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(RawgApiService::class.java)
    }

    private val cheapSharkApiService: CheapSharkApiService by lazy {
        Retrofit.Builder()
            .baseUrl(CheapSharkApiService.BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(CheapSharkApiService::class.java)
    }

    private val newsRemoteDataSource: NewsRemoteDataSource by lazy {
        NewsRemoteDataSource(okHttpClient = okHttpClient)
    }

    private val giveawaysRemoteDataSource: GiveawaysRemoteDataSource by lazy {
        GiveawaysRemoteDataSource(okHttpClient = okHttpClient)
    }

    private val database: GameAssistantDatabase by lazy {
        GameAssistantDatabase.getDatabase(context)
    }

    override val userPreferencesRepository: UserPreferencesRepository by lazy {
        UserPreferencesRepository(context.dataStore)
    }

    override val gameRepository: GameRepository by lazy {
        OfflineFirstGameRepository(
            rawgApiService = rawgApiService,
            cheapSharkApiService = cheapSharkApiService,
            gameDao = database.gameDao(),
            userPreferencesRepository = userPreferencesRepository
        )
    }

    override val dealsRepository: DealsRepository by lazy {
        OfflineFirstDealsRepository(
            cheapSharkApiService = cheapSharkApiService,
            dealDao = database.dealDao()
        )
    }

    override val feedRepository: FeedRepository by lazy {
        OfflineFirstFeedRepository(
            newsRemoteDataSource = newsRemoteDataSource,
            giveawaysRemoteDataSource = giveawaysRemoteDataSource,
            newsDao = database.newsDao(),
            giveawayDao = database.giveawayDao()
        )
    }

    private companion object {
        const val NETWORK_TIMEOUT_SECONDS = 10L
        const val APP_USER_AGENT = "GameAssistantAndroid/1.0 (MobileApp)"
    }
}
