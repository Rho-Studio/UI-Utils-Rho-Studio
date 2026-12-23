/** https://rho.studio/
 * ██████╗ ██╗  ██╗ ██████╗     ███████╗████████╗██╗   ██╗██████╗ ██╗ ██████╗
 * ██╔══██╗██║  ██║██╔═══██╗    ██╔════╝╚══██╔══╝██║   ██║██╔══██╗██║██╔═══██╗
 * ██████╔╝███████║██║   ██║    ███████╗   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██╔══██╗██╔══██║██║   ██║    ╚════██║   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██║  ██║██║  ██║╚██████╔╝    ███████║   ██║   ╚██████╔╝██████╔╝██║╚██████╔╝
 * ╚═╝  ╚═╝╚═╝  ╚═╝ ╚═════╝  ██ ╚══════╝   ╚═╝    ╚═════╝ ╚═════╝ ╚═╝ ╚═════╝
 * ============================================================================
 * File:         BalanceNavGraph.kt
 * Author:       Alexis Tercero
 * Email:        alexis.tercero@rho.studio
 * Date:         2026-12-23
 * ============================================================================
 * Description:
 *      Encapsulates the Balance navigation subgraph within the :features:balance module.
 * ============================================================================
 */
package com.rho.studio.ui.features.balance.navigation

import androidx.lifecycle.ViewModelProvider
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.rho.studio.ui.core.ui.navigation.AppRoute
import com.rho.studio.ui.features.balance.BalanceScreen
import com.rho.studio.ui.features.balance.BalanceViewModel

/**
 * Encapsulates the Balance navigation subgraph within the :features:balance module.
 *
 * @param navController App root navigation controller.
 * @param userFactoryProvider Supplier providing ViewModelProvider.Factory for UserComponent dependencies.
 */
fun NavGraphBuilder.balanceNavGraph(
    navController: NavController,
    userFactoryProvider: () -> ViewModelProvider.Factory,
) {
    composable<AppRoute.BalanceRoute> {
        val balanceViewModel: BalanceViewModel = androidx.lifecycle.viewmodel.compose.viewModel(factory = userFactoryProvider())

        BalanceScreen(
            viewModel = balanceViewModel,
            onBackClick = { navController.popBackStack() },
        )
    }
}
