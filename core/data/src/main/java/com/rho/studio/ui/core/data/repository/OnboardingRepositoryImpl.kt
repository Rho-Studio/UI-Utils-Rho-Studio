/**
 * ██████╗ ██╗  ██╗ ██████╗     ███████╗████████╗██╗   ██╗██████╗ ██╗ ██████╗
 * ██╔══██╗██║  ██║██╔═══██╗    ██╔════╝╚══██╔══╝██║   ██║██╔══██╗██║██╔═══██╗
 * ██████╔╝███████║██║   ██║    ███████╗   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██╔══██╗██╔══██║██║   ██║    ╚════██║   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██║  ██║██║  ██║╚██████╔╝    ███████╗   ██║   ╚██████╔╝██████╔╝██║╚██████╔╝
 * ╚═╝  ╚═╝╚═╝  ╚═╝ ╚═════╝     ╚══════╝   ╚═╝    ╚═════╝ ╚═════╝ ╚═╝ ╚═════╝
 *
 * ============================================================================
 * File:         OnboardingRepositoryImpl.kt
 * Author:       Alexis Tercero
 * Email:        alexis.tercero@rho.studio
 * Date:         2026-12-15
 * ============================================================================
 * Description:
 *      Implementation of OnboardingRepository delegating backend API submissions
 *      to MockOnboardingRemoteDataSource and state to SessionRepository.
 * ============================================================================
 */
package com.rho.studio.ui.core.data.repository

import com.rho.studio.ui.core.data.remote.MockOnboardingRemoteDataSource
import com.rho.studio.ui.core.domain.model.OnboardSubmissionRequest
import com.rho.studio.ui.core.domain.model.OnboardSubmissionResponse
import com.rho.studio.ui.core.domain.repository.OnboardingRepository
import com.rho.studio.ui.core.domain.repository.SessionRepository
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of [OnboardingRepository] bridging mock backend endpoints and local DataStore persistence.
 */
@Singleton
class OnboardingRepositoryImpl @Inject constructor(
    private val remoteDataSource: MockOnboardingRemoteDataSource,
    private val sessionRepository: SessionRepository,
) : OnboardingRepository {

    override suspend fun submitOnboarding(request: OnboardSubmissionRequest): OnboardSubmissionResponse {
        val response = remoteDataSource.submitOnboarding(request)
        if (response.success) {
            sessionRepository.setOnboardingCompleted(true)
        }
        return response
    }

    override suspend fun isOnboardingCompleted(): Boolean {
        return sessionRepository.isOnboardingCompleted()
    }

    override suspend fun resetTestOnboardingState() {
        sessionRepository.setOnboardingCompleted(false)
    }
}
