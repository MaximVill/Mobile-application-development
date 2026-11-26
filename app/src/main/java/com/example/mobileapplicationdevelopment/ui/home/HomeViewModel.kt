package com.example.mobileapplicationdevelopment.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mobileapplicationdevelopment.data.SortOrder
import com.example.mobileapplicationdevelopment.data.Task
import com.example.mobileapplicationdevelopment.data.TasksRepository
import com.example.mobileapplicationdevelopment.data.UserPreferencesRepository
import com.example.mobileapplicationdevelopment.util.todayEpochDay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * UI state for [HomeScreen].
 */
data class HomeUiState(
    val tasks: List<Task> = emptyList(),
    val selectedDateEpochDay: Long = todayEpochDay(),
    val sortOrder: SortOrder = SortOrder.DATE_ASC,
    val showAllTasks: Boolean = false
)

/**
 * ViewModel for the main Tasks screen, combining Room tasks with DataStore preferences.
 */
class HomeViewModel(
    private val tasksRepository: TasksRepository,
    private val userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val showAllTasksFlow = MutableStateFlow(false)

    val homeUiState: StateFlow<HomeUiState> = combine(
        tasksRepository.getAllTasksStream(),
        userPreferencesRepository.userPreferencesFlow,
        showAllTasksFlow
    ) { allTasks, prefs, showAll ->
        val selectedDate = prefs.selectedDateEpochDay ?: todayEpochDay()
        val filtered = if (showAll) {
            allTasks
        } else {
            allTasks.filter { it.dateEpochDay == selectedDate }
        }
        val sorted = sortTasks(filtered, prefs.sortOrder)
        HomeUiState(
            tasks = sorted,
            selectedDateEpochDay = selectedDate,
            sortOrder = prefs.sortOrder,
            showAllTasks = showAll
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(TIMEOUT_MILLIS),
        initialValue = HomeUiState()
    )

    fun selectDate(epochDay: Long) {
        viewModelScope.launch {
            userPreferencesRepository.saveSelectedDate(epochDay)
        }
    }

    fun updateSortOrder(sortOrder: SortOrder) {
        viewModelScope.launch {
            userPreferencesRepository.saveSortOrder(sortOrder)
        }
    }

    fun setShowAllTasks(showAll: Boolean) {
        showAllTasksFlow.value = showAll
    }

    companion object {
        private const val TIMEOUT_MILLIS = 5_000L

        fun sortTasks(tasks: List<Task>, sortOrder: SortOrder): List<Task> {
            val comparator = when (sortOrder) {
                SortOrder.DATE_ASC -> compareBy<Task> { it.dateEpochDay }
                    .thenBy { it.timeMinutes }

                SortOrder.DATE_DESC -> compareByDescending<Task> { it.dateEpochDay }
                    .thenByDescending { it.timeMinutes }

                SortOrder.TITLE_ASC -> compareBy<Task> { it.title.lowercase() }
                    .thenBy { it.dateEpochDay }
                    .thenBy { it.timeMinutes }
            }
            return tasks.sortedWith(comparator)
        }
    }
}
