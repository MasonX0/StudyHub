package ru.sdevo09.studyhub

import android.os.Bundle
import android.os.Build
import android.content.Context
import android.content.res.Configuration
import java.util.Locale
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import ru.sdevo09.design_system.AshinaTheme

/** Hosts the application and applies the saved appearance settings. */
class MainActivity : ComponentActivity() {
    override fun attachBaseContext(newBase: Context) {
        val configuration = Configuration(newBase.resources.configuration)
        configuration.setLocale(Locale.forLanguageTag(newBase.getSharedPreferences("studyhub_appearance", MODE_PRIVATE).getString("language", "ru") ?: "ru"))
        super.attachBaseContext(newBase.createConfigurationContext(configuration))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }
        val preferences = getSharedPreferences("studyhub_appearance", MODE_PRIVATE)
        setContent {
            val systemDark = isSystemInDarkTheme()
            var darkOverride by remember {
                mutableStateOf(if (preferences.contains("dark_theme")) preferences.getBoolean("dark_theme", false) else null)
            }
            val darkTheme = darkOverride ?: systemDark
            AshinaTheme(isDarkTheme = darkTheme) {
                StudyHubApp(darkTheme = darkTheme, onLanguageChange = { language ->
                    if (language != resources.configuration.locales[0].language) {
                        preferences.edit().putString("language", language).apply()
                        recreate()
                    }
                }, onThemeChange = { dark ->
                    preferences.edit().putBoolean("dark_theme", dark).apply()
                    darkOverride = dark
                })
            }
        }
    }
}
