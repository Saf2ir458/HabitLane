package com.habitlane.app.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// =========================================================================
// Dark Mode ColorScheme
// Deep Obsidian #090A0F Canvas, #12141A Tonal Surfaces, 5% White Dividers
// =========================================================================
private val DarkColorScheme = darkColorScheme(
    primary = ElectricIndigo,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF312E81),
    onPrimaryContainer = Color(0xFFE0E7FF),
    secondary = VividEmerald,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF064E3B),
    onSecondaryContainer = Color(0xFFA7F3D0),
    tertiary = CleanCyan,
    onTertiary = Color.White,
    background = ObsidianCanvasDark,
    onBackground = TextPrimaryDark,
    surface = TonalSurfaceDark,
    onSurface = TextPrimaryDark,
    surfaceVariant = TonalSurfaceDark,
    onSurfaceVariant = TextMutedSlate,
    surfaceContainer = TonalSurfaceDark,
    surfaceContainerHigh = PillContainerDark,
    outline = HairlineDividerDark,
    outlineVariant = HairlineDividerDark,
    error = SoftCrimson,
    onError = Color.White
)

// =========================================================================
// Light Mode ColorScheme
// Clean #F8FAFC Canvas, Pure White #FFFFFF Surfaces, #E2E8F0 Dividers
// =========================================================================
private val LightColorScheme = lightColorScheme(
    primary = ElectricIndigo,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE0E7FF),
    onPrimaryContainer = Color(0xFF312E81),
    secondary = VividEmerald,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD1FAE5),
    onSecondaryContainer = Color(0xFF065F46),
    tertiary = CleanCyan,
    onTertiary = Color.White,
    background = CanvasLight,
    onBackground = TextPrimaryLight,
    surface = SurfacePureLight,
    onSurface = TextPrimaryLight,
    surfaceVariant = PillContainerLight,
    onSurfaceVariant = TextMutedSlate,
    surfaceContainer = SurfacePureLight,
    surfaceContainerHigh = PillContainerLight,
    outline = HairlineDividerLight,
    outlineVariant = HairlineDividerLight,
    error = SoftCrimson,
    onError = Color.White
)

object HabitLaneTheme {
    val extendedColors: HabitLaneExtendedColors
        @Composable
        @ReadOnlyComposable
        get() = LocalHabitLaneColors.current
}

@Composable
fun HabitLaneTheme(
    darkTheme: Boolean = true,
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

    val extendedColors = if (darkTheme) DarkHabitLaneColors else LightHabitLaneColors

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val insetsController = WindowCompat.getInsetsController(window, view)
                insetsController.isAppearanceLightStatusBars = !darkTheme
                insetsController.isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    CompositionLocalProvider(
        LocalHabitLaneColors provides extendedColors
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
