/**
 * ██████╗ ██╗  ██╗ ██████╗     ███████╗████████╗██╗   ██╗██████╗ ██╗ ██████╗
 * ██╔══██╗██║  ██║██╔═══██╗    ██╔════╝╚══██╔══╝██║   ██║██╔══██╗██║██╔═══██╗
 * ██████╔╝███████║██║   ██║    ███████╗   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██╔══██╗██╔══██║██║   ██║    ╚════██║   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██║  ██║██║  ██║╚██████╔╝    ███████╗   ██║   ╚██████╔╝██████╔╝██║╚██████╔╝
 * ╚═╝  ╚═╝╚═╝  ╚═╝ ╚═════╝     ╚══════╝   ╚═╝    ╚═════╝ ╚═════╝ ╚═╝ ╚═════╝
 *
 * ============================================================================
 * File:         ResetOnboardingTestStateUseCase.kt
 * Author:       Alexis Tercero
 * Email:        alexis.tercero@rho.studio
 * Date:         2026-12-15
 * ============================================================================
 * Description:
 *      Domain interactor clearing saved onboarding state to allow repeated emulator testing.
 * ============================================================================
 */
package com.rho.studio.ui.core.domain.usecase

import com.rho.studio.ui.core.domain.repository.OnboardingRepository
import javax.inject.Inject

/**
 * Interactor resetting onboarding state for development and testing iterations.
 */
class ResetOnboardingTestStateUseCase @Inject constructor(
    private val repository: OnboardingRepository,
) : BaseUseCase<Unit, Boolean>() {

    override suspend fun execute(parameters: Unit): Boolean {
        repository.resetTestOnboardingState()
        return true
    }
}
