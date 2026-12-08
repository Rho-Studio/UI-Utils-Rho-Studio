/**
 * ██████╗ ██╗  ██╗ ██████╗     ███████╗████████╗██╗   ██╗██████╗ ██╗ ██████╗
 * ██╔══██╗██║  ██║██╔═══██╗    ██╔════╝╚══██╔══╝██║   ██║██╔══██╗██║██╔═══██╗
 * ██████╔╝███████║██║   ██║    ███████╗   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██╔══██╗██╔══██║██║   ██║    ╚════██║   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██║  ██║██║  ██║╚██████╔╝    ███████╗   ██║   ╚██████╔╝██████╔╝██║╚██████╔╝
 * ╚═╝  ╚═╝╚═╝  ╚═╝ ╚═════╝     ╚══════╝   ╚═╝    ╚═════╝ ╚═════╝ ╚═╝ ╚═════╝
 *
 * ============================================================================
 * File:         FakeAuthRepository.kt
 * Author:       Alexis Tercero
 * Email:        alexis.tercero@rho.studio
 * Date:         2026-12-08
 * ============================================================================
 * Description:
 *      Stateful fake implementation of AuthRepository for unit and integration
 *      testing without external Firebase Auth service dependencies.
 * ============================================================================
 */
package com.rho.studio.ui.core.data.fakes

import com.rho.studio.ui.core.domain.model.Credentials
import com.rho.studio.ui.core.domain.model.User
import com.rho.studio.ui.core.domain.repository.AuthRepository

class FakeAuthRepository : AuthRepository {

    var shouldFail = false
    var failureException: Exception = Exception("Invalid credentials")

    override suspend fun login(credentials: Credentials): User {
        if (shouldFail) {
            throw failureException
        }
        return User(
            id = "Test-AuthMock",
            name = "Alexis Tercero",
            email = credentials.email,
        )
    }
}
