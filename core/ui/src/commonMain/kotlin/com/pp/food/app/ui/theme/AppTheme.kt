package com.pp.food.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import com.pp.food.app.domain.settings.ThemeMode

@Immutable
data class FoodThemeTokens(
    val colors: FoodColors,
    val spacing: FoodSpacing,
    val shapes: FoodShapes,
    val elevation: FoodElevation,
)

private val LocalFoodTheme = staticCompositionLocalOf {
    FoodThemeTokens(
        colors = LightFoodColors,
        spacing = DefaultFoodSpacing,
        shapes = DefaultFoodShapes,
        elevation = DefaultFoodElevation,
    )
}

object FoodTheme {
    val colors: FoodColors
        @Composable
        @ReadOnlyComposable
        get() = LocalFoodTheme.current.colors

    val spacing: FoodSpacing
        @Composable
        @ReadOnlyComposable
        get() = LocalFoodTheme.current.spacing

    val shapes: FoodShapes
        @Composable
        @ReadOnlyComposable
        get() = LocalFoodTheme.current.shapes

    val elevation: FoodElevation
        @Composable
        @ReadOnlyComposable
        get() = LocalFoodTheme.current.elevation
}

private fun FoodColors.toLightScheme() = lightColorScheme(
    primary = primary,
    onPrimary = onPrimary,
    primaryContainer = primaryMuted,
    onPrimaryContainer = onPrimaryMuted,
    secondary = secondary,
    onSecondary = onSecondary,
    secondaryContainer = secondaryMuted,
    onSecondaryContainer = onSecondaryMuted,
    tertiary = tertiary,
    onTertiary = onTertiary,
    background = background,
    onBackground = onBackground,
    surface = surface,
    onSurface = onSurface,
    surfaceVariant = secondaryMuted,
    onSurfaceVariant = onSurfaceVariant,
    outline = outline,
    outlineVariant = outlineSubtle,
    error = error,
    onError = onError,
    scrim = scrim,
)

private fun FoodColors.toDarkScheme() = darkColorScheme(
    primary = primary,
    onPrimary = onPrimary,
    primaryContainer = primaryMuted,
    onPrimaryContainer = onPrimaryMuted,
    secondary = secondary,
    onSecondary = onSecondary,
    secondaryContainer = secondaryMuted,
    onSecondaryContainer = onSecondaryMuted,
    tertiary = tertiary,
    onTertiary = onTertiary,
    background = background,
    onBackground = onBackground,
    surface = surface,
    onSurface = onSurface,
    surfaceVariant = secondaryMuted,
    onSurfaceVariant = onSurfaceVariant,
    outline = outline,
    outlineVariant = outlineSubtle,
    error = error,
    onError = onError,
    scrim = scrim,
)

@Composable
fun AppTheme(
    themeMode: ThemeMode = ThemeMode.System,
    content: @Composable () -> Unit,
) {
    val darkTheme = when (themeMode) {
        ThemeMode.Light -> false
        ThemeMode.Dark -> true
        ThemeMode.System -> isSystemInDarkTheme()
    }
    val colors = if (darkTheme) DarkFoodColors else LightFoodColors
    val tokens = FoodThemeTokens(
        colors = colors,
        spacing = DefaultFoodSpacing,
        shapes = DefaultFoodShapes,
        elevation = DefaultFoodElevation,
    )
    CompositionLocalProvider(LocalFoodTheme provides tokens) {
        MaterialTheme(
            colorScheme = if (darkTheme) colors.toDarkScheme() else colors.toLightScheme(),
            typography = FoodTypography,
            shapes = tokens.shapes.toMaterial(),
            content = content,
        )
    }
}
