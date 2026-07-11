package com.palmettodentalstudio.smile.core.ui.theme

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
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColors = lightColorScheme(
    primary = TealPrimary,
    onPrimary = TealOnPrimary,
    primaryContainer = TealContainer,
    onPrimaryContainer = TealOnContainer,
    secondary = GoldSecondary,
    onSecondary = TealOnPrimary,
    secondaryContainer = GoldContainer,
    onSecondaryContainer = GoldOnContainer,
    error = CoralEmergency,
    errorContainer = CoralContainer,
    onError = TealOnPrimary,
    onErrorContainer = CoralOnContainer,
    background = CreamBackground,
    onBackground = NeutralOnSurface,
    surface = CreamSurface,
    onSurface = NeutralOnSurface,
    surfaceVariant = CreamSurfaceVariant,
    onSurfaceVariant = NeutralOnSurfaceVariant,
    outline = NeutralOutline,
)

private val DarkColors = darkColorScheme(
    primary = TealPrimaryDark,
    onPrimary = TealContainerDark,
    primaryContainer = TealContainerDark,
    onPrimaryContainer = TealOnContainerDark,
    secondary = GoldSecondaryDark,
    onSecondary = GoldOnContainer,
    secondaryContainer = GoldContainerDark,
    onSecondaryContainer = GoldOnContainerDark,
    error = CoralEmergencyDark,
    errorContainer = CoralContainerDark,
    onError = CoralOnContainer,
    onErrorContainer = CoralOnContainerDark,
    background = CreamBackgroundDark,
    onBackground = NeutralOnSurfaceDark,
    surface = CreamSurfaceDark,
    onSurface = NeutralOnSurfaceDark,
    surfaceVariant = CreamSurfaceVariantDark,
    onSurfaceVariant = NeutralOnSurfaceVariantDark,
    outline = NeutralOutlineDark,
)

/**
 * Dynamic color (Material You) is deliberately opt-in and off by default:
 * a healthcare brand experience should stay on-brand rather than shift with
 * the patient's wallpaper. Pass [useDynamicColor] = true only if Palmetto
 * Dental Studio later asks for a more personalized look.
 */
@Composable
fun PalmettoSmileStudioTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    useDynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val colorScheme = when {
        useDynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ->
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        darkTheme -> DarkColors
        else -> LightColors
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = PalmettoTypography,
        content = content,
    )
}
