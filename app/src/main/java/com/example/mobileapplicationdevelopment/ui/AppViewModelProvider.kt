package com.example.mobileapplicationdevelopment.ui

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.mobileapplicationdevelopment.TasksApplication
import com.example.mobileapplicationdevelopment.ui.home.HomeViewModel
import com.example.mobileapplicationdevelopment.ui.task.TaskDetailsViewModel
import com.example.mobileapplicationdevelopment.ui.task.TaskEditViewModel
import com.example.mobileapplicationdevelopment.ui.task.TaskEntryViewModel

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

        initializer {
            TaskEntryViewModel(
                savedStateHandle = this.createSavedStateHandle(),
                tasksRepository = tasksApplication().container.tasksRepository
            )
        }

        initializer {
            TaskDetailsViewModel(
                savedStateHandle = this.createSavedStateHandle(),
                tasksRepository = tasksApplication().container.tasksRepository
            )
        }

        initializer {
            TaskEditViewModel(
                savedStateHandle = this.createSavedStateHandle(),
                tasksRepository = tasksApplication().container.tasksRepository
            )
        }
    }
}

fun CreationExtras.tasksApplication(): TasksApplication =
    (this[AndroidViewModelFactory.APPLICATION_KEY] as TasksApplication)
