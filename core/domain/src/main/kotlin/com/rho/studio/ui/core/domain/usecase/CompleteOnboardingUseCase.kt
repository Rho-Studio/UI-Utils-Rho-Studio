/**
 * ██████╗ ██╗  ██╗ ██████╗     ███████╗████████╗██╗   ██╗██████╗ ██╗ ██████╗
 * ██╔══██╗██║  ██║██╔═══██╗    ██╔════╝╚══██╔══╝██║   ██║██╔══██╗██║██╔═══██╗
 * ██████╔╝███████║██║   ██║    ███████╗   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██╔══██╗██╔══██║██║   ██║    ╚════██║   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██║  ██║██║  ██║╚██████╔╝    ███████╗   ██║   ╚██████╔╝██████╔╝██║╚██████╔╝
 * ╚═╝  ╚═╝╚═╝  ╚═╝ ╚═════╝     ╚══════╝   ╚═╝    ╚═════╝ ╚═════╝ ╚═╝ ╚═════╝
 *
 * ============================================================================
 * File:         CompleteOnboardingUseCase.kt
 * Author:       Alexis Tercero
 * Email:        alexis.tercero@rho.studio
 * Date:         2026-12-14
 * ============================================================================
 * Description:
 *      Domain interactor marking customer onboarding as completed in persistence.
 * ============================================================================
 */
package com.rho.studio.ui.core.domain.usecase

import com.rho.studio.ui.core.domain.repository.SessionRepository
import javax.inject.Inject

/**
 * Interactor setting onboarding status to completed.
 *
 * @return `true` upon successful persistence.
 */
class CompleteOnboardingUseCase @Inject constructor(
    private val repository: SessionRepository,
) : BaseUseCase<Unit, Boolean>() {

    override suspend fun execute(parameters: Unit): Boolean {
        repository.setOnboardingCompleted(true)
        return true
    }
}
