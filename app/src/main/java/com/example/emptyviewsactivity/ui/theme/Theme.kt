package com.example.emptyviewsactivity.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = SleepPrimaryDark,
    onPrimary = SleepOnPrimaryDark,
    primaryContainer = SleepPrimaryContainerDark,
    onPrimaryContainer = SleepOnPrimaryContainerDark,
    secondary = SleepSecondaryDark,
    onSecondary = SleepOnSecondaryDark,
    secondaryContainer = SleepSecondaryContainerDark,
    onSecondaryContainer = SleepOnSecondaryContainerDark,
    tertiary = SleepTertiaryDark,
    onTertiary = SleepOnTertiaryDark,
    tertiaryContainer = SleepTertiaryContainerDark,
    onTertiaryContainer = SleepOnTertiaryContainerDark,
    error = SleepErrorDark,
    errorContainer = SleepErrorContainerDark,
    onErrorContainer = SleepOnErrorContainerDark,
    background = SleepBackgroundDark,
    onBackground = SleepOnBackgroundDark,
    surface = SleepSurfaceDark,
    onSurface = SleepOnSurfaceDark,
    surfaceVariant = SleepSurfaceVariantDark,
    onSurfaceVariant = SleepOnSurfaceVariantDark,
    outline = SleepOutlineDark,
    outlineVariant = SleepOutlineVariantDark,
    surfaceContainerLowest = SleepSurfaceContainerLowestDark,
    surfaceContainerLow = SleepSurfaceContainerLowDark,
    surfaceContainer = SleepSurfaceContainerDark,
    surfaceContainerHigh = SleepSurfaceContainerHighDark,
)

private val LightColorScheme = lightColorScheme(
    primary = SleepPrimaryLight,
    onPrimary = SleepOnPrimaryLight,
    primaryContainer = SleepPrimaryContainerLight,
    onPrimaryContainer = SleepOnPrimaryContainerLight,
    secondary = SleepSecondaryLight,
    onSecondary = SleepOnSecondaryLight,
    secondaryContainer = SleepSecondaryContainerLight,
    onSecondaryContainer = SleepOnSecondaryContainerLight,
    tertiary = SleepTertiaryLight,
    onTertiary = SleepOnTertiaryLight,
    tertiaryContainer = SleepTertiaryContainerLight,
    onTertiaryContainer = SleepOnTertiaryContainerLight,
    error = SleepErrorLight,
    errorContainer = SleepErrorContainerLight,
    onErrorContainer = SleepOnErrorContainerLight,
    background = SleepBackgroundLight,
    onBackground = SleepOnBackgroundLight,
    surface = SleepSurfaceLight,
    onSurface = SleepOnSurfaceLight,
    surfaceVariant = SleepSurfaceVariantLight,
    onSurfaceVariant = SleepOnSurfaceVariantLight,
    outline = SleepOutlineLight,
    outlineVariant = SleepOutlineVariantLight,
    surfaceContainerLowest = SleepSurfaceContainerLowestLight,
    surfaceContainerLow = SleepSurfaceContainerLowLight,
    surfaceContainer = SleepSurfaceContainerLight,
    surfaceContainerHigh = SleepSurfaceContainerHighLight,
)

@Composable
fun EmptyViewsActivityTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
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
