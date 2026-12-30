package com.translia.dictionary

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.translia.dictionary.domain.model.AppSettings
import com.translia.dictionary.domain.model.ThemeMode
import com.translia.dictionary.ui.navigation.TransliaNavHost
import com.translia.dictionary.ui.theme.TransliaTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val appContainer = (application as TransliaApp).container

        setContent {
            val settings by appContainer.userPreferencesRepository.settings
                .collectAsStateWithLifecycle(initialValue = AppSettings())

            LaunchedEffect(settings.speechRate) {
                appContainer.speechManager.updateSpeechRate(settings.speechRate)
            }

            val darkTheme = when (settings.themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            TransliaTheme(
                darkTheme = darkTheme,
                fontScaleMultiplier = settings.fontScale
            ) {
                TransliaNavHost(
                    appContainer = appContainer,
                    defaultDirection = settings.defaultDirection
                )
            }
        }
    }
}
