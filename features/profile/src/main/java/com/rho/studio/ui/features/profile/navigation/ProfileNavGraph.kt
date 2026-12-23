/** https://rho.studio/
 * ██████╗ ██╗  ██╗ ██████╗     ███████╗████████╗██╗   ██╗██████╗ ██╗ ██████╗
 * ██╔══██╗██║  ██║██╔═══██╗    ██╔════╝╚══██╔══╝██║   ██║██╔══██╗██║██╔═══██╗
 * ██████╔╝███████║██║   ██║    ███████╗   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██╔══██╗██╔══██║██║   ██║    ╚════██║   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██║  ██║██║  ██║╚██████╔╝    ███████║   ██║   ╚██████╔╝██████╔╝██║╚██████╔╝
 * ╚═╝  ╚═╝╚═╝  ╚═╝ ╚═════╝  ██ ╚══════╝   ╚═╝    ╚═════╝ ╚═════╝ ╚═╝ ╚═════╝
 * ============================================================================
 * File:         ProfileNavGraph.kt
 * Author:       Alexis Tercero
 * Email:        alexis.tercero@rho.studio
 * Date:         2026-12-23
 * ============================================================================
 * Description:
 *      Encapsulates the Profile navigation subgraph within the :features:profile module.
 * ============================================================================
 */
package com.rho.studio.ui.features.profile.navigation

import androidx.lifecycle.ViewModelProvider
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.rho.studio.ui.core.ui.navigation.AppRoute
import com.rho.studio.ui.features.profile.ProfileScreen
import com.rho.studio.ui.features.profile.ProfileViewModel

/**
 * Encapsulates the Profile navigation subgraph within the :features:profile module.
 *
 * @param navController App root navigation controller.
 * @param userFactoryProvider Supplier providing ViewModelProvider.Factory for UserComponent dependencies.
 */
fun NavGraphBuilder.profileNavGraph(
    navController: NavController,
    userFactoryProvider: () -> ViewModelProvider.Factory,
) {
    composable<AppRoute.ProfileRoute> {
        val profileViewModel: ProfileViewModel = androidx.lifecycle.viewmodel.compose.viewModel(factory = userFactoryProvider())

        ProfileScreen(
            viewModel = profileViewModel,
            onBackClick = { navController.popBackStack() },
            onLogoutClick = { profileViewModel.logout() },
        )
    }
}
