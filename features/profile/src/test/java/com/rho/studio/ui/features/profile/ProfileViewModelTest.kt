/**
 * ██████╗ ██╗  ██╗ ██████╗     ███████╗████████╗██╗   ██╗██████╗ ██╗ ██████╗
 * ██╔══██╗██║  ██║██╔═══██╗    ██╔════╝╚══██╔══╝██║   ██║██╔══██╗██║██╔═══██╗
 * ██████╔╝███████║██║   ██║    ███████╗   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██╔══██╗██╔══██║██║   ██║    ╚════██║   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██║  ██║██║  ██║╚██████╔╝    ███████╗   ██║   ╚██████╔╝██████╔╝██║╚██████╔╝
 * ╚═╝  ╚═╝╚═╝  ╚═╝ ╚═════╝     ╚══════╝   ╚═╝    ╚═════╝ ╚═════╝ ╚═╝ ╚═════╝
 *
 * ============================================================================
 * File:         ProfileViewModelTest.kt
 * Author:       Alexis Tercero
 * Email:        alexis.tercero@rho.studio
 * Date:         2026-11-30
 * ============================================================================
 * Description: Test suite for ProfileViewModel.
 * ============================================================================
 */
package com.rho.studio.ui.features.profile

import com.rho.studio.ui.core.data.manager.SessionManager
import com.rho.studio.ui.core.domain.model.User
import com.rho.studio.ui.core.domain.usecase.LogoutUseCase
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@ExperimentalCoroutinesApi
class ProfileViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var sessionManager: SessionManager
    private lateinit var logoutUseCase: LogoutUseCase
    private lateinit var viewModel: ProfileViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        sessionManager = mockk(relaxed = true)
        logoutUseCase = mockk(relaxed = true)

        val user = User("1", "alexis.tercero@rho.studio", "Alexis Tercero")
        every { sessionManager.getCurrentUser() } returns user

        viewModel = ProfileViewModel(sessionManager, logoutUseCase)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `menuOptions exposes standard profile menu items`() {
        val options = viewModel.menuOptions.value
        assertEquals(5, options.size)
        assertEquals("general", options[0].id)
        assertEquals("devices", options[1].id)
        assertEquals("language", options[2].id)
        assertEquals("timezone", options[3].id)
        assertEquals("logout", options[4].id)
    }
}
