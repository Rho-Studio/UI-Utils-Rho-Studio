/**
 * ██████╗ ██╗  ██╗ ██████╗     ███████╗████████╗██╗   ██╗██████╗ ██╗ ██████╗
 * ██╔══██╗██║  ██║██╔═══██╗    ██╔════╝╚══██╔══╝██║   ██║██╔══██╗██║██╔═══██╗
 * ██████╔╝███████║██║   ██║    ███████╗   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██╔══██╗██╔══██║██║   ██║    ╚════██║   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██║  ██║██║  ██║╚██████╔╝    ███████╗   ██║   ╚██████╔╝██████╔╝██║╚██████╔╝
 * ╚═╝  ╚═╝╚═╝  ╚═╝ ╚═════╝     ╚══════╝   ╚═╝    ╚═════╝ ╚═════╝ ╚═╝ ╚═════╝
 *
 * ============================================================================
 * File:         RhoGlassCard.kt
 * Author:       Alexis Tercero
 * Email:        alexis.tercero@rho.studio
 * Date:         2026-12-15
 * ============================================================================
 * Description:
 *      Reusable Glassmorphism Card Container composable. Provides a high-legibility
 *      translucent frosted glass card with customizable color tint, specular border,
 *      and diagonal ambient sheen layer.
 * ============================================================================
 */
package com.rho.studio.ui.core.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Reusable Glassmorphism Card Container for Rho Studio UI.
 *
 * Provides a translucent frosted glass aesthetic with a subtle white specular border
 * and diagonal ambient sheen, ensuring high text contrast and legibility without text blurring.
 *
 * @param modifier Custom layout modifier.
 * @param backgroundColor Translucent glass background color tint (defaults to translucent dark surface).
 * @param borderColor Specular glass stroke border color (defaults to subtle white opacity).
 * @param shape Card shape (defaults to 24.dp rounded corners).
 * @param borderWidth Thickness of the specular border stroke.
 * @param content Inner composable content slot.
 */
@Composable
fun RhoGlassCard(
    modifier: Modifier = Modifier,
    backgroundColor: Color = Color(0xFF1E1E1E).copy(alpha = 0.75f),
    borderColor: Color = Color.White.copy(alpha = 0.28f),
    shape: Shape = RoundedCornerShape(24.dp),
    borderWidth: Dp = 1.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier
            .clip(shape)
            .border(
                border = BorderStroke(borderWidth, borderColor),
                shape = shape,
            ),
        shape = shape,
        color = backgroundColor,
        tonalElevation = 8.dp,
    ) {
        Box(
            modifier = Modifier
                .background(backgroundColor)
                .drawWithContent {
                    drawContent()
                    // Specular Diagonal Ambient Sheen Layer
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.15f),
                                Color.White.copy(alpha = 0.03f),
                                Color.Transparent,
                                Color.White.copy(alpha = 0.08f),
                            ),
                            start = Offset(0f, 0f),
                            end = Offset(size.width, size.height),
                        ),
                    )
                },
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                content = content,
            )
        }
    }
}
