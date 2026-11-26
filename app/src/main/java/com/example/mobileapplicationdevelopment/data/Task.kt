package com.example.mobileapplicationdevelopment.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room entity representing a user task scheduled for a specific date and time.
 */
@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val description: String,
    val dateEpochDay: Long,
    val timeMinutes: Int
)
