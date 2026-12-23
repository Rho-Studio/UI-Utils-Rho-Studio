/** https://rho.studio/
 * ██████╗ ██╗  ██╗ ██████╗     ███████╗████████╗██╗   ██╗██████╗ ██╗ ██████╗
 * ██╔══██╗██║  ██║██╔═══██╗    ██╔════╝╚══██╔══╝██║   ██║██╔══██╗██║██╔═══██╗
 * ██████╔╝███████║██║   ██║    ███████╗   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██╔══██╗██╔══██║██║   ██║    ╚════██║   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██║  ██║██║  ██║╚██████╔╝    ███████║   ██║   ╚██████╔╝██████╔╝██║╚██████╔╝
 * ╚═╝  ╚═╝╚═╝  ╚═╝ ╚═════╝  ██ ╚══════╝   ╚═╝    ╚═════╝ ╚═════╝ ╚═╝ ╚═════╝
 * ============================================================================
 * File:         LoansNavGraph.kt
 * Author:       Alexis Tercero
 * Email:        alexis.tercero@rho.studio
 * Date:         2026-12-23
 * ============================================================================
 * Description:
 *      Encapsulates the Loans navigation subgraph within the :features:loans module.
 * ============================================================================
 */
package com.rho.studio.ui.features.loans.navigation

import androidx.lifecycle.ViewModelProvider
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.rho.studio.ui.core.ui.navigation.AppRoute
import com.rho.studio.ui.features.loans.LoanDetailScreen
import com.rho.studio.ui.features.loans.LoanDetailViewModel

/**
 * Encapsulates the Loan Detail navigation subgraph within the :features:loans module.
 *
 * @param navController App root navigation controller.
 * @param userFactoryProvider Supplier providing ViewModelProvider.Factory for UserComponent dependencies.
 */
fun NavGraphBuilder.loansNavGraph(
    navController: NavController,
    userFactoryProvider: () -> ViewModelProvider.Factory,
) {
    composable<AppRoute.LoanDetailRoute> { backStackEntry ->
        val loanViewModel: LoanDetailViewModel = androidx.lifecycle.viewmodel.compose.viewModel(factory = userFactoryProvider())
        val route: AppRoute.LoanDetailRoute = backStackEntry.toRoute()

        LoanDetailScreen(
            loanId = route.loanId,
            viewModel = loanViewModel,
            onBackClick = { navController.popBackStack() },
        )
    }
}
