package com.habitlane.app.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

val LightColorScheme = lightColorScheme(
    primary = WarmSunsetOrange,
    onPrimary = Color.White,
    primaryContainer = WarmOrangeLight,
    onPrimaryContainer = SoftButterText,
    secondary = VividEmerald,
    onSecondary = Color.White,
    secondaryContainer = SoftMintPill,
    onSecondaryContainer = SoftMintText,
    tertiary = RoyalBlueAccent,
    onTertiary = Color.White,
    background = CanvasLight,
    onBackground = TextPrimaryLight,
    surface = SurfacePureLight,
    onSurface = TextPrimaryLight,
    surfaceVariant = PillLight,
    onSurfaceVariant = TextMutedSlate,
    outline = DividerLight,
    outlineVariant = DividerLight
)

val DarkColorScheme = LightColorScheme

object HabitLaneTheme {
    val extendedColors: HabitLaneColors
        @Composable
        @ReadOnlyComposable
        get() = LocalHabitLaneColors.current
}

@Composable
fun HabitLaneTheme(
    @Suppress("UNUSED_PARAMETER") darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = LightColorScheme
    val habitLaneColors = LightHabitLaneColors

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                @Suppress("DEPRECATION")
                window.statusBarColor = Color.Transparent.toArgb()
                @Suppress("DEPRECATION")
                window.navigationBarColor = Color.Transparent.toArgb()
                val insetsController = WindowCompat.getInsetsController(window, view)
                insetsController.isAppearanceLightStatusBars = true
                insetsController.isAppearanceLightNavigationBars = true
            }
        }
    }

    CompositionLocalProvider(LocalHabitLaneColors provides habitLaneColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
