/**
 * ██████╗ ██╗  ██╗ ██████╗     ███████╗████████╗██╗   ██╗██████╗ ██╗ ██████╗
 * ██╔══██╗██║  ██║██╔═══██╗    ██╔════╝╚══██╔══╝██║   ██║██╔══██╗██║██╔═══██╗
 * ██████╔╝███████║██║   ██║    ███████╗   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██╔══██╗██╔══██║██║   ██║    ╚════██║   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██║  ██║██║  ██║╚██████╔╝    ███████╗   ██║   ╚██████╔╝██████╔╝██║╚██████╔╝
 * ╚═╝  ╚═╝╚═╝  ╚═╝ ╚═════╝     ╚══════╝   ╚═╝    ╚═════╝ ╚═════╝ ╚═╝ ╚═════╝
 *
 * ============================================================================
 * File:         SubmitOnboardingUseCase.kt
 * Author:       Alexis Tercero
 * Email:        alexis.tercero@rho.studio
 * Date:         2026-12-15
 * ============================================================================
 * Description:
 *      Domain interactor submitting onboarding payload to POST /api/v1/RhoStudioOnboard.
 * ============================================================================
 */
package com.rho.studio.ui.core.domain.usecase

import com.rho.studio.ui.core.domain.model.OnboardSubmissionRequest
import com.rho.studio.ui.core.domain.model.OnboardSubmissionResponse
import com.rho.studio.ui.core.domain.repository.OnboardingRepository
import javax.inject.Inject

/**
 * Interactor submitting customer onboarding verification payload.
 */
class SubmitOnboardingUseCase @Inject constructor(
    private val repository: OnboardingRepository,
) : BaseUseCase<OnboardSubmissionRequest, OnboardSubmissionResponse>() {

    override suspend fun execute(parameters: OnboardSubmissionRequest): OnboardSubmissionResponse {
        return repository.submitOnboarding(parameters)
    }
}
