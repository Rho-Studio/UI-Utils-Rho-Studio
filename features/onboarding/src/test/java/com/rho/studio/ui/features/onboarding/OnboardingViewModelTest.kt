/**
 * ██████╗ ██╗  ██╗ ██████╗     ███████╗████████╗██╗   ██╗██████╗ ██╗ ██████╗
 * ██╔══██╗██║  ██║██╔═══██╗    ██╔════╝╚══██╔══╝██║   ██║██╔══██╗██║██╔═══██╗
 * ██████╔╝███████║██║   ██║    ███████╗   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██╔══██╗██╔══██║██║   ██║    ╚════██║   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██║  ██║██║  ██║╚██████╔╝    ███████╗   ██║   ╚██████╔╝██████╔╝██║╚██████╔╝
 * ╚═╝  ╚═╝╚═╝  ╚═╝ ╚═════╝     ╚══════╝   ╚═╝    ╚═════╝ ╚═════╝ ╚═╝ ╚═════╝
 *
 * ============================================================================
 * File:         OnboardingViewModelTest.kt
 * Author:       Alexis Tercero
 * Email:        alexis.tercero@rho.studio
 * Date:         2026-12-11
 * ============================================================================
 * Description:
 *      Unit test suite verifying OnboardingViewModel state emissions, validation
 *      rules (RFC/CURP), and interactor executions.
 * ============================================================================
 */
package com.rho.studio.ui.features.onboarding

import com.rho.studio.ui.core.domain.model.PrivacyNotice
import com.rho.studio.ui.core.domain.model.Result
import com.rho.studio.ui.core.domain.usecase.GetActivePrivacyNoticeUseCase
import com.rho.studio.ui.core.domain.usecase.SubmitConsentUseCase
import com.rho.studio.ui.core.domain.usecase.SubmitKycDataUseCase
import com.rho.studio.ui.features.onboarding.model.OnboardingUiState
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class OnboardingViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private lateinit var getActivePrivacyNoticeUseCase: GetActivePrivacyNoticeUseCase
    private lateinit var submitConsentUseCase: SubmitConsentUseCase
    private lateinit var submitKycDataUseCase: SubmitKycDataUseCase
    private lateinit var viewModel: OnboardingViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)

        getActivePrivacyNoticeUseCase = mockk()
        submitConsentUseCase = mockk()
        submitKycDataUseCase = mockk()

        viewModel = OnboardingViewModel(
            getActivePrivacyNoticeUseCase = getActivePrivacyNoticeUseCase,
            submitConsentUseCase = submitConsentUseCase,
            submitKycDataUseCase = submitKycDataUseCase,
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial uiState is OnboardingUiState Initial`() {
        assertEquals(OnboardingUiState.Initial, viewModel.uiState.value)
    }

    @Test
    fun `loadActivePrivacyNotice success emits PrivacyNoticeLoaded`() = runTest {
        val notice = PrivacyNotice(
            id = "NOTICE-1",
            title = "Aviso de Privacidad",
            content = "Contenido Legal LFPDPPP",
            version = "1.0",
        )
        coEvery { getActivePrivacyNoticeUseCase(Unit) } returns Result.Success(notice)

        viewModel.loadActivePrivacyNotice()
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state is OnboardingUiState.PrivacyNoticeLoaded)
        assertEquals(notice, (state as OnboardingUiState.PrivacyNoticeLoaded).notice)
    }

    @Test
    fun `submitConsent without express consent acceptance emits Error`() = runTest {
        viewModel.submitConsent(noticeId = "NOTICE-1", isAccepted = false)

        val state = viewModel.uiState.value
        assertTrue(state is OnboardingUiState.Error)
        assertEquals("Express consent is required under LFPDPPP Art. 7.", (state as OnboardingUiState.Error).message)
    }

    @Test
    fun `submitKycData with invalid RFC length emits Error`() = runTest {
        viewModel.submitKycData(
            fullName = "Alexis Tercero",
            documentNumber = "INE-12345",
            dateOfBirth = "1995-01-01",
            address = "CDMX",
            rfc = "INVALID_RFC", // Length != 13
            curp = "CURP12345678901234",
        )

        val state = viewModel.uiState.value
        assertTrue(state is OnboardingUiState.Error)
        assertEquals("RFC must be exactly 13 characters.", (state as OnboardingUiState.Error).message)
    }

    @Test
    fun `submitKycData with valid RFC and CURP calls UseCase and emits Success`() = runTest {
        coEvery { submitKycDataUseCase(any()) } returns Result.Success(true)

        viewModel.submitKycData(
            fullName = "Alexis Tercero",
            documentNumber = "INE-12345",
            dateOfBirth = "1995-01-01",
            address = "CDMX",
            rfc = "XAXX010101000", // 13 chars
            curp = "XAXX010101HDFXXX01", // 18 chars
        )
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(OnboardingUiState.Success, viewModel.uiState.value)
    }
}
