package com.example.kibasin

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.kibasin.data.settings.AppSettings
import com.example.kibasin.data.settings.ThemeMode
import com.example.kibasin.ui.navigation.KibasinNavHost
import com.example.kibasin.ui.theme.KibasinTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { KibasinRoot() }
    }
}

@Composable
private fun KibasinRoot() {
    val app = LocalContext.current.applicationContext as KibasinApp
    val setelan by app.settingsRepository.settings.collectAsStateWithLifecycle(initialValue = AppSettings())
    val gelap = when (setelan.themeMode) {
        ThemeMode.SISTEM -> isSystemInDarkTheme()
        ThemeMode.TERANG -> false
        ThemeMode.GELAP -> true
    }
    KibasinTheme(darkTheme = gelap) { KibasinNavHost() }
}
