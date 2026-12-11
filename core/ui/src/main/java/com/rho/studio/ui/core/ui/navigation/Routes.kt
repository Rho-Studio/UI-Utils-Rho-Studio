/**
 * ██████╗ ██╗  ██╗ ██████╗     ███████╗████████╗██╗   ██╗██████╗ ██╗ ██████╗
 * ██╔══██╗██║  ██║██╔═══██╗    ██╔════╝╚══██╔══╝██║   ██║██╔══██╗██║██╔═══██╗
 * ██████╔╝███████║██║   ██║    ███████╗   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██╔══██╗██╔══██║██║   ██║    ╚════██║   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██║  ██║██║  ██║╚██████╔╝    ███████╗   ██║   ╚██████╔╝██████╔╝██║╚██████╔╝
 * ╚═╝  ╚═╝╚═╝  ╚═╝ ╚═════╝     ╚══════╝   ╚═╝    ╚═════╝ ╚═════╝ ╚═╝ ╚═════╝
 *
 * ============================================================================
 * File:         Routes.kt
 * Author:       Alexis Tercero
 * Email:        alexis.tercero@rho.studio
 * Date:         2026-12-04
 * ============================================================================
 * Description:
 *      Type-safe navigation destination contracts using Kotlinx Serialization
 *      for compiler-checked Compose Navigation.
 * ============================================================================
 */
package com.rho.studio.ui.core.ui.navigation

import kotlinx.serialization.Serializable

/**
 * Sealed contract interface representing all type-safe navigation destinations
 * within the Rho Studio application.
 */
@Serializable
sealed interface AppRoute {

    /** Public authentication entry point route contract. */
    @Serializable
    data object LoginRoute : AppRoute

    /** Primary authenticated dashboard home route contract. */
    @Serializable
    data object HomeRoute : AppRoute

    /** Authenticated user profile management route contract. */
    @Serializable
    data object ProfileRoute : AppRoute

    /**
     * Parameterized route contract for viewing loan detail information.
     * @property loanId Unique business identifier for the target loan record.
     */
    @Serializable
    data class LoanDetailRoute(val loanId: String) : AppRoute

    /** Authenticated account balance details route contract. */
    @Serializable
    data object BalanceRoute : AppRoute

    /** Onboarding welcome screen route contract. */
    @Serializable
    data object OnboardingWelcomeRoute : AppRoute

    /** Onboarding privacy notice & express consent route contract. */
    @Serializable
    data object ConsentNoticeRoute : AppRoute

    /** Onboarding KYC identity data collection form route contract. */
    @Serializable
    data object KycFormRoute : AppRoute

    /** Onboarding KYC completion success route contract. */
    @Serializable
    data object KycSuccessRoute : AppRoute
}
