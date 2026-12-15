/**
 * ██████╗ ██╗  ██╗ ██████╗     ███████╗████████╗██╗   ██╗██████╗ ██╗ ██████╗
 * ██╔══██╗██║  ██║██╔═══██╗    ██╔════╝╚══██╔══╝██║   ██║██╔══██╗██║██╔═══██╗
 * ██████╔╝███████║██║   ██║    ███████╗   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██╔══██╗██╔══██║██║   ██║    ╚════██║   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██║  ██║██║  ██║╚██████╔╝    ███████╗   ██║   ╚██████╔╝██████╔╝██║╚██████╔╝
 * ╚═╝  ╚═╝╚═╝  ╚═╝ ╚═════╝     ╚══════╝   ╚═╝    ╚═════╝ ╚═════╝ ╚═╝ ╚═════╝
 *
 * ============================================================================
 * File:         SubmitOnboardingUseCaseTest.kt
 * Author:       Alexis Tercero
 * Email:        alexis.tercero@rho.studio
 * Date:         2026-12-15
 * ============================================================================
 * Description:
 *      Unit test suite verifying SubmitOnboardingUseCase domain interactor.
 * ============================================================================
 */
package com.rho.studio.ui.core.domain.usecase

import com.rho.studio.ui.core.domain.model.OnboardSubmissionRequest
import com.rho.studio.ui.core.domain.model.OnboardSubmissionResponse
import com.rho.studio.ui.core.domain.model.Result
import com.rho.studio.ui.core.domain.repository.OnboardingRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class SubmitOnboardingUseCaseTest {

    private lateinit var repository: OnboardingRepository
    private lateinit var useCase: SubmitOnboardingUseCase

    @Before
    fun setUp() {
        repository = mockk()
        useCase = SubmitOnboardingUseCase(repository)
    }

    @Test
    fun `submits onboarding request to repository and returns success response`() = runBlocking {
        val request = OnboardSubmissionRequest(
            fullName = "Alexis Tercero",
            documentNumber = "INE-9999",
            rfc = "XAXX010101000",
            curp = "XAXX010101HDFXXX01",
            isCompleted = true,
        )
        val expectedResponse = OnboardSubmissionResponse(
            success = true,
            onboardId = "ONB-12345",
            message = "Onboarding completed successfully",
        )

        coEvery { repository.submitOnboarding(request) } returns expectedResponse

        val result = useCase(request)

        assertTrue(result is Result.Success)
        assertEquals(expectedResponse, (result as Result.Success).data)
    }
}
