/**
 * ██████╗ ██╗  ██╗ ██████╗     ███████╗████████╗██╗   ██╗██████╗ ██╗ ██████╗
 * ██╔══██╗██║  ██║██╔═══██╗    ██╔════╝╚══██╔══╝██║   ██║██╔══██╗██║██╔═══██╗
 * ██████╔╝███████║██║   ██║    ███████╗   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██╔══██╗██╔══██║██║   ██║    ╚════██║   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██║  ██║██║  ██║╚██████╔╝    ███████╗   ██║   ╚██████╔╝██████╔╝██║╚██████╔╝
 * ╚═╝  ╚═╝╚═╝  ╚═╝ ╚═════╝     ╚══════╝   ╚═╝    ╚═════╝ ╚═════╝ ╚═╝ ╚═════╝
 *
 * ============================================================================
 * File:         RhoGlassBackground.kt
 * Author:       Alexis Tercero
 * Email:        alexis.tercero@rho.studio
 * Date:         2026-11-30
 * ============================================================================
 * Description:
 *      Global background composable modifier implementing the signature Rho Studio
 *      frosted glass background. Preserves the brand color gradient palette
 *      for both light and dark themes while adding frosted glass ambient tinting
 *      and a specular diagonal glass sheen layer.
 * ============================================================================
 */
package com.rho.studio.ui.core.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/**
 * Modifier extension composable rendering the Rho Studio frosted glass background.
 * Adapts between Dark and Light Rho Studio gradients according to MaterialTheme.
 */
@Composable
fun Modifier.rhoGlassBackground(): Modifier {
    val isDarkTheme = MaterialTheme.colorScheme.background == Black

    val brandGradientColors = if (isDarkTheme) {
        listOf(
            RhoRed,
            RhoDarkRed,
            SilverGray.copy(alpha = 0.70f),
            RhoStrongGray,
            Black,
        )
    } else {
        listOf(
            RhoRed,
            SilverGray,
            BackgroundLightGray,
            White,
            Color(0xFFE8E8E8),
        )
    }

    val topTintAlpha = if (isDarkTheme) 0.16f else 0.28f
    val bottomTintAlpha = if (isDarkTheme) 0.30f else 0.10f

    return this.drawBehind {
        // 1. Base Rho Studio Brand Color Gradient
        drawRect(brush = Brush.verticalGradient(colors = brandGradientColors))

        // 2. Ambient Frosted Glass Tint
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.White.copy(alpha = topTintAlpha),
                    Color.Transparent,
                    Color.Black.copy(alpha = bottomTintAlpha),
                ),
            ),
        )

        // 3. Specular Glass Diagonal Sheen
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.22f),
                    Color.White.copy(alpha = 0.05f),
                    Color.Transparent,
                    Color.White.copy(alpha = 0.12f),
                ),
                start = Offset(0f, 0f),
                end = Offset(size.width, size.height),
            ),
        )
    }
}
