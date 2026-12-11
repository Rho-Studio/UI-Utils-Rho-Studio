/**
 * ██████╗ ██╗  ██╗ ██████╗     ███████╗████████╗██╗   ██╗██████╗ ██╗ ██████╗
 * ██╔══██╗██║  ██║██╔═══██╗    ██╔════╝╚══██╔══╝██║   ██║██╔══██╗██║██╔═══██╗
 * ██████╔╝███████║██║   ██║    ███████╗   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██╔══██╗██╔══██║██║   ██║    ╚════██║   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██║  ██║██║  ██║╚██████╔╝    ███████║   ██║   ╚██████╔╝██████╔╝██║╚██████╔╝
 * ╚═╝  ╚═╝╚═╝  ╚═╝ ╚═════╝     ╚══════╝   ╚═╝    ╚═════╝ ╚═════╝ ╚═╝ ╚═════╝
 *
 * ==========================================================================
 * File:         DaggerGraphTest.kt
 * Author:       Alexis Tercero
 * Email:        alexis.tercero@rho.studio
 * Date:         2026-08-25
 * ==========================================================================
 * Description: Test suite for Dagger graph integrity.
 *              Verifies that all components and modules are correctly wired
 *              and that the scoped lifecycle of components is maintained.
 * ==========================================================================
 */
package com.rho.studio.ui.di

import android.content.Context
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.auth.FirebaseAuth
import com.rho.studio.ui.features.onboarding.OnboardingViewModel
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

class DaggerGraphTest {

    @Before
    fun setUp() {
        mockkStatic(FirebaseAuth::class)
        every { FirebaseAuth.getInstance() } returns mockk(relaxed = true)

        mockkStatic(FirebaseAnalytics::class)
        every { FirebaseAnalytics.getInstance(any()) } returns mockk(relaxed = true)
    }

    @Test
    fun `verify Dagger graph initialization`() {
        val mockContext = mockk<Context>(relaxed = true)
        
        // Initialize ComponentManager
        ComponentManager.init(mockContext)
        
        val appComponent = ComponentManager.getAppComponent()
        assertNotNull(appComponent)
        assertNotNull(appComponent.viewModelFactory())
        
        // Verify CoreComponent exposures
        val coreComponent = appComponent.coreComponent()
        assertNotNull(coreComponent)
        assertNotNull(coreComponent.sessionManager())
        assertNotNull(coreComponent.authRepository())
    }

    @Test
    fun `verify UserComponent lifecycle and memory binary purge on destroy`() {
        val mockContext = mockk<Context>(relaxed = true)
        ComponentManager.init(mockContext)
        
        val userComponent = ComponentManager.createUserComponent()
        assertNotNull(userComponent)
        assertNotNull(userComponent.viewModelFactory())
        assertNotNull(userComponent.viewModelFactory().create(OnboardingViewModel::class.java))
        
        ComponentManager.destroyUserComponent()
        assertNull(ComponentManager.getUserComponent())
    }
}
