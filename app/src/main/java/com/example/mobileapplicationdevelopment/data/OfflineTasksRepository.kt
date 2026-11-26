package com.example.mobileapplicationdevelopment.data

import kotlinx.coroutines.flow.Flow

/**
 * Offline-first [TasksRepository] backed by Room [TaskDao].
 */
class OfflineTasksRepository(private val taskDao: TaskDao) : TasksRepository {
    override fun getAllTasksStream(): Flow<List<Task>> = taskDao.getAllTasks()

    override fun getTasksByDateStream(dateEpochDay: Long): Flow<List<Task>> =
        taskDao.getTasksByDate(dateEpochDay)

    override fun getTaskStream(id: Int): Flow<Task?> = taskDao.getTask(id)

    override suspend fun insertTask(task: Task) = taskDao.insert(task)

    override suspend fun deleteTask(task: Task) = taskDao.delete(task)

    override suspend fun updateTask(task: Task) = taskDao.update(task)
}
