package com.example.mobileapplicationdevelopment.ui.feed

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mobileapplicationdevelopment.data.local.GiveawayEntity
import com.example.mobileapplicationdevelopment.data.local.NewsEntity
import com.example.mobileapplicationdevelopment.data.local.UserPreferencesRepository
import com.example.mobileapplicationdevelopment.data.repository.FeedRepository
import com.example.mobileapplicationdevelopment.util.Result
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Tabs available on the News & Giveaways feed screen.
 */
enum class FeedTab {
    NEWS,
    GIVEAWAYS
}

/**
 * Immutable UI state for the News & Giveaways screen.
 */
data class FeedUiState(
    val selectedTab: FeedTab = FeedTab.NEWS,
    val news: List<NewsEntity> = emptyList(),
    val giveaways: List<GiveawayEntity> = emptyList(),
    val customRawgApiKey: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

/**
 * User actions handled by [FeedViewModel].
 */
sealed interface FeedEvent {
    data class OnSelectTab(val tab: FeedTab) : FeedEvent
    data object OnRefresh : FeedEvent
    data class OnSaveApiKey(val apiKey: String) : FeedEvent
    data object OnDismissError : FeedEvent
}

private data class FeedControlState(
    val selectedTab: FeedTab = FeedTab.NEWS,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class FeedViewModel(
    private val feedRepository: FeedRepository,
    private val userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val controlState = MutableStateFlow(FeedControlState())

    val uiState: StateFlow<FeedUiState> = combine(
        feedRepository.observeNews(),
        feedRepository.observeGiveaways(),
        userPreferencesRepository.userPreferencesFlow,
        controlState
    ) { news, giveaways, prefs, control ->
        FeedUiState(
            selectedTab = control.selectedTab,
            news = news,
            giveaways = giveaways,
            customRawgApiKey = prefs.customRawgApiKey,
            isLoading = control.isLoading,
            errorMessage = control.errorMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(TIMEOUT_MILLIS),
        initialValue = FeedUiState()
    )

    init {
        refreshAll(forceRefresh = false)
    }

    fun onEvent(event: FeedEvent) {
        when (event) {
            is FeedEvent.OnSelectTab -> {
                controlState.update { it.copy(selectedTab = event.tab) }
            }

            FeedEvent.OnRefresh -> {
                refreshCurrentTab(forceRefresh = true)
            }

            is FeedEvent.OnSaveApiKey -> {
                viewModelScope.launch {
                    userPreferencesRepository.saveCustomRawgApiKey(event.apiKey)
                }
            }

            FeedEvent.OnDismissError -> {
                controlState.update { it.copy(errorMessage = null) }
            }
        }
    }

    private fun refreshCurrentTab(forceRefresh: Boolean) {
        viewModelScope.launch {
            controlState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = when (controlState.value.selectedTab) {
                FeedTab.NEWS -> feedRepository.refreshNews(forceRefresh)
                FeedTab.GIVEAWAYS -> feedRepository.refreshGiveaways(forceRefresh)
            }
            when (result) {
                is Result.Success -> controlState.update { it.copy(isLoading = false) }
                is Result.Error -> controlState.update {
                    it.copy(isLoading = false, errorMessage = result.message)
                }
                Result.Loading -> Unit
            }
        }
    }

    private fun refreshAll(forceRefresh: Boolean) {
        viewModelScope.launch {
            controlState.update { it.copy(isLoading = true, errorMessage = null) }
            val newsResult = feedRepository.refreshNews(forceRefresh)
            val giveawaysResult = feedRepository.refreshGiveaways(forceRefresh)
            val firstError = (newsResult as? Result.Error)?.message
                ?: (giveawaysResult as? Result.Error)?.message
            controlState.update {
                it.copy(isLoading = false, errorMessage = firstError)
            }
        }
    }

    private companion object {
        const val TIMEOUT_MILLIS = 5_000L
    }
}
