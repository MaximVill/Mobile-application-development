package com.example.mobileapplicationdevelopment

import android.app.Application
import com.example.mobileapplicationdevelopment.data.AppContainer
import com.example.mobileapplicationdevelopment.data.AppDataContainer

/**
 * Custom [Application] holding the [AppContainer] for dependency injection.
 */
class TasksApplication : Application() {
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = AppDataContainer(this)
    }
}
