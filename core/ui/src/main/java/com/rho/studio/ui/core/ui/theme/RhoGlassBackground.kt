/**
 * ██████╗ ██╗  ██╗ ██████╗     ███████╗████████╗██╗   ██╗██████╗ ██╗ ██████╗
 * ██╔══██╗██║  ██║██╔═══██╗    ██╔════╝╚══██╔══╝██║   ██║██╔══██╗██║██╔═══██╗
 * ██████╔╝███████║██║   ██║    ███████╗   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██╔══██╗██╔══██║██║   ██║    ╚════██║   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██║  ██║██║  ██║╚██████╔╝    ███████║   ██║   ╚██████╔╝██████╔╝██║╚██████╔╝
 * ╚═╝  ╚═╝╚═╝  ╚═╝ ╚═════╝     ╚══════╝   ╚═╝    ╚═════╝ ╚═════╝ ╚═╝ ╚═════╝
 *
 * ============================================================================
 * File:         RhoGlassBackground.kt
 * Author:       Alexis Tercero
 * Email:        alexis.tercero@rho.studio
 * Date:         2026-11-30
 * ============================================================================
 * Description:
 *      Global background extension modifier implementing the signature Rho Studio
 *      frosted glass background. Preserves the brand color gradient palette
 *      (RhoRed to RhoDarkRed to SilverGray to Black) while adding frosted glass
 *      ambient tinting and a specular diagonal glass sheen layer.
 * ============================================================================
 */
package com.rho.studio.ui.core.ui.theme

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/**
 * Modifier extension that renders the global Rho Studio frosted glass background.
 * Preserves the brand vertical color gradient (RhoRed -> RhoDarkRed -> SilverGray -> RhoStrongGray -> Black)
 * while overlaying an ambient frosted glass tint and a specular glass diagonal sheen.
 */
fun Modifier.rhoGlassBackground(): Modifier = this.drawBehind {
    // 1. Base Rho Studio Brand Color Gradient
    val brandGradient = Brush.verticalGradient(
        colors = listOf(
            RhoRed,
            RhoDarkRed,
            SilverGray.copy(alpha = 0.70f),
            RhoStrongGray,
            Black,
        )
    )
    drawRect(brush = brandGradient)

    // 2. Ambient Frosted Glass Tint (Light specular top glow, dark depth bottom)
    val frostedGlassTint = Brush.verticalGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.16f),
            Color.Transparent,
            Color.Black.copy(alpha = 0.30f)
        )
    )
    drawRect(brush = frostedGlassTint)

    // 3. Specular Glass Diagonal Sheen
    val glassSpecularSheen = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.22f),
            Color.White.copy(alpha = 0.05f),
            Color.Transparent,
            Color.White.copy(alpha = 0.10f)
        ),
        start = Offset(0f, 0f),
        end = Offset(size.width, size.height)
    )
    drawRect(brush = glassSpecularSheen)
}
