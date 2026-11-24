package com.cnc.toolbox.core.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

val IndustrialTeal = Color(0xFF00B4D8)
val IndustrialTealDark = Color(0xFF0077B6)
val IndustrialOrange = Color(0xFFFF9E00)
val HoleColor = Color(0xFF48CAE4)
val ShaftColor = Color(0xFFFFB703)
val ZeroLineColor = Color(0xFFE0E1DD)

// True AMOLED Black
val AmoledBlack = Color(0xFF000000)
val AmoledCard = Color(0xFF121417)
val AmoledCardBorder = Color(0xFF22262B)

private val FallbackDarkColorScheme = darkColorScheme(
    primary = IndustrialTeal,
    onPrimary = Color.Black,
    primaryContainer = IndustrialTealDark,
    onPrimaryContainer = Color.White,
    secondary = IndustrialOrange,
    background = AmoledBlack,
    surface = AmoledBlack,
    surfaceVariant = AmoledCard,
    surfaceContainer = AmoledBlack,
    onBackground = Color(0xFFF1F5F9),
    onSurface = Color(0xFFF1F5F9)
)

private val FallbackLightColorScheme = lightColorScheme(
    primary = IndustrialTealDark,
    onPrimary = Color.White,
    secondary = IndustrialOrange,
    background = Color(0xFFF8F9FA),
    surface = Color.White,
    surfaceVariant = Color(0xFFEDF2F7),
    onBackground = Color(0xFF1A202C),
    onSurface = Color(0xFF1A202C)
)

@Composable
fun CncTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) {
                // Применяем цвета обоев телефона (Material You), но делаем фон 100% AMOLED Black!
                dynamicDarkColorScheme(context).copy(
                    background = AmoledBlack,
                    surface = AmoledBlack,
                    surfaceVariant = AmoledCard,
                    surfaceContainer = AmoledBlack,
                    surfaceContainerLow = AmoledBlack,
                    surfaceContainerLowest = AmoledBlack,
                    surfaceContainerHigh = AmoledCard,
                    surfaceContainerHighest = AmoledCardBorder,
                    onBackground = Color(0xFFF8FAFC),
                    onSurface = Color(0xFFF8FAFC)
                )
            } else {
                dynamicLightColorScheme(context)
            }
        }
        darkTheme -> FallbackDarkColorScheme
        else -> FallbackLightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
