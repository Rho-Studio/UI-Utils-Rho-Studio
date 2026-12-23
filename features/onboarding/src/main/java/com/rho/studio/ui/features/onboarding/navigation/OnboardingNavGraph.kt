/** https://rho.studio/
 * ██████╗ ██╗  ██╗ ██████╗     ███████╗████████╗██╗   ██╗██████╗ ██╗ ██████╗
 * ██╔══██╗██║  ██║██╔═══██╗    ██╔════╝╚══██╔══╝██║   ██║██╔══██╗██║██╔═══██╗
 * ██████╔╝███████║██║   ██║    ███████╗   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██╔══██╗██╔══██║██║   ██║    ╚════██║   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██║  ██║██║  ██║╚██████╔╝    ███████║   ██║   ╚██████╔╝██████╔╝██║╚██████╔╝
 * ╚═╝  ╚═╝╚═╝  ╚═╝ ╚═════╝  ██ ╚══════╝   ╚═╝    ╚═════╝ ╚═════╝ ╚═╝ ╚═════╝
 * ============================================================================
 * File:         OnboardingNavGraph.kt
 * Author:       Alexis Tercero
 * Email:        alexis.tercero@rho.studio
 * Date:         2026-12-23
 * ============================================================================
 * Description:
 *      Encapsulates the Customer Onboarding navigation subgraph within the
 *      :features:onboarding module using NavGraphBuilder extension functions.
 * ============================================================================
 */
package com.rho.studio.ui.features.onboarding.navigation

import androidx.lifecycle.ViewModelProvider
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.rho.studio.ui.core.ui.navigation.AppRoute
import com.rho.studio.ui.features.onboarding.ConsentNoticeRouteScreen
import com.rho.studio.ui.features.onboarding.KycFormRouteScreen
import com.rho.studio.ui.features.onboarding.KycSuccessScreen
import com.rho.studio.ui.features.onboarding.OnboardingViewModel
import com.rho.studio.ui.features.onboarding.OnboardingWelcomeScreen

/**
 * Encapsulates the Customer Onboarding navigation subgraph within the :features:onboarding module.
 *
 * @param navController App root navigation controller.
 * @param userFactoryProvider Supplier providing ViewModelProvider.Factory for UserComponent dependencies.
 * @param onSessionManagerRefresh Callback to refresh session manager onboarding completion status.
 */
fun NavGraphBuilder.onboardingNavGraph(
    navController: NavController,
    userFactoryProvider: () -> ViewModelProvider.Factory,
    onSessionManagerRefresh: () -> Unit,
) {
    composable<AppRoute.OnboardingWelcomeRoute> {
        OnboardingWelcomeScreen(
            onGetStartedClick = {
                navController.navigate(AppRoute.ConsentNoticeRoute) {
                    popUpTo<AppRoute.OnboardingWelcomeRoute> { inclusive = true }
                }
            },
        )
    }

    composable<AppRoute.ConsentNoticeRoute> {
        val onboardingViewModel: OnboardingViewModel = androidx.lifecycle.viewmodel.compose.viewModel(factory = userFactoryProvider())
        ConsentNoticeRouteScreen(
            viewModel = onboardingViewModel,
            onConsentGranted = {
                navController.navigate(AppRoute.KycFormRoute) {
                    popUpTo<AppRoute.ConsentNoticeRoute> { inclusive = true }
                }
            },
        )
    }

    composable<AppRoute.KycFormRoute> {
        val onboardingViewModel: OnboardingViewModel = androidx.lifecycle.viewmodel.compose.viewModel(factory = userFactoryProvider())
        KycFormRouteScreen(
            viewModel = onboardingViewModel,
            onSubmitKycSuccess = {
                navController.navigate(AppRoute.KycSuccessRoute) {
                    popUpTo<AppRoute.KycFormRoute> { inclusive = true }
                }
            },
        )
    }

    composable<AppRoute.KycSuccessRoute> {
        val onboardingViewModel: OnboardingViewModel = androidx.lifecycle.viewmodel.compose.viewModel(factory = userFactoryProvider())
        KycSuccessScreen(
            onCompleteOnboarding = {
                onboardingViewModel.completeOnboarding()
                onSessionManagerRefresh()
                navController.navigate(AppRoute.HomeRoute) {
                    popUpTo<AppRoute.OnboardingWelcomeRoute> { inclusive = true }
                }
            },
        )
    }
}
