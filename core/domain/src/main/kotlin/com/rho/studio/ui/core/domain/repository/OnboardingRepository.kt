/**
 * ██████╗ ██╗  ██╗ ██████╗     ███████╗████████╗██╗   ██╗██████╗ ██╗ ██████╗
 * ██╔══██╗██║  ██║██╔═══██╗    ██╔════╝╚══██╔══╝██║   ██║██╔══██╗██║██╔═══██╗
 * ██████╔╝███████║██║   ██║    ███████╗   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██╔══██╗██╔══██║██║   ██║    ╚════██║   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██║  ██║██║  ██║╚██████╔╝    ███████╗   ██║   ╚██████╔╝██████╔╝██║╚██████╔╝
 * ╚═╝  ╚═╝╚═╝  ╚═╝ ╚═════╝     ╚══════╝   ╚═╝    ╚═════╝ ╚═════╝ ╚═╝ ╚═════╝
 * ============================================================================
 * File:         OnboardingRepository.kt
 * Author:       Alexis Tercero
 * Email:        alexis.tercero@rho.studio
 * Date:         2026-12-15
 * ============================================================================
 * Description:
 *      Repository contract for backend onboarding submission and status verification.
 * ============================================================================
 */
package com.rho.studio.ui.core.domain.repository

import com.rho.studio.ui.core.domain.model.OnboardSubmissionRequest
import com.rho.studio.ui.core.domain.model.OnboardSubmissionResponse

/**
 * Interface defining persistence and server submission operations for onboarding.
 */
interface OnboardingRepository {
    suspend fun submitOnboarding(request: OnboardSubmissionRequest): OnboardSubmissionResponse
    suspend fun isOnboardingCompleted(): Boolean
    suspend fun resetTestOnboardingState()
}
