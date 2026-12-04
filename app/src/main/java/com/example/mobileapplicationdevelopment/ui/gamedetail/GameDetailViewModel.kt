package com.example.mobileapplicationdevelopment.ui.gamedetail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mobileapplicationdevelopment.data.local.DealEntity
import com.example.mobileapplicationdevelopment.data.local.GameEntity
import com.example.mobileapplicationdevelopment.data.repository.GameRepository
import com.example.mobileapplicationdevelopment.util.Result
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Immutable UI state for the Game Detail screen.
 */
data class GameDetailUiState(
    val game: GameEntity? = null,
    val priceOffers: List<DealEntity> = emptyList(),
    val isLoading: Boolean = false,
    val isLoadingPrices: Boolean = false,
    val errorMessage: String? = null,
    val pricesErrorMessage: String? = null
)

/**
 * User actions handled by [GameDetailViewModel].
 */
sealed interface GameDetailEvent {
    data object OnToggleFavorite : GameDetailEvent
    data object OnRefresh : GameDetailEvent
    data object OnLoadPrices : GameDetailEvent
    data object OnDismissError : GameDetailEvent
}

private data class GameDetailControlState(
    val priceOffers: List<DealEntity> = emptyList(),
    val isLoading: Boolean = false,
    val isLoadingPrices: Boolean = false,
    val errorMessage: String? = null,
    val pricesErrorMessage: String? = null
)

class GameDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val gameRepository: GameRepository
) : ViewModel() {

    private val gameId: Int = checkNotNull(savedStateHandle[GAME_ID_ARG])
    private val controlState = MutableStateFlow(GameDetailControlState())

    val uiState: StateFlow<GameDetailUiState> = combine(
        gameRepository.observeGameById(gameId),
        controlState
    ) { game, control ->
        GameDetailUiState(
            game = game,
            priceOffers = control.priceOffers,
            isLoading = control.isLoading,
            isLoadingPrices = control.isLoadingPrices,
            errorMessage = control.errorMessage,
            pricesErrorMessage = control.pricesErrorMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(TIMEOUT_MILLIS),
        initialValue = GameDetailUiState(isLoading = true)
    )

    init {
        loadDetails(forceRefresh = false)
    }

    fun onEvent(event: GameDetailEvent) {
        when (event) {
            GameDetailEvent.OnToggleFavorite -> {
                viewModelScope.launch {
                    gameRepository.toggleFavorite(gameId)
                }
            }

            GameDetailEvent.OnRefresh -> {
                loadDetails(forceRefresh = true)
            }

            GameDetailEvent.OnLoadPrices -> {
                val title = uiState.value.game?.name.orEmpty()
                if (title.isNotBlank()) {
                    loadPrices(title)
                }
            }

            GameDetailEvent.OnDismissError -> {
                controlState.update { it.copy(errorMessage = null, pricesErrorMessage = null) }
            }
        }
    }

    private fun loadDetails(forceRefresh: Boolean) {
        viewModelScope.launch {
            controlState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = gameRepository.getGameDetails(gameId, forceRefresh)) {
                is Result.Success -> {
                    controlState.update { it.copy(isLoading = false) }
                    loadPrices(result.data.name)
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

    private fun loadPrices(gameTitle: String) {
        viewModelScope.launch {
            controlState.update { it.copy(isLoadingPrices = true, pricesErrorMessage = null) }
            when (val result = gameRepository.getPriceOffersForGame(gameTitle)) {
                is Result.Success -> {
                    controlState.update {
                        it.copy(isLoadingPrices = false, priceOffers = result.data)
                    }
                }

                is Result.Error -> {
                    controlState.update {
                        it.copy(isLoadingPrices = false, pricesErrorMessage = result.message)
                    }
                }

                Result.Loading -> Unit
            }
        }
    }

    companion object {
        const val GAME_ID_ARG = "gameId"
        private const val TIMEOUT_MILLIS = 5_000L
    }
}
