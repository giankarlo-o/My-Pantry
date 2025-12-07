package com.example.mypantry.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

// --- Custom Palette Colors ---

// Light Palette Colors
val TealPrimary = Color(0xFF2A9D8F)       // Main Brand Color (Calm Teal)
val LightTeal = Color(0xFF56B3A8)        // Primary Variant / Container
val BurntOrange = Color(0xFFF4A261)      // Accent/Secondary (Used for warnings, timers, highlights)
val CreamWhite = Color(0xFFFAFAFA)       // Background
val OffWhiteSurface = Color(0xFFF0F0F0)  // Card/Surface Variant
val DarkGray = Color(0xFF264653)         // On-Colors (for readability)

// Dark Palette Colors
val DarkTeal = Color(0xFF81D4C7)         // Primary in Dark Mode
val DarkBurntOrange = Color(0xFFF9E4A9)  // Secondary in Dark Mode
val DarkSurface = Color(0xFF1C1B1F)      // Background
val DarkOnSurface = Color(0xFFEAEAEA)    // On-Colors

private val DarkColorScheme = darkColorScheme(
    primary = DarkTeal,
    onPrimary = Color.Black,
    primaryContainer = Color(0xFF004D40),
    onPrimaryContainer = DarkOnSurface,
    secondary = DarkBurntOrange,
    onSecondary = Color.Black,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    background = DarkSurface,
    onBackground = DarkOnSurface,
    surfaceVariant = Color(0xFF2E2E2E),
    onSurfaceVariant = Color(0xFFC0C0C0)
)

private val LightColorScheme = lightColorScheme(
    primary = TealPrimary,
    onPrimary = Color.White, // White text on teal background
    primaryContainer = LightTeal,
    onPrimaryContainer = DarkGray,
    secondary = BurntOrange,
    onSecondary = DarkGray,
    surface = CreamWhite, // Main content background
    onSurface = DarkGray,
    background = CreamWhite,
    onBackground = DarkGray,
    surfaceVariant = OffWhiteSurface, // Card background
    onSurfaceVariant = DarkGray
)

@Composable
fun MyPantryTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = false,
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

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}