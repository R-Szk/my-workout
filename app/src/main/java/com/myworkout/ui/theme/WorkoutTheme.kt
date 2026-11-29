package com.myworkout.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

val Emerald = Color(0xFF34D399)
val Navy = Color(0xFF090F1D)
val MainMuscleColor = Color(0xFFED514B)
val SecondaryMuscleColor = Color(0xFFF4A344)
private val DarkWorkoutColors =
    darkColorScheme(
        primary = Emerald,
        onPrimary = Color(0xFF06271C),
        primaryContainer = Color(0xFF123E32),
        onPrimaryContainer = Color(0xFFB8F5DC),
        secondary = Emerald,
        onSecondary = Color(0xFF06271C),
        secondaryContainer = Color(0xFF123E32),
        onSecondaryContainer = Color(0xFFB8F5DC),
        surfaceContainerLowest = Color(0xFF0B1422),
        surfaceContainerLow = Color(0xFF111C2D),
        surfaceContainer = Color(0xFF152237),
        surfaceContainerHigh = Color(0xFF1A2B42),
        surfaceContainerHighest = Color(0xFF20324B),
        background = Navy,
        onBackground = Color(0xFFF1F5F9),
        surface = Color(0xFF121D2F),
        onSurface = Color(0xFFF1F5F9),
        surfaceVariant = Color(0xFF1A283D),
        onSurfaceVariant = Color(0xFFAFBED3),
        outline = Color(0xFF3C4E67),
        error = Color(0xFFFF8C94),
    )
private val LightWorkoutColors =
    lightColorScheme(
        primary = Color(0xFF006B58),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFB6F1DE),
        onPrimaryContainer = Color(0xFF00382D),
        secondary = Color(0xFF3C655A),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFCEE9E0),
        onSecondaryContainer = Color(0xFF173B32),
        background = Color(0xFFF7FAF9),
        onBackground = Color(0xFF182521),
        surface = Color(0xFFFFFFFF),
        onSurface = Color(0xFF182521),
        surfaceVariant = Color(0xFFE1EDE8),
        onSurfaceVariant = Color(0xFF3C5149),
        surfaceContainerLowest = Color.White,
        surfaceContainerLow = Color(0xFFF0F6F3),
        surfaceContainer = Color(0xFFEAF2EE),
        surfaceContainerHigh = Color(0xFFE4EDE8),
        surfaceContainerHighest = Color(0xFFDDEAE4),
        outline = Color(0xFF61766D),
        outlineVariant = Color(0xFFB7CBC2),
    )

@Composable
fun WorkoutTheme(dark: Boolean = true, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (dark) DarkWorkoutColors else LightWorkoutColors,
        shapes =
            Shapes(
                small = RoundedCornerShape(12.dp),
                medium = RoundedCornerShape(20.dp),
                large = RoundedCornerShape(24.dp),
            ),
        content = content,
    )
}
