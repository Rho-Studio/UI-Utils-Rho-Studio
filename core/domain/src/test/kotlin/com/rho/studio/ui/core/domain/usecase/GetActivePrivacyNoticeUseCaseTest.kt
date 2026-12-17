/**
 * ██████╗ ██╗  ██╗ ██████╗     ███████╗████████╗██╗   ██╗██████╗ ██╗ ██████╗
 * ██╔══██╗██║  ██║██╔═══██╗    ██╔════╝╚══██╔══╝██║   ██║██╔══██╗██║██╔═══██╗
 * ██████╔╝███████║██║   ██║    ███████╗   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██╔══██╗██╔══██║██║   ██║    ╚════██║   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██║  ██║██║  ██║╚██████╔╝    ███████╗   ██║   ╚██████╔╝██████╔╝██║╚██████╔╝
 * ╚═╝  ╚═╝╚═╝  ╚═╝ ╚═════╝     ╚══════╝   ╚═╝    ╚═════╝ ╚═════╝ ╚═╝ ╚═════╝
 * ============================================================================
 * File:         GetActivePrivacyNoticeUseCaseTest.kt
 * Author:       Alexis Tercero
 * Email:        alexis.tercero@rho.studio
 * Date:         2026-12-17
 * ============================================================================
 * Description:
 *      Unit test suite verifying GetActivePrivacyNoticeUseCase domain logic.
 * ============================================================================
 */
package com.rho.studio.ui.core.domain.usecase

import com.rho.studio.ui.core.domain.model.PrivacyNotice
import com.rho.studio.ui.core.domain.model.Result
import com.rho.studio.ui.core.domain.repository.ConsentRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class GetActivePrivacyNoticeUseCaseTest {

    private lateinit var repository: ConsentRepository
    private lateinit var useCase: GetActivePrivacyNoticeUseCase

    @Before
    fun setUp() {
        repository = mockk()
        useCase = GetActivePrivacyNoticeUseCase(repository)
    }

    @Test
    fun `fetches active privacy notice for es-MX locale`() = runBlocking {
        val notice = PrivacyNotice(
            id = "NOTICE-1",
            title = "Aviso de Privacidad Integral",
            content = "Contenido LFPDPPP",
            version = "1.0",
            locale = "es-MX",
        )

        coEvery { repository.getActivePrivacyNotice("es-MX") } returns notice

        val result = useCase("es-MX")

        assertTrue(result is Result.Success)
        assertEquals(notice, (result as Result.Success).data)
    }
}
