package com.example.mobileapplicationdevelopment

import android.app.Application
import com.example.mobileapplicationdevelopment.di.AppContainer
import com.example.mobileapplicationdevelopment.di.AppDataContainer

/**
 * Custom [Application] class holding the [AppContainer] dependency graph.
 */
class GameAssistantApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppDataContainer(this)
    }
}
