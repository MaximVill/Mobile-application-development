package com.example.mobileapplicationdevelopment.ui.deals

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mobileapplicationdevelopment.data.local.DealEntity
import com.example.mobileapplicationdevelopment.data.repository.DealsRepository
import com.example.mobileapplicationdevelopment.util.Result
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Immutable UI state for the Deals & Price Comparison screen.
 */
data class DealsUiState(
    val query: String = "",
    val deals: List<DealEntity> = emptyList(),
    val availableStores: List<String> = emptyList(),
    val selectedStore: String? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

/**
 * User actions handled by [DealsViewModel].
 */
sealed interface DealsEvent {
    data class OnQueryChange(val query: String) : DealsEvent
    data object OnSearch : DealsEvent
    data class OnSelectStore(val storeName: String?) : DealsEvent
    data object OnRefresh : DealsEvent
    data object OnDismissError : DealsEvent
}

private data class DealsControlState(
    val query: String = "",
    val selectedStore: String? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class DealsViewModel(
    private val dealsRepository: DealsRepository
) : ViewModel() {

    private val controlState = MutableStateFlow(DealsControlState())

    val uiState: StateFlow<DealsUiState> = combine(
        dealsRepository.observeDeals(),
        controlState
    ) { allDeals, control ->
        val stores = allDeals.map { it.storeName }.distinct().sorted()
        val filteredDeals = if (control.selectedStore == null) {
            allDeals
        } else {
            allDeals.filter { it.storeName == control.selectedStore }
        }
        DealsUiState(
            query = control.query,
            deals = filteredDeals,
            availableStores = stores,
            selectedStore = control.selectedStore,
            isLoading = control.isLoading,
            errorMessage = control.errorMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(TIMEOUT_MILLIS),
        initialValue = DealsUiState()
    )

    init {
        loadDeals(query = null, forceRefresh = false)
    }

    fun onEvent(event: DealsEvent) {
        when (event) {
            is DealsEvent.OnQueryChange -> {
                controlState.update { it.copy(query = event.query) }
            }

            DealsEvent.OnSearch -> {
                loadDeals(query = controlState.value.query, forceRefresh = true)
            }

            is DealsEvent.OnSelectStore -> {
                controlState.update { it.copy(selectedStore = event.storeName) }
            }

            DealsEvent.OnRefresh -> {
                loadDeals(query = controlState.value.query, forceRefresh = true)
            }

            DealsEvent.OnDismissError -> {
                controlState.update { it.copy(errorMessage = null) }
            }
        }
    }

    private fun loadDeals(query: String?, forceRefresh: Boolean) {
        viewModelScope.launch {
            controlState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = dealsRepository.refreshDeals(query, forceRefresh)) {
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
