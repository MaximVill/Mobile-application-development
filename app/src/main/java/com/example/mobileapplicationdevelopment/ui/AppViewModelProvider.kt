package com.example.mobileapplicationdevelopment.ui

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.mobileapplicationdevelopment.TasksApplication
import com.example.mobileapplicationdevelopment.ui.home.HomeViewModel

/**
 * Provides Factory to create instances of ViewModels for the entire Tasks app.
 */
object AppViewModelProvider {
    val Factory = viewModelFactory {
        initializer {
            val app = tasksApplication()
            HomeViewModel(
                tasksRepository = app.container.tasksRepository,
                userPreferencesRepository = app.container.userPreferencesRepository
            )
        }
    }
}

fun CreationExtras.tasksApplication(): TasksApplication =
    (this[AndroidViewModelFactory.APPLICATION_KEY] as TasksApplication)
