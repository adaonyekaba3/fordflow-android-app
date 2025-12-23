package com.fordflow.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = FordBlue,
    onPrimary = FordWhite,
    primaryContainer = FordBlueLight,
    onPrimaryContainer = FordWhite,
    
    secondary = AiPrimary,
    onSecondary = DarkSurface,
    secondaryContainer = AiSecondary,
    onSecondaryContainer = FordWhite,
    
    tertiary = FordSilver,
    onTertiary = DarkSurface,
    
    background = DarkSurface,
    onBackground = DarkOnSurface,
    
    surface = DarkSurfaceVariant,
    onSurface = DarkOnSurface,
    surfaceVariant = CardBackground,
    onSurfaceVariant = FordSilver,
    
    error = ErrorRed,
    onError = FordWhite,
    
    outline = CardBorder,
    outlineVariant = FordCharcoal
)

private val LightColorScheme = lightColorScheme(
    primary = FordBlue,
    onPrimary = FordWhite,
    primaryContainer = FordBlueLight,
    onPrimaryContainer = FordWhite,
    
    secondary = AiSecondary,
    onSecondary = FordWhite,
    secondaryContainer = AiPrimary,
    onSecondaryContainer = FordBlueDark,
    
    tertiary = FordCharcoal,
    onTertiary = FordWhite,
    
    background = LightSurface,
    onBackground = LightOnSurface,
    
    surface = LightSurfaceVariant,
    onSurface = LightOnSurface,
    surfaceVariant = CardBackgroundLight,
    onSurfaceVariant = FordCharcoal,
    
    error = ErrorRed,
    onError = FordWhite,
    
    outline = FordSilver,
    outlineVariant = LightSurfaceVariant
)

@Composable
fun FordFlowTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Disabled to maintain Ford branding
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }
    
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = Color.Transparent.toArgb()
            window.navigationBarColor = Color.Transparent.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
            WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
