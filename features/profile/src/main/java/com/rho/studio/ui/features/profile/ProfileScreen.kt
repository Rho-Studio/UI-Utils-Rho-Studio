/**
 * ██████╗ ██╗  ██╗ ██████╗     ███████╗████████╗██╗   ██╗██████╗ ██╗ ██████╗
 * ██╔══██╗██║  ██║██╔═══██╗    ██╔════╝╚══██╔══╝██║   ██║██╔══██╗██║██╔═══██╗
 * ██████╔╝███████║██║   ██║    ███████╗   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██╔══██╗██╔══██║██║   ██║    ╚════██║   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██║  ██║██║  ██║╚██████╔╝    ███████╗   ██║   ╚██████╔╝██████╔╝██║╚██████╔╝
 * ╚═╝  ╚═╝╚═╝  ╚═╝ ╚═════╝     ╚══════╝   ╚═╝    ╚═════╝ ╚═════╝ ╚═╝ ╚═════╝
 *
 * ============================================================================
 * File:         ProfileScreen.kt (composable UI)
 * Author:       Alexis Tercero
 * Email:        alexis.tercero@rho.studio
 * Date:         2026-11-30
 * ============================================================================
 * Description:
 *      The Profile feature screen of the Rho Studio application. Renders a
 *      frosted glass profile layout over the Rho Studio brand color gradient.
 *      Includes back navigation, notification bell action, avatar header with
 *      camera badge, and frosted glass setting option cards with black typography.
 * ============================================================================
 */
package com.rho.studio.ui.features.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.rho.studio.ui.core.ui.theme.rhoGlassBackground
import com.rho.studio.ui.features.profile.components.ProfileHeader
import com.rho.studio.ui.features.profile.components.ProfileMenuItem

/**
 * Profile feature screen composable.
 *
 * @param viewModel ProfileViewModel managing user profile state and options.
 * @param onBackClick Callback when top back arrow is clicked.
 * @param onLogoutClick Callback when logout option is selected.
 * @param modifier Custom layout modifier.
 */
@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel,
    onBackClick: () -> Unit,
    onLogoutClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val currentUser by viewModel.currentUser.collectAsState()
    val menuOptions by viewModel.menuOptions.collectAsState()

    val userName = currentUser?.name ?: "Alexis Tercero"
    val userEmail = currentUser?.email ?: "alexis.tercero@rho.studio"

    Box(
        modifier = modifier
            .fillMaxSize()
            .rhoGlassBackground(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
        ) {
            // Top Navigation Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.Black,
                    )
                }

                IconButton(onClick = { /* Notification action */ }) {
                    Icon(
                        imageVector = Icons.Default.Notifications,
                        contentDescription = "Notifications",
                        tint = Color.Black,
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Profile Header
            ProfileHeader(
                name = userName,
                email = userEmail,
                onCameraClick = { /* Edit photo action */ },
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Settings Menu List
            Column(
                modifier = Modifier.fillMaxWidth(),
            ) {
                menuOptions.forEach { option ->
                    ProfileMenuItem(
                        option = option,
                        onClick = { optionId ->
                            if (optionId == "logout") {
                                onLogoutClick()
                            } else {
                                viewModel.onOptionClick(optionId)
                            }
                        },
                    )
                }
            }
        }
    }
}
