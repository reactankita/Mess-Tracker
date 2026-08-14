package com.example.ui.theme

import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val LightColorScheme = lightColorScheme(
    primary = DarkEmerald,
    onPrimary = Color.White,
    primaryContainer = EmeraldContainer,
    onPrimaryContainer = OnEmeraldContainer,
    secondary = LightEmerald,
    onSecondary = Color.White,
    background = WarmWhite,
    onBackground = TextPrimaryLight,
    surface = PureWhite,
    onSurface = TextPrimaryLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = TextSecondaryLight,
    outline = BorderLight
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF63D3A6),
    onPrimary = Color(0xFF003825),
    primaryContainer = Color(0xFF0D523A),
    onPrimaryContainer = Color(0xFF82F0C1),
    secondary = Color(0xFF81D7B4),
    onSecondary = Color(0xFF003826),
    background = Color(0xFF101412),
    onBackground = Color(0xFFE0E3E0),
    surface = Color(0xFF181C1A),
    onSurface = Color(0xFFE0E3E0),
    surfaceVariant = Color(0xFF262C29),
    onSurfaceVariant = Color(0xFFC0C8C3),
    outline = Color(0xFF3E4943)
)

@Composable
fun MessTrackerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Keep consistent custom theme
    content: @Composable () -> Unit,
) {
    val targetColors = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val primary by animateColorAsState(targetColors.primary, animationSpec = tween(250), label = "primary")
    val onPrimary by animateColorAsState(targetColors.onPrimary, animationSpec = tween(250), label = "onPrimary")
    val primaryContainer by animateColorAsState(targetColors.primaryContainer, animationSpec = tween(250), label = "primaryContainer")
    val onPrimaryContainer by animateColorAsState(targetColors.onPrimaryContainer, animationSpec = tween(250), label = "onPrimaryContainer")
    val secondary by animateColorAsState(targetColors.secondary, animationSpec = tween(250), label = "secondary")
    val onSecondary by animateColorAsState(targetColors.onSecondary, animationSpec = tween(250), label = "onSecondary")
    val background by animateColorAsState(targetColors.background, animationSpec = tween(250), label = "background")
    val onBackground by animateColorAsState(targetColors.onBackground, animationSpec = tween(250), label = "onBackground")
    val surface by animateColorAsState(targetColors.surface, animationSpec = tween(250), label = "surface")
    val onSurface by animateColorAsState(targetColors.onSurface, animationSpec = tween(250), label = "onSurface")
    val surfaceVariant by animateColorAsState(targetColors.surfaceVariant, animationSpec = tween(250), label = "surfaceVariant")
    val onSurfaceVariant by animateColorAsState(targetColors.onSurfaceVariant, animationSpec = tween(250), label = "onSurfaceVariant")
    val outline by animateColorAsState(targetColors.outline, animationSpec = tween(250), label = "outline")

    val animatedColorScheme = targetColors.copy(
        primary = primary,
        onPrimary = onPrimary,
        primaryContainer = primaryContainer,
        onPrimaryContainer = onPrimaryContainer,
        secondary = secondary,
        onSecondary = onSecondary,
        background = background,
        onBackground = onBackground,
        surface = surface,
        onSurface = onSurface,
        surfaceVariant = surfaceVariant,
        onSurfaceVariant = onSurfaceVariant,
        outline = outline
    )

    MaterialTheme(
        colorScheme = animatedColorScheme,
        typography = Typography,
        content = content
    )
}
