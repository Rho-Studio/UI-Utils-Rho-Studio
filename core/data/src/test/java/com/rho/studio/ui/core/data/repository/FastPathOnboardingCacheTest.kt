/** https://rho.studio/
 * ██████╗ ██╗  ██╗ ██████╗     ███████╗████████╗██╗   ██╗██████╗ ██╗ ██████╗
 * ██╔══██╗██║  ██║██╔═══██╗    ██╔════╝╚══██╔══╝██║   ██║██╔══██╗██║██╔═══██╗
 * ██████╔╝███████║██║   ██║    ███████╗   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██╔══██╗██╔══██║██║   ██║    ╚════██║   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██║  ██║██║  ██║╚██████╔╝    ███████║   ██║   ╚██████╔╝██████╔╝██║╚██████╔╝
 * ╚═╝  ╚═╝╚═╝  ╚═╝ ╚═════╝  ██ ╚══════╝   ╚═╝    ╚═════╝ ╚═════╝ ╚═╝ ╚═════╝
 * ============================================================================
 * File:         FastPathOnboardingCacheTest.kt
 * Author:       Alexis Tercero
 * Email:        alexis.tercero@rho.studio
 * Date:         2026-12-23
 * ============================================================================
 * Description:
 *      Unit test suite verifying in-memory fast-path onboarding cache operations.
 * ============================================================================
 */
package com.rho.studio.ui.core.data.repository

import com.rho.studio.ui.core.data.fakes.FakeSessionRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class FastPathOnboardingCacheTest {

    private lateinit var fakeRepository: FakeSessionRepository

    @Before
    fun setUp() {
        fakeRepository = FakeSessionRepository()
    }

    @Test
    fun `initial onboarding completed status is false`() = runBlocking {
        assertFalse(fakeRepository.isOnboardingCompleted())
    }

    @Test
    fun `setting onboarding completed updates status`() = runBlocking {
        fakeRepository.setOnboardingCompleted(true)
        assertTrue(fakeRepository.isOnboardingCompleted())
    }

    @Test
    fun `clearing session resets onboarding completed status`() = runBlocking {
        fakeRepository.setOnboardingCompleted(true)
        fakeRepository.clearSession()
        assertFalse(fakeRepository.isOnboardingCompleted())
    }
}
