/**
 * ██████╗ ██╗  ██╗ ██████╗     ███████╗████████╗██╗   ██╗██████╗ ██╗ ██████╗
 * ██╔══██╗██║  ██║██╔═══██╗    ██╔════╝╚══██╔══╝██║   ██║██╔══██╗██║██╔═══██╗
 * ██████╔╝███████║██║   ██║    ███████╗   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██╔══██╗██╔══██║██║   ██║    ╚════██║   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██║  ██║██║  ██║╚██████╔╝    ███████╗   ██║   ╚██████╔╝██████╔╝██║╚██████╔╝
 * ╚═╝  ╚═╝╚═╝  ╚═╝ ╚═════╝     ╚══════╝   ╚═╝    ╚═════╝ ╚═════╝ ╚═╝ ╚═════╝
 *
 * ============================================================================
 * File:         KycFormValidationTest.kt
 * Author:       Alexis Tercero
 * Email:        alexis.tercero@rho.studio
 * Date:         2026-12-17
 * ============================================================================
 * Description:
 *      Unit test suite verifying Mexican RFC (13) and CURP (18) inline regex validation.
 * ============================================================================
 */
package com.rho.studio.ui.features.onboarding

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class KycFormValidationTest {

    @Test
    fun `isValidRfc accepts valid 13 character Mexican RFC`() {
        assertTrue(isValidRfc("XAXX010101000"))
        assertTrue(isValidRfc("TERA950101XYZ"))
    }

    @Test
    fun `isValidRfc rejects invalid RFC strings`() {
        assertFalse(isValidRfc("INVALID_RFC"))
        assertFalse(isValidRfc("XAXX01010")) // Too short
        assertFalse(isValidRfc("1234567890123")) // Digits only
    }

    @Test
    fun `isValidCurp accepts valid 18 character Mexican CURP`() {
        assertTrue(isValidCurp("XAXX010101HDFXXX01"))
        assertTrue(isValidCurp("TERA950101MDFXXX09"))
    }

    @Test
    fun `isValidCurp rejects invalid CURP strings`() {
        assertFalse(isValidCurp("INVALID_CURP"))
        assertFalse(isValidCurp("XAXX010101HDF")) // Too short
        assertFalse(isValidCurp("123456789012345678")) // Digits only
    }
}
