package com.example.mobileapplicationdevelopment.data

import kotlinx.coroutines.flow.Flow

/**
 * Repository providing CRUD operations and reactive streams for [Task] items.
 */
interface TasksRepository {
    fun getAllTasksStream(): Flow<List<Task>>
    fun getTasksByDateStream(dateEpochDay: Long): Flow<List<Task>>
    fun getTaskStream(id: Int): Flow<Task?>
    suspend fun insertTask(task: Task)
    suspend fun deleteTask(task: Task)
    suspend fun updateTask(task: Task)
}
