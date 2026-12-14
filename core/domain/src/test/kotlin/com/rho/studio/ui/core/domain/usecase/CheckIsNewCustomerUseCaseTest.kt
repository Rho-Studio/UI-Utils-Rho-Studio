/**
 * ██████╗ ██╗  ██╗ ██████╗     ███████╗████████╗██╗   ██╗██████╗ ██╗ ██████╗
 * ██╔══██╗██║  ██║██╔═══██╗    ██╔════╝╚══██╔══╝██║   ██║██╔══██╗██║██╔═══██╗
 * ██████╔╝███████║██║   ██║    ███████╗   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██╔══██╗██╔══██║██║   ██║    ╚════██║   ██║   ██║   ██║██║  ██║██║██╔═══██╗
 * ██║  ██║██║  ██║╚██████╔╝    ███████╗   ██║   ╚██████╔╝██████╔╝██║╚██████╔╝
 * ╚═╝  ╚═╝╚═╝  ╚═╝ ╚═════╝     ╚══════╝   ╚═╝    ╚═════╝ ╚═════╝ ╚═╝ ╚═════╝
 *
 * ============================================================================
 * File:         CheckIsNewCustomerUseCaseTest.kt
 * Author:       Alexis Tercero
 * Email:        alexis.tercero@rho.studio
 * Date:         2026-12-14
 * ============================================================================
 * Description:
 *      Unit test suite verifying CheckIsNewCustomerUseCase domain logic.
 * ============================================================================
 */
package com.rho.studio.ui.core.domain.usecase

import com.rho.studio.ui.core.domain.model.Result
import com.rho.studio.ui.core.domain.repository.SessionRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class CheckIsNewCustomerUseCaseTest {

    private lateinit var repository: SessionRepository
    private lateinit var useCase: CheckIsNewCustomerUseCase

    @Before
    fun setUp() {
        repository = mockk()
        useCase = CheckIsNewCustomerUseCase(repository)
    }

    @Test
    fun `returns true when onboarding is not completed (new customer)`() = runBlocking {
        coEvery { repository.isOnboardingCompleted() } returns false

        val result = useCase(Unit)

        assertTrue(result is Result.Success)
        assertEquals(true, (result as Result.Success).data)
    }

    @Test
    fun `returns false when onboarding is completed (returning user)`() = runBlocking {
        coEvery { repository.isOnboardingCompleted() } returns true

        val result = useCase(Unit)

        assertTrue(result is Result.Success)
        assertEquals(false, (result as Result.Success).data)
    }
}
