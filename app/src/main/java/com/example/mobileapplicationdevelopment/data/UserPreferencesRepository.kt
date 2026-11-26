package com.example.mobileapplicationdevelopment.data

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
 * Snapshot of user preferences stored in DataStore.
 */
data class UserPreferences(
    val selectedDateEpochDay: Long? = null,
    val sortOrder: SortOrder = SortOrder.DATE_ASC
)

/**
 * Repository that manages user preferences (last selected date and sort order)
 * using an injected [DataStore] instance.
 */
class UserPreferencesRepository(
    private val dataStore: DataStore<Preferences>
) {
    private companion object {
        val SELECTED_DATE_EPOCH_DAY = longPreferencesKey("selected_date_epoch_day")
        val SORT_ORDER = stringPreferencesKey("sort_order")
    }

    val userPreferencesFlow: Flow<UserPreferences> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            val selectedDate = preferences[SELECTED_DATE_EPOCH_DAY]
            val sortOrderName = preferences[SORT_ORDER]
            val sortOrder = sortOrderName?.let {
                runCatching { SortOrder.valueOf(it) }.getOrDefault(SortOrder.DATE_ASC)
            } ?: SortOrder.DATE_ASC

            UserPreferences(
                selectedDateEpochDay = selectedDate,
                sortOrder = sortOrder
            )
        }

    suspend fun saveSelectedDate(epochDay: Long) {
        dataStore.edit { preferences ->
            preferences[SELECTED_DATE_EPOCH_DAY] = epochDay
        }
    }

    suspend fun saveSortOrder(sortOrder: SortOrder) {
        dataStore.edit { preferences ->
            preferences[SORT_ORDER] = sortOrder.name
        }
    }
}
