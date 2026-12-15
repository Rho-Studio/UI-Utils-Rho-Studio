/**
 * ██████╗ ██╗  ██╗ ██████╗     ███████╗████████╗██╗   ██╗██████╗ ██╗ ██████╗
 * ██╔══██╗██║  ██║██╔═══██╗    ██╔════╝╚══██╔══╝██║   ██║██╔══██╗██║██╔═══██╗
 * ██████╔╝███████║██║   ██║    ███████╗   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██╔══██╗██╔══██║██║   ██║    ╚════██║   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██║  ██║██║  ██║╚██████╔╝    ███████╗   ██║   ╚██████╔╝██████╔╝██║╚██████╔╝
 * ╚═╝  ╚═╝╚═╝  ╚═╝ ╚═════╝     ╚══════╝   ╚═╝    ╚═════╝ ╚═════╝ ╚═╝ ╚═════╝
 *
 * ============================================================================
 * File:         MockOnboardingRemoteDataSource.kt
 * Author:       Alexis Tercero
 * Email:        alexis.tercero@rho.studio
 * Date:         2026-12-15
 * ============================================================================
 * Description:
 *      Mock remote data source simulating POST /api/v1/RhoStudioOnboard backend service.
 * ============================================================================
 */
package com.rho.studio.ui.core.data.remote

import com.rho.studio.ui.core.domain.model.OnboardSubmissionRequest
import com.rho.studio.ui.core.domain.model.OnboardSubmissionResponse
import kotlinx.coroutines.delay
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Mock remote data source providing simulated HTTP responses for POST /api/v1/RhoStudioOnboard.
 */
@Singleton
class MockOnboardingRemoteDataSource @Inject constructor() {

    suspend fun submitOnboarding(request: OnboardSubmissionRequest): OnboardSubmissionResponse {
        // Simulate network latency for development stage
        delay(300)
        return OnboardSubmissionResponse(
            success = true,
            onboardId = "ONB-${System.currentTimeMillis() % 100000}",
            message = "Onboarding completed successfully for ${request.fullName}",
        )
    }
}
