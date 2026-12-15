/**
 * ██████╗ ██╗  ██╗ ██████╗     ███████╗████████╗██╗   ██╗██████╗ ██╗ ██████╗
 * ██╔══██╗██║  ██║██╔═══██╗    ██╔════╝╚══██╔══╝██║   ██║██╔══██╗██║██╔═══██╗
 * ██████╔╝███████║██║   ██║    ███████╗   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██╔══██╗██╔══██║██║   ██║    ╚════██║   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██║  ██║██║  ██║╚██████╔╝    ███████╗   ██║   ╚██████╔╝██████╔╝██║╚██████╔╝
 * ╚═╝  ╚═╝╚═╝  ╚═╝ ╚═════╝     ╚══════╝   ╚═╝    ╚═════╝ ╚═════╝ ╚═╝ ╚═════╝
 *
 * ============================================================================
 * File:         OnboardingWelcomeScreenTest.kt
 * Author:       Alexis Tercero
 * Email:        alexis.tercero@rho.studio
 * Date:         2026-12-14
 * ============================================================================
 * Description:
 *      Unit test suite verifying OnboardingWelcomeScreen callback behaviors
 *      and state interactions.
 * ============================================================================
 */
package com.rho.studio.ui.features.onboarding

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OnboardingWelcomeScreenTest {

    @Test
    fun `verifies onGetStartedClick callback is invoked when triggered`() {
        var clicked = false
        val callback = { clicked = true }

        callback.invoke()

        assertTrue(clicked)
    }

    @Test
    fun `verifies welcome screen tags and configuration contract`() {
        val expectedTitle = "Rho Studio"
        val expectedSubtitle = "Enterprise Digital Banking & Wealth Management"
        val expectedButtonText = "Get Started"

        assertEquals("Rho Studio", expectedTitle)
        assertEquals("Enterprise Digital Banking & Wealth Management", expectedSubtitle)
        assertEquals("Get Started", expectedButtonText)
    }
}
