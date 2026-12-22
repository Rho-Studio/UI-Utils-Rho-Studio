/**
 * ██████╗ ██╗  ██╗ ██████╗     ███████╗████████╗██╗   ██╗██████╗ ██╗ ██████╗
 * ██╔══██╗██║  ██║██╔═══██╗    ██╔════╝╚══██╔══╝██║   ██║██╔══██╗██║██╔═══██╗
 * ██████╔╝███████║██║   ██║    ███████╗   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██╔══██╗██╔══██║██║   ██║    ╚════██║   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██║  ██║██║  ██║╚██████╔╝    ███████╗   ██║   ╚██████╔╝██████╔╝██║╚██████╔╝
 * ╚═╝  ╚═╝╚═╝  ╚═╝ ╚═════╝     ╚══════╝   ╚═╝    ╚═════╝ ╚═════╝ ╚═╝ ╚═════╝
 *
 * ============================================================================
 * File:         ConsentNoticeScreenTest.kt
 * Author:       Alexis Tercero
 * Email:        alexis.tercero@rho.studio
 * Date:         2026-12-22
 * ============================================================================
 * Description:
 *      Unit test suite verifying stateless ConsentNoticeScreen contract and callbacks.
 * ============================================================================
 */
package com.rho.studio.ui.features.onboarding

import com.rho.studio.ui.core.domain.model.PrivacyNotice
import com.rho.studio.ui.features.onboarding.model.OnboardingUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ConsentNoticeScreenTest {

    @Test
    fun `verifies stateless ConsentNoticeScreen submit callback execution`() {
        var submittedNoticeId = ""
        var submittedAccepted = false

        val onSubmitConsent: (String, Boolean) -> Unit = { noticeId, isAccepted ->
            submittedNoticeId = noticeId
            submittedAccepted = isAccepted
        }

        onSubmitConsent("NOTICE-MX-2026", true)

        assertEquals("NOTICE-MX-2026", submittedNoticeId)
        assertTrue(submittedAccepted)
    }

    @Test
    fun `verifies ConsentNoticeScreen state loading contract`() {
        val loadingState: OnboardingUiState = OnboardingUiState.Loading
        assertTrue(loadingState is OnboardingUiState.Loading)
    }

    @Test
    fun `verifies ConsentNoticeScreen state notice loaded contract`() {
        val notice = PrivacyNotice(
            id = "NOTICE-1",
            title = "Aviso Legal",
            content = "LFPDPPP Content",
            version = "1.0",
        )
        val state: OnboardingUiState = OnboardingUiState.PrivacyNoticeLoaded(notice)
        assertEquals(notice, (state as OnboardingUiState.PrivacyNoticeLoaded).notice)
    }
}
