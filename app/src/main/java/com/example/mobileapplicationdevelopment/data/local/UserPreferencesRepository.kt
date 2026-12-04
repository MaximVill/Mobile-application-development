package com.example.mobileapplicationdevelopment.data.local

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

/**
 * User preferences and cache metadata persisted in DataStore.
 */
data class UserPreferences(
    val lastSearchQuery: String = "",
    val customRawgApiKey: String = "",
    val lastGamesSyncAt: Long = 0L
)

/**
 * Repository managing [DataStore] preferences for search state, API key override, and sync timestamps.
 */
class UserPreferencesRepository(
    private val dataStore: DataStore<Preferences>
) {

    val userPreferencesFlow: Flow<UserPreferences> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            UserPreferences(
                lastSearchQuery = prefs[LAST_SEARCH_QUERY].orEmpty(),
                customRawgApiKey = prefs[CUSTOM_RAWG_API_KEY].orEmpty(),
                lastGamesSyncAt = prefs[LAST_GAMES_SYNC_AT] ?: 0L
            )
        }

    suspend fun saveLastSearchQuery(query: String) {
        dataStore.edit { prefs ->
            prefs[LAST_SEARCH_QUERY] = query
        }
    }

    suspend fun saveCustomRawgApiKey(apiKey: String) {
        dataStore.edit { prefs ->
            prefs[CUSTOM_RAWG_API_KEY] = apiKey.trim()
        }
    }

    suspend fun updateLastGamesSync(timestamp: Long) {
        dataStore.edit { prefs ->
            prefs[LAST_GAMES_SYNC_AT] = timestamp
        }
    }

    private companion object {
        val LAST_SEARCH_QUERY = stringPreferencesKey("last_search_query")
        val CUSTOM_RAWG_API_KEY = stringPreferencesKey("custom_rawg_api_key")
        val LAST_GAMES_SYNC_AT = longPreferencesKey("last_games_sync_at")
    }
}
