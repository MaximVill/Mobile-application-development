package com.example.mobileapplicationdevelopment.ui.games

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mobileapplicationdevelopment.data.local.GameEntity
import com.example.mobileapplicationdevelopment.data.local.UserPreferencesRepository
import com.example.mobileapplicationdevelopment.data.repository.GameRepository
import com.example.mobileapplicationdevelopment.util.Result
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Immutable UI state for the Games catalog and favorites screen.
 */
data class GamesUiState(
    val query: String = "",
    val games: List<GameEntity> = emptyList(),
    val favoritesCount: Int = 0,
    val showFavoritesOnly: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

/**
 * User actions handled by [GamesViewModel].
 */
sealed interface GamesEvent {
    data class OnQueryChange(val query: String) : GamesEvent
    data object OnSearch : GamesEvent
    data class OnToggleFavorite(val gameId: Int) : GamesEvent
    data object OnToggleFavoritesFilter : GamesEvent
    data object OnRefresh : GamesEvent
    data object OnDismissError : GamesEvent
}

private data class GamesControlState(
    val query: String = "",
    val showFavoritesOnly: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class GamesViewModel(
    private val gameRepository: GameRepository,
    private val userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val controlState = MutableStateFlow(GamesControlState())

    val uiState: StateFlow<GamesUiState> = combine(
        gameRepository.observeGames(),
        gameRepository.observeFavorites(),
        controlState
    ) { allGames, favorites, control ->
        val displayed = if (control.showFavoritesOnly) favorites else allGames
        GamesUiState(
            query = control.query,
            games = displayed,
            favoritesCount = favorites.size,
            showFavoritesOnly = control.showFavoritesOnly,
            isLoading = control.isLoading,
            errorMessage = control.errorMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(TIMEOUT_MILLIS),
        initialValue = GamesUiState()
    )

    init {
        viewModelScope.launch {
            val savedQuery = userPreferencesRepository.userPreferencesFlow.first().lastSearchQuery
            controlState.update { it.copy(query = savedQuery) }
            loadGames(query = savedQuery, forceRefresh = false)
        }
    }

    fun onEvent(event: GamesEvent) {
        when (event) {
            is GamesEvent.OnQueryChange -> {
                controlState.update { it.copy(query = event.query) }
            }

            GamesEvent.OnSearch -> {
                loadGames(query = controlState.value.query, forceRefresh = true)
            }

            is GamesEvent.OnToggleFavorite -> {
                viewModelScope.launch {
                    gameRepository.toggleFavorite(event.gameId)
                }
            }

            GamesEvent.OnToggleFavoritesFilter -> {
                controlState.update { it.copy(showFavoritesOnly = !it.showFavoritesOnly) }
            }

            GamesEvent.OnRefresh -> {
                loadGames(query = controlState.value.query, forceRefresh = true)
            }

            GamesEvent.OnDismissError -> {
                controlState.update { it.copy(errorMessage = null) }
            }
        }
    }

    private fun loadGames(query: String, forceRefresh: Boolean) {
        viewModelScope.launch {
            controlState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = gameRepository.refreshGames(query, forceRefresh)) {
                is Result.Success -> {
                    controlState.update { it.copy(isLoading = false) }
                }

                is Result.Error -> {
                    controlState.update {
                        it.copy(isLoading = false, errorMessage = result.message)
                    }
                }

                Result.Loading -> Unit
            }
        }
    }

    private companion object {
        const val TIMEOUT_MILLIS = 5_000L
    }
}
