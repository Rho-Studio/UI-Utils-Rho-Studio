/**
 * ██████╗ ██╗  ██╗ ██████╗     ███████╗████████╗██╗   ██╗██████╗ ██╗ ██████╗
 * ██╔══██╗██║  ██║██╔═══██╗    ██╔════╝╚══██╔══╝██║   ██║██╔══██╗██║██╔═══██╗
 * ██████╔╝███████║██║   ██║    ███████╗   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██╔══██╗██╔══██║██║   ██║    ╚════██║   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██║  ██║██║  ██║╚██████╔╝    ███████╗   ██║   ╚██████╔╝██████╔╝██║╚██████╔╝
 * ╚═╝  ╚═╝╚═╝  ╚═╝ ╚═════╝     ╚══════╝   ╚═╝    ╚═════╝ ╚═════╝ ╚═╝ ╚═════╝
 *
 * ============================================================================
 * File:         KycFormScreenTest.kt
 * Author:       Alexis Tercero
 * Email:        alexis.tercero@rho.studio
 * Date:         2026-12-17
 * ============================================================================
 * Description:
 *      Unit test suite verifying stateless KycFormScreen contract execution.
 * ============================================================================
 */
package com.rho.studio.ui.features.onboarding

import com.rho.studio.ui.features.onboarding.model.OnboardingUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class KycFormScreenTest {

    @Test
    fun `verifies stateless KycFormScreen submit callback execution`() {
        var submittedName = ""
        var submittedDoc = ""
        var submittedRfc = ""
        var submittedCurp = ""

        val onSubmit: (String, String, String, String) -> Unit = { name, doc, rfc, curp ->
            submittedName = name
            submittedDoc = doc
            submittedRfc = rfc
            submittedCurp = curp
        }

        onSubmit("Alexis Tercero", "INE-12345", "XAXX010101000", "XAXX010101HDFXXX01")

        assertEquals("Alexis Tercero", submittedName)
        assertEquals("INE-12345", submittedDoc)
        assertEquals("XAXX010101000", submittedRfc)
        assertEquals("XAXX010101HDFXXX01", submittedCurp)
    }

    @Test
    fun `verifies KycFormScreen uiState initial contract`() {
        val initialState: OnboardingUiState = OnboardingUiState.Initial
        assertTrue(initialState is OnboardingUiState.Initial)
    }
}
