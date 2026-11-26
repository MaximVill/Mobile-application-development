package com.example.mobileapplicationdevelopment

import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import com.example.mobileapplicationdevelopment.ui.home.HomeScreen
import com.example.mobileapplicationdevelopment.ui.theme.MobileApplicationDevelopmentTheme
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val baseConfig = LocalConfiguration.current
            val ruConfig = remember(baseConfig) {
                Configuration(baseConfig).apply {
                    setLocale(Locale.forLanguageTag("ru-RU"))
                }
            }
            CompositionLocalProvider(LocalConfiguration provides ruConfig) {
                MobileApplicationDevelopmentTheme {
                    Surface(modifier = Modifier.fillMaxSize()) {
                        HomeScreen(
                            onAddTask = {},
                            onTaskClick = {}
                        )
                    }
                }
            }
        }
    }
}
