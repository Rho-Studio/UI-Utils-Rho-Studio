/**
 * ██████╗ ██╗  ██╗ ██████╗     ███████╗████████╗██╗   ██╗██████╗ ██╗ ██████╗
 * ██╔══██╗██║  ██║██╔═══██╗    ██╔════╝╚══██╔══╝██║   ██║██╔══██╗██║██╔═══██╗
 * ██████╔╝███████║██║   ██║    ███████╗   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██╔══██╗██╔══██║██║   ██║    ╚════██║   ██║   ██║   ██║██║  ██║██║██╔═══██╗
 * ██║  ██║██║  ██║╚██████╔╝    ███████╗   ██║   ╚██████╔╝██████╔╝██║╚██████╔╝
 * ╚═╝  ╚═╝╚═╝  ╚═╝ ╚═════╝     ╚══════╝   ╚═╝    ╚═════╝ ╚═════╝ ╚═╝ ╚═════╝
 *
 * ============================================================================
 * File:         CompleteOnboardingUseCaseTest.kt
 * Author:       Alexis Tercero
 * Email:        alexis.tercero@rho.studio
 * Date:         2026-12-14
 * ============================================================================
 * Description:
 *      Unit test suite verifying CompleteOnboardingUseCase domain logic.
 * ============================================================================
 */
package com.rho.studio.ui.core.domain.usecase

import com.rho.studio.ui.core.domain.model.Result
import com.rho.studio.ui.core.domain.repository.SessionRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class CompleteOnboardingUseCaseTest {

    private lateinit var repository: SessionRepository
    private lateinit var useCase: CompleteOnboardingUseCase

    @Before
    fun setUp() {
        repository = mockk(relaxed = true)
        useCase = CompleteOnboardingUseCase(repository)
    }

    @Test
    fun `invokes setOnboardingCompleted true on repository and returns success`() = runBlocking {
        coEvery { repository.setOnboardingCompleted(true) } returns Unit

        val result = useCase(Unit)

        assertTrue(result is Result.Success)
        assertEquals(true, (result as Result.Success).data)
        coVerify { repository.setOnboardingCompleted(true) }
    }
}
