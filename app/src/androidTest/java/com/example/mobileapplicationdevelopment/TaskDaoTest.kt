package com.example.mobileapplicationdevelopment

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.mobileapplicationdevelopment.data.Task
import com.example.mobileapplicationdevelopment.data.TaskDao
import com.example.mobileapplicationdevelopment.data.TasksDatabase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.IOException

@RunWith(AndroidJUnit4::class)
class TaskDaoTest {
    private lateinit var taskDao: TaskDao
    private lateinit var tasksDatabase: TasksDatabase

    private val task1 = Task(
        id = 1,
        title = "Купить продукты",
        description = "Молоко, хлеб",
        dateEpochDay = 20000L,
        timeMinutes = 9 * 60
    )
    private val task2 = Task(
        id = 2,
        title = "Сдать лабораторную",
        description = "Room + DataStore",
        dateEpochDay = 20001L,
        timeMinutes = 14 * 60 + 30
    )

    @Before
    fun createDb() {
        val context: Context = ApplicationProvider.getApplicationContext()
        tasksDatabase = Room.inMemoryDatabaseBuilder(context, TasksDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        taskDao = tasksDatabase.taskDao()
    }

    @After
    @Throws(IOException::class)
    fun closeDb() {
        tasksDatabase.close()
    }

    @Test
    @Throws(Exception::class)
    fun daoInsert_insertsTaskIntoDB() = runBlocking {
        taskDao.insert(task1)
        val allTasks = taskDao.getAllTasks().first()
        assertEquals(listOf(task1), allTasks)
    }

    @Test
    @Throws(Exception::class)
    fun daoGetAllTasks_returnsAllTasksFromDB() = runBlocking {
        taskDao.insert(task2)
        taskDao.insert(task1)
        val allTasks = taskDao.getAllTasks().first()
        assertEquals(listOf(task1, task2), allTasks)
    }

    @Test
    @Throws(Exception::class)
    fun daoGetTasksByDate_filtersByEpochDay() = runBlocking {
        taskDao.insert(task1)
        taskDao.insert(task2)
        val tasksForDay = taskDao.getTasksByDate(20000L).first()
        assertEquals(listOf(task1), tasksForDay)
    }

    @Test
    @Throws(Exception::class)
    fun daoUpdateTask_updatesTaskInDB() = runBlocking {
        taskDao.insert(task1)
        val updated = task1.copy(title = "Купить овощи", timeMinutes = 11 * 60)
        taskDao.update(updated)
        val loaded = taskDao.getTask(1).first()
        assertEquals(updated, loaded)
    }

    @Test
    @Throws(Exception::class)
    fun daoDeleteTask_deletesTaskFromDB() = runBlocking {
        taskDao.insert(task1)
        taskDao.insert(task2)
        taskDao.delete(task1)
        taskDao.delete(task2)
        val allTasks = taskDao.getAllTasks().first()
        assertTrue(allTasks.isEmpty())
    }
}
