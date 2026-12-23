/** https://rho.studio/
 * ██████╗ ██╗  ██╗ ██████╗     ███████╗████████╗██╗   ██╗██████╗ ██╗ ██████╗
 * ██╔══██╗██║  ██║██╔═══██╗    ██╔════╝╚══██╔══╝██║   ██║██╔══██╗██║██╔═══██╗
 * ██████╔╝███████║██║   ██║    ███████╗   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██╔══██╗██╔══██║██║   ██║    ╚════██║   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██║  ██║██║  ██║╚██████╔╝    ███████║   ██║   ╚██████╔╝██████╔╝██║╚██████╔╝
 * ╚═╝  ╚═╝╚═╝  ╚═╝ ╚═════╝  ██ ╚══════╝   ╚═╝    ╚═════╝ ╚═════╝ ╚═╝ ╚═════╝
 * ============================================================================
 * File:         AuthNavGraph.kt
 * Author:       Alexis Tercero
 * Email:        alexis.tercero@rho.studio
 * Date:         2026-12-23
 * ============================================================================
 * Description:
 *      Encapsulates the Authentication navigation subgraph within the
 *      :features:auth module using NavGraphBuilder extension functions.
 * ============================================================================
 */
package com.rho.studio.ui.features.auth.navigation

import androidx.lifecycle.ViewModelProvider
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.rho.studio.ui.core.ui.navigation.AppRoute
import com.rho.studio.ui.features.auth.LoginScreen
import com.rho.studio.ui.features.auth.LoginViewModel

/**
 * Encapsulates the Authentication navigation subgraph within the :features:auth module.
 *
 * @param appFactory ViewModelProvider.Factory for AppScope dependencies.
 */
fun NavGraphBuilder.authNavGraph(
    appFactory: ViewModelProvider.Factory,
) {
    composable<AppRoute.LoginRoute> {
        val loginViewModel: LoginViewModel = androidx.lifecycle.viewmodel.compose.viewModel(factory = appFactory)
        LoginScreen(viewModel = loginViewModel)
    }

    //DEV FUTURE SIGNUP ROUTE-SCREEN
}
