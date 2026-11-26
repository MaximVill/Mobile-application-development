package com.example.mobileapplicationdevelopment

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import com.example.mobileapplicationdevelopment.data.SortOrder
import com.example.mobileapplicationdevelopment.data.Task
import com.example.mobileapplicationdevelopment.data.UserPreferencesRepository
import com.example.mobileapplicationdevelopment.ui.home.HomeViewModel
import com.example.mobileapplicationdevelopment.util.epochDayToUtcMillis
import com.example.mobileapplicationdevelopment.util.formatTimeMinutes
import com.example.mobileapplicationdevelopment.util.utcMillisToEpochDay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

private class FakePreferencesDataStore : DataStore<Preferences> {
    private val state = MutableStateFlow(emptyPreferences())

    override val data: Flow<Preferences> = state

    override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences): Preferences {
        val updated = transform(state.value)
        state.value = updated
        return updated
    }
}

class TasksUnitTest {

    @Test
    fun sortTasks_sortsByDateAscDescAndTitle() {
        val t1 = Task(id = 1, title = "Встреча", description = "", dateEpochDay = 20002L, timeMinutes = 10 * 60)
        val t2 = Task(id = 2, title = "Анализ", description = "", dateEpochDay = 20001L, timeMinutes = 15 * 60)
        val t3 = Task(id = 3, title = "Бриф", description = "", dateEpochDay = 20001L, timeMinutes = 9 * 60)
        val input = listOf(t1, t2, t3)

        assertEquals(
            listOf(t3, t2, t1),
            HomeViewModel.sortTasks(input, SortOrder.DATE_ASC)
        )
        assertEquals(
            listOf(t1, t2, t3),
            HomeViewModel.sortTasks(input, SortOrder.DATE_DESC)
        )
        assertEquals(
            listOf(t2, t3, t1),
            HomeViewModel.sortTasks(input, SortOrder.TITLE_ASC)
        )
    }

    @Test
    fun dateTimeUtils_roundTripAndFormatting() {
        val epochDay = 20783L
        val utcMillis = epochDayToUtcMillis(epochDay)
        assertEquals(epochDay, utcMillisToEpochDay(utcMillis))
        assertEquals("09:05", formatTimeMinutes(9 * 60 + 5))
        assertEquals("23:59", formatTimeMinutes(25 * 60))
    }

    @Test
    fun userPreferencesRepository_persistsDateAndSortOrder() = runBlocking {
        val repository = UserPreferencesRepository(FakePreferencesDataStore())

        val initial = repository.userPreferencesFlow.first()
        assertEquals(null, initial.selectedDateEpochDay)
        assertEquals(SortOrder.DATE_ASC, initial.sortOrder)

        repository.saveSelectedDate(20800L)
        repository.saveSortOrder(SortOrder.TITLE_ASC)

        val updated = repository.userPreferencesFlow.first()
        assertEquals(20800L, updated.selectedDateEpochDay)
        assertEquals(SortOrder.TITLE_ASC, updated.sortOrder)
    }
}
