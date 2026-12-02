/**
 * ██████╗ ██╗  ██╗ ██████╗     ███████╗████████╗██╗   ██╗██████╗ ██╗ ██████╗
 * ██╔══██╗██║  ██║██╔═══██╗    ██╔════╝╚══██╔══╝██║   ██║██╔══██╗██║██╔═══██╗
 * ██████╔╝███████║██║   ██║    ███████╗   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██╔══██╗██╔══██║██║   ██║    ╚════██║   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██║  ██║██║  ██║╚██████╔╝    ███████╗   ██║   ╚██████╔╝██████╔╝██║╚██████╔╝
 * ╚═╝  ╚═╝╚═╝  ╚═╝ ╚═════╝     ╚══════╝   ╚═╝    ╚═════╝ ╚═════╝ ╚═╝ ╚═════╝
 *
 * ============================================================================
 * File:         ProfileMenuOption.kt
 * Author:       Alexis Tercero
 * Email:        alexis.tercero@rho.studio
 * Date:         2026-11-30
 * ============================================================================
 * Description:
 *      Data class representing an item entry in the Profile screen settings menu.
 * ============================================================================
 */
package com.rho.studio.ui.features.profile.model

import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Data class representing a profile setting item.
 *
 * @property id Unique identifier for the menu option.
 * @property title Display label of the menu item.
 * @property subtitle Optional subtitle / secondary text (e.g., timezone details).
 * @property value Optional trailing value string (e.g. language choice).
 * @property icon Leading vector icon.
 * @property isDestructive True if this action is destructive (e.g. logout button).
 */
data class ProfileMenuOption(
    val id: String,
    val title: String,
    val subtitle: String? = null,
    val value: String? = null,
    val icon: ImageVector,
    val isDestructive: Boolean = false,
)
