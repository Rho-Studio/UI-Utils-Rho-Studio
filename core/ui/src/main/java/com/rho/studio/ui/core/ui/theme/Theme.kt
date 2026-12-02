/**
 * ██████╗ ██╗  ██╗ ██████╗     ███████╗████████╗██╗   ██╗██████╗ ██╗ ██████╗
 * ██╔══██╗██║  ██║██╔═══██╗    ██╔════╝╚══██╔══╝██║   ██║██╔══██╗██║██╔═══██╗
 * ██████╔╝███████║██║   ██║    ███████╗   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██╔══██╗██╔══██║██║   ██║    ╚════██║   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██║  ██║██║  ██║╚██████╔╝    ███████╗   ██║   ╚██████╔╝██████╔╝██║╚██████╔╝
 * ╚═╝  ╚═╝╚═╝  ╚═╝ ╚═════╝     ╚══════╝   ╚═╝    ╚═════╝ ╚═════╝ ╚═╝ ╚═════╝
 *
 * ============================================================================
 * File:         Theme.kt
 * Author:       Alexis Tercero
 * Email:        alexis.tercero@rho.studio
 * Date:         2026-11-30
 * ============================================================================
 * Description:
 *      Primary Material 3 theme wrapper for Rho Studio UI. Configures custom
 *      light and dark color schemes aligned with the official Rho Studio brand
 *      palette (RhoRed, RhoDarkRed, SilverGray, RhoStrongGray).
 * ============================================================================
 */
package com.rho.studio.ui.core.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.rho.studio.ui.core.domain.model.ThemeMode

private val DarkColorScheme = darkColorScheme(
    primary = RhoRed,
    onPrimary = White,
    primaryContainer = RhoDarkRed,
    onPrimaryContainer = White,
    secondary = SilverGray,
    onSecondary = Black,
    secondaryContainer = RhoStrongGray,
    onSecondaryContainer = White,
    tertiary = SuccessGreen,
    onTertiary = Black,
    background = Black,
    onBackground = White,
    surface = RhoStrongGray,
    onSurface = White,
    surfaceVariant = DarkGray,
    onSurfaceVariant = SilverGray,
    error = ErrorRed,
    onError = White,
)

private val LightColorScheme = lightColorScheme(
    primary = RhoRed,
    onPrimary = White,
    primaryContainer = RhoDarkRed,
    onPrimaryContainer = White,
    secondary = DarkGray,
    onSecondary = White,
    secondaryContainer = SilverGray,
    onSecondaryContainer = Black,
    tertiary = SuccessGreen,
    onTertiary = White,
    background = BackgroundLightGray,
    onBackground = Black,
    surface = White,
    onSurface = Black,
    surfaceVariant = SilverGray,
    onSurfaceVariant = RhoStrongGray,
    error = ErrorRed,
    onError = White,
)

/**
 * Main theme composable enforcing Rho Studio brand aesthetics across Material 3 components.
 *
 * @param themeMode Currently active ThemeMode (DARK, LIGHT, SYSTEM).
 * @param darkTheme Whether the system is in dark theme (fallback).
 * @param dynamicColor Whether to allow Android 12+ dynamic wallpaper colors (defaults to false for brand consistency).
 * @param content The composable UI content tree.
 */
@Composable
fun UITheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val isDark = when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> darkTheme
    }

    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        isDark -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content,
    )
}
