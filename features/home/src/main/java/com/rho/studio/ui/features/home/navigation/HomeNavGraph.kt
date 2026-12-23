/** https://rho.studio/
 * ██████╗ ██╗  ██╗ ██████╗     ███████╗████████╗██╗   ██╗██████╗ ██╗ ██████╗
 * ██╔══██╗██║  ██║██╔═══██╗    ██╔════╝╚══██╔══╝██║   ██║██╔══██╗██║██╔═══██╗
 * ██████╔╝███████║██║   ██║    ███████╗   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██╔══██╗██╔══██║██║   ██║    ╚════██║   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██║  ██║██║  ██║╚██████╔╝    ███████║   ██║   ╚██████╔╝██████╔╝██║╚██████╔╝
 * ╚═╝  ╚═╝╚═╝  ╚═╝ ╚═════╝  ██ ╚══════╝   ╚═╝    ╚═════╝ ╚═════╝ ╚═╝ ╚═════╝
 * ============================================================================
 * File:         HomeNavGraph.kt
 * Author:       Alexis Tercero
 * Email:        alexis.tercero@rho.studio
 * Date:         2026-12-23
 * ============================================================================
 * Description:
 *      Encapsulates the Home navigation subgraph within the :features:home module.
 * ============================================================================
 */
package com.rho.studio.ui.features.home.navigation

import androidx.lifecycle.ViewModelProvider
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.rho.studio.ui.core.data.manager.ThemeManager
import com.rho.studio.ui.core.ui.headers.HeaderViewModel
import com.rho.studio.ui.core.ui.navigation.AppRoute
import com.rho.studio.ui.features.home.HomeScreen
import com.rho.studio.ui.features.home.HomeViewModel

/**
 * Encapsulates the Home dashboard navigation subgraph within the :features:home module.
 *
 * @param navController App root navigation controller.
 * @param themeManager Global theme manager.
 * @param userFactoryProvider Supplier providing ViewModelProvider.Factory for UserComponent dependencies.
 */
fun NavGraphBuilder.homeNavGraph(
    navController: NavController,
    themeManager: ThemeManager,
    userFactoryProvider: () -> ViewModelProvider.Factory,
) {
    composable<AppRoute.HomeRoute> {
        val factory = userFactoryProvider()
        val homeViewModel: HomeViewModel = androidx.lifecycle.viewmodel.compose.viewModel(factory = factory)
        val headerViewModel: HeaderViewModel = androidx.lifecycle.viewmodel.compose.viewModel(factory = factory)

        HomeScreen(
            homeViewModel = homeViewModel,
            headerViewModel = headerViewModel,
            themeManager = themeManager,
            onProfileClick = { navController.navigate(AppRoute.ProfileRoute) },
            onLoanClick = { loanId ->
                navController.navigate(AppRoute.LoanDetailRoute(loanId = loanId))
            },
            onBalanceClick = {
                navController.navigate(AppRoute.BalanceRoute)
            },
        )
    }
}
