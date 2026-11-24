package com.cnc.toolbox.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.cnc.toolbox.app.navigation.MainScreen
import com.cnc.toolbox.core.ui.theme.CncTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AppSettingsState.init(applicationContext)
        FeatureRegistry.init(applicationContext)
        enableEdgeToEdge()
        setContent {
            val themeMode by AppSettingsState.themeMode.collectAsState()
            val dynamicColors by AppSettingsState.useDynamicColors.collectAsState()

            val isDark = when (themeMode) {
                AppThemeMode.AMOLED_BLACK, AppThemeMode.DARK_GRAPHITE -> true
                AppThemeMode.LIGHT -> false
                AppThemeMode.SYSTEM -> isSystemInDarkTheme()
            }

            CncTheme(
                darkTheme = isDark,
                dynamicColor = dynamicColors
            ) {
                MainScreen()
            }
        }
    }
}
