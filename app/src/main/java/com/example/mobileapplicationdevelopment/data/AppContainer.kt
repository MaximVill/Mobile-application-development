package com.example.mobileapplicationdevelopment.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore

private const val TASKS_PREFERENCES_NAME = "tasks_preferences"

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = TASKS_PREFERENCES_NAME
)

/**
 * Dependency container for the Tasks application.
 */
interface AppContainer {
    val tasksRepository: TasksRepository
    val userPreferencesRepository: UserPreferencesRepository
}

/**
 * [AppContainer] implementation providing Room and DataStore repositories.
 */
class AppDataContainer(private val context: Context) : AppContainer {
    override val tasksRepository: TasksRepository by lazy {
        OfflineTasksRepository(TasksDatabase.getDatabase(context).taskDao())
    }

    override val userPreferencesRepository: UserPreferencesRepository by lazy {
        UserPreferencesRepository(context.dataStore)
    }
}
