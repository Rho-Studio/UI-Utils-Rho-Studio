/**
 * ██████╗ ██╗  ██╗ ██████╗     ███████╗████████╗██╗   ██╗██████╗ ██╗ ██████╗
 * ██╔══██╗██║  ██║██╔═══██╗    ██╔════╝╚══██╔══╝██║   ██║██╔══██╗██║██╔═══██╗
 * ██████╔╝███████║██║   ██║    ███████╗   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██╔══██╗██╔══██║██║   ██║    ╚════██║   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██║  ██║██║  ██║╚██████╔╝    ███████╗   ██║   ╚██████╔╝██████╔╝██║╚██████╔╝
 * ╚═╝  ╚═╝╚═╝  ╚═╝ ╚═════╝     ╚══════╝   ╚═╝    ╚═════╝ ╚═════╝ ╚═╝ ╚═════╝
 *
 * ============================================================================
 * File:         RouteSerializationTest.kt
 * Author:       Alexis Tercero
 * Email:        alexis.tercero@rho.studio
 * Date:         2026-12-04
 * ============================================================================
 * Description:
 *      Unit test suite verifying Kotlinx Serialization and Deserialization of
 *      AppRoute contract destinations.
 * ============================================================================
 */
package com.rho.studio.ui.core.ui.navigation

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test

class RouteSerializationTest {

    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun `verify LoginRoute serialization and deserialization`() {
        val route: AppRoute = AppRoute.LoginRoute
        val jsonString = json.encodeToString(route)
        val deserialized = json.decodeFromString<AppRoute>(jsonString)
        assertEquals(route, deserialized)
    }

    @Test
    fun `verify HomeRoute serialization and deserialization`() {
        val route: AppRoute = AppRoute.HomeRoute
        val jsonString = json.encodeToString(route)
        val deserialized = json.decodeFromString<AppRoute>(jsonString)
        assertEquals(route, deserialized)
    }

    @Test
    fun `verify ProfileRoute serialization and deserialization`() {
        val route: AppRoute = AppRoute.ProfileRoute
        val jsonString = json.encodeToString(route)
        val deserialized = json.decodeFromString<AppRoute>(jsonString)
        assertEquals(route, deserialized)
    }

    @Test
    fun `verify LoanDetailRoute serialization and deserialization with loanId payload`() {
        val route = AppRoute.LoanDetailRoute(loanId = "LOAN-2026-99")
        val jsonString = json.encodeToString(route)
        val deserialized = json.decodeFromString<AppRoute.LoanDetailRoute>(jsonString)
        assertEquals("LOAN-2026-99", deserialized.loanId)
        assertEquals(route, deserialized)
    }

    @Test
    fun `verify BalanceRoute serialization and deserialization`() {
        val route: AppRoute = AppRoute.BalanceRoute
        val jsonString = json.encodeToString(route)
        val deserialized = json.decodeFromString<AppRoute>(jsonString)
        assertEquals(route, deserialized)
    }

    @Test
    fun `verify OnboardingWelcomeRoute serialization and deserialization`() {
        val route: AppRoute = AppRoute.OnboardingWelcomeRoute
        val jsonString = json.encodeToString(route)
        val deserialized = json.decodeFromString<AppRoute>(jsonString)
        assertEquals(route, deserialized)
    }

    @Test
    fun `verify ConsentNoticeRoute serialization and deserialization`() {
        val route: AppRoute = AppRoute.ConsentNoticeRoute
        val jsonString = json.encodeToString(route)
        val deserialized = json.decodeFromString<AppRoute>(jsonString)
        assertEquals(route, deserialized)
    }

    @Test
    fun `verify KycFormRoute serialization and deserialization`() {
        val route: AppRoute = AppRoute.KycFormRoute
        val jsonString = json.encodeToString(route)
        val deserialized = json.decodeFromString<AppRoute>(jsonString)
        assertEquals(route, deserialized)
    }

    @Test
    fun `verify KycSuccessRoute serialization and deserialization`() {
        val route: AppRoute = AppRoute.KycSuccessRoute
        val jsonString = json.encodeToString(route)
        val deserialized = json.decodeFromString<AppRoute>(jsonString)
        assertEquals(route, deserialized)
    }
}
