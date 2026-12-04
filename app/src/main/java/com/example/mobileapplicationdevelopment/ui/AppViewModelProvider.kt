package com.example.mobileapplicationdevelopment.ui

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.mobileapplicationdevelopment.GameAssistantApplication
import com.example.mobileapplicationdevelopment.ui.deals.DealsViewModel
import com.example.mobileapplicationdevelopment.ui.feed.FeedViewModel
import com.example.mobileapplicationdevelopment.ui.gamedetail.GameDetailViewModel
import com.example.mobileapplicationdevelopment.ui.games.GamesViewModel

/**
 * Provides Factory to create ViewModel instances for the entire Game Assistant app.
 */
object AppViewModelProvider {
    val Factory = viewModelFactory {
        initializer {
            val app = gameAssistantApplication()
            GamesViewModel(
                gameRepository = app.container.gameRepository,
                userPreferencesRepository = app.container.userPreferencesRepository
            )
        }

        initializer {
            GameDetailViewModel(
                savedStateHandle = this.createSavedStateHandle(),
                gameRepository = gameAssistantApplication().container.gameRepository
            )
        }

        initializer {
            DealsViewModel(
                dealsRepository = gameAssistantApplication().container.dealsRepository
            )
        }

        initializer {
            val app = gameAssistantApplication()
            FeedViewModel(
                feedRepository = app.container.feedRepository,
                userPreferencesRepository = app.container.userPreferencesRepository
            )
        }
    }
}

fun CreationExtras.gameAssistantApplication(): GameAssistantApplication =
    (this[AndroidViewModelFactory.APPLICATION_KEY] as GameAssistantApplication)
