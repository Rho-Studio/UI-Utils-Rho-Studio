/**
 * ██████╗ ██╗  ██╗ ██████╗     ███████╗████████╗██╗   ██╗██████╗ ██╗ ██████╗
 * ██╔══██╗██║  ██║██╔═══██╗    ██╔════╝╚══██╔══╝██║   ██║██╔══██╗██║██╔═══██╗
 * ██████╔╝███████║██║   ██║    ███████╗   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██╔══██╗██╔══██║██║   ██║    ╚════██║   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██║  ██║██║  ██║╚██████╔╝    ███████╗   ██║   ╚██████╔╝██████╔╝██║╚██████╔╝
 * ╚═╝  ╚═╝╚═╝  ╚═╝ ╚═════╝     ╚══════╝   ╚═╝    ╚═════╝ ╚═════╝ ╚═╝ ╚═════╝
 *
 * ============================================================================
 * File:         ProfileMenuItem.kt (composable UI)
 * Author:       Alexis Tercero
 * Email:        alexis.tercero@rho.studio
 * Date:         2026-11-30
 * ============================================================================
 * Description:
 *      Adapter component delegating Profile setting entries to the core reusable
 *      OptionButton1RhoStudio component.
 * ============================================================================
 */
package com.rho.studio.ui.features.profile.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import com.rho.studio.ui.core.ui.R
import com.rho.studio.ui.core.ui.buttons.OptionButton1RhoStudio
import com.rho.studio.ui.core.ui.theme.RhoDarkRed
import com.rho.studio.ui.core.ui.theme.RhoStrongGray
import com.rho.studio.ui.features.profile.model.ProfileMenuOption

/**
 * Adapter composable wrapping [OptionButton1RhoStudio] for Profile menu items.
 *
 * @param option ProfileMenuOption configuration.
 * @param onClick Callback when the menu card is clicked.
 * @param modifier Custom layout modifier.
 */
@Composable
fun ProfileMenuItem(
    option: ProfileMenuOption,
    onClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val containerColor = if (option.isDestructive) {
        RhoDarkRed.copy(alpha = 0.90f)
    } else {
        Color.White.copy(alpha = 0.88f)
    }

    val borderColor = if (option.isDestructive) {
        colorResource(id = R.color.rho_red)
    } else {
        colorResource(id = R.color.rho_red).copy(alpha = 0.40f)
    }

    val titleColor = if (option.isDestructive) {
        Color.White
    } else {
        Color.Black
    }

    val subtitleColor = if (option.isDestructive) {
        Color.White.copy(alpha = 0.80f)
    } else {
        RhoStrongGray
    }

    val iconColor = if (option.isDestructive) {
        Color.White
    } else {
        colorResource(id = R.color.rho_red)
    }

    val iconBadgeColor = if (option.isDestructive) {
        colorResource(id = R.color.rho_red).copy(alpha = 0.40f)
    } else {
        colorResource(id = R.color.rho_red).copy(alpha = 0.14f)
    }

    val trailingIconColor = if (option.isDestructive) {
        Color.White
    } else {
        Color.Black
    }

    OptionButton1RhoStudio(
        title = option.title,
        icon = option.icon,
        onClick = { onClick(option.id) },
        modifier = modifier,
        subtitle = option.subtitle,
        valueText = option.value,
        containerColor = containerColor,
        borderColor = borderColor,
        titleColor = titleColor,
        subtitleColor = subtitleColor,
        iconColor = iconColor,
        iconBadgeColor = iconBadgeColor,
        trailingIconColor = trailingIconColor,
        showTrailingChevron = true,
    )
}
