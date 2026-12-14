/**
 * ██████╗ ██╗  ██╗ ██████╗     ███████╗████████╗██╗   ██╗██████╗ ██╗ ██████╗
 * ██╔══██╗██║  ██║██╔═══██╗    ██╔════╝╚══██╔══╝██║   ██║██╔══██╗██║██╔═══██╗
 * ██████╔╝███████║██║   ██║    ███████╗   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██╔══██╗██╔══██║██║   ██║    ╚════██║   ██║   ██║   ██║██║  ██║██║██╔═══██╗
 * ██║  ██║██║  ██║╚██████╔╝    ███████╗   ██║   ╚██████╔╝██████╔╝██║╚██████╔╝
 * ╚═╝  ╚═╝╚═╝  ╚═╝ ╚═════╝     ╚══════╝   ╚═╝    ╚═════╝ ╚═════╝ ╚═╝ ╚═════╝
 *
 * ============================================================================
 * File:         CheckIsNewCustomerUseCase.kt
 * Author:       Alexis Tercero
 * Email:        alexis.tercero@rho.studio
 * Date:         2026-12-14
 * ============================================================================
 * Description:
 *      Domain interactor evaluating if the app launch is for a new customer
 *      who has not completed the onboarding flow.
 * ============================================================================
 */
package com.rho.studio.ui.core.domain.usecase

import com.rho.studio.ui.core.domain.repository.SessionRepository
import javax.inject.Inject

/**
 * Interactor checking whether the user is a new customer (onboarding not completed).
 *
 * @return `true` if user is a new customer who needs onboarding; `false` otherwise.
 */
class CheckIsNewCustomerUseCase @Inject constructor(
    private val repository: SessionRepository,
) : BaseUseCase<Unit, Boolean>() {

    override suspend fun execute(parameters: Unit): Boolean {
        return !repository.isOnboardingCompleted()
    }
}
