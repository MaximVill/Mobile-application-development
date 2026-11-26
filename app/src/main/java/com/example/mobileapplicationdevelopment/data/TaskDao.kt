package com.example.mobileapplicationdevelopment.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for the [Task] table.
 */
@Dao
interface TaskDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(task: Task)

    @Update
    suspend fun update(task: Task)

    @Delete
    suspend fun delete(task: Task)

    @Query("SELECT * FROM tasks WHERE id = :id")
    fun getTask(id: Int): Flow<Task?>

    @Query("SELECT * FROM tasks WHERE dateEpochDay = :dateEpochDay ORDER BY timeMinutes ASC")
    fun getTasksByDate(dateEpochDay: Long): Flow<List<Task>>

    @Query("SELECT * FROM tasks ORDER BY dateEpochDay ASC, timeMinutes ASC")
    fun getAllTasks(): Flow<List<Task>>
}
