package com.example.mobileapplicationdevelopment.ui.task

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.example.mobileapplicationdevelopment.data.TasksRepository
import com.example.mobileapplicationdevelopment.util.todayEpochDay

/**
 * ViewModel for creating a new [com.example.mobileapplicationdevelopment.data.Task].
 */
class TaskEntryViewModel(
    savedStateHandle: SavedStateHandle,
    private val tasksRepository: TasksRepository
) : ViewModel() {

    private val initialDateEpochDay: Long =
        savedStateHandle.get<Long>(TaskEntryDestination.DATE_EPOCH_DAY_ARG)
            ?.takeIf { it >= 0L }
            ?: todayEpochDay()

    var taskUiState by mutableStateOf(
        TaskUiState(
            taskDetails = TaskDetails(dateEpochDay = initialDateEpochDay),
            isEntryValid = false
        )
    )
        private set

    fun updateUiState(taskDetails: TaskDetails) {
        taskUiState = TaskUiState(
            taskDetails = taskDetails,
            isEntryValid = validateInput(taskDetails)
        )
    }

    suspend fun saveTask() {
        if (validateInput()) {
            tasksRepository.insertTask(taskUiState.taskDetails.toTask())
        }
    }

    private fun validateInput(uiState: TaskDetails = taskUiState.taskDetails): Boolean {
        return uiState.title.isNotBlank()
    }
}
