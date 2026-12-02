/**
 * ██████╗ ██╗  ██╗ ██████╗     ███████╗████████╗██╗   ██╗██████╗ ██╗ ██████╗
 * ██╔══██╗██║  ██║██╔═══██╗    ██╔════╝╚══██╔══╝██║   ██║██╔══██╗██║██╔═══██╗
 * ██████╔╝███████║██║   ██║    ███████╗   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██╔══██╗██╔══██║██║   ██║    ╚════██║   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██║  ██║██║  ██║╚██████╔╝    ███████╗   ██║   ╚██████╔╝██████╔╝██║╚██████╔╝
 * ╚═╝  ╚═╝╚═╝  ╚═╝ ╚═════╝     ╚══════╝   ╚═╝    ╚═════╝ ╚═════╝ ╚═╝ ╚═════╝
 *
 * ============================================================================
 * File:         ProfileViewModel.kt
 * Author:       Alexis Tercero
 * Email:        alexis.tercero@rho.studio
 * Date:         2026-11-30
 * ============================================================================
 * Description:
 *      ViewModel for the Profile feature module. Manages user profile state,
 *      settings options, and logout transactions.
 * ============================================================================
 */
package com.rho.studio.ui.features.profile

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material.icons.filled.Schedule
import com.rho.studio.ui.core.data.manager.SessionManager
import com.rho.studio.ui.core.domain.model.User
import com.rho.studio.ui.core.domain.usecase.LogoutUseCase
import com.rho.studio.ui.core.ui.base.BaseViewModel
import com.rho.studio.ui.features.profile.model.ProfileMenuOption
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

class ProfileViewModel @Inject constructor(
    private val sessionManager: SessionManager,
    private val logoutUseCase: LogoutUseCase,
) : BaseViewModel() {

    private val _currentUser = MutableStateFlow<User?>(sessionManager.getCurrentUser())
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    private val _menuOptions = MutableStateFlow(
        listOf(
            ProfileMenuOption(
                id = "general",
                title = "General",
                icon = Icons.Default.PersonOutline,
            ),
            ProfileMenuOption(
                id = "devices",
                title = "Devices",
                icon = Icons.Default.Devices,
            ),
            ProfileMenuOption(
                id = "language",
                title = "Language",
                value = "English",
                icon = Icons.Default.Language,
            ),
            ProfileMenuOption(
                id = "timezone",
                title = "Timezone",
                subtitle = "UTC +01:00 Europe/London",
                icon = Icons.Default.Schedule,
            ),
            ProfileMenuOption(
                id = "logout",
                title = "Log out",
                icon = Icons.AutoMirrored.Filled.Logout,
                isDestructive = true,
            ),
        )
    )
    val menuOptions: StateFlow<List<ProfileMenuOption>> = _menuOptions.asStateFlow()

    fun onOptionClick(optionId: String) {
        if (optionId == "logout") {
            logout()
        }
    }

    fun logout() {
        launchWithLoading({
            logoutUseCase(Unit)
        })
    }
}
