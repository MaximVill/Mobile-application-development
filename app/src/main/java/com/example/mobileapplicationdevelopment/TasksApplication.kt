package com.example.mobileapplicationdevelopment

import android.app.Application
import com.example.mobileapplicationdevelopment.data.AppContainer
import com.example.mobileapplicationdevelopment.data.AppDataContainer
import java.util.Locale

/**
 * Custom [Application] holding the [AppContainer] for dependency injection.
 */
class TasksApplication : Application() {
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        Locale.setDefault(Locale.forLanguageTag("ru-RU"))
        container = AppDataContainer(this)
    }
}
