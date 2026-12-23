/**
 * ██████╗ ██╗  ██╗ ██████╗     ███████╗████████╗██╗   ██╗██████╗ ██╗ ██████╗
 * ██╔══██╗██║  ██║██╔═══██╗    ██╔════╝╚══██╔══╝██║   ██║██╔══██╗██║██╔═══██╗
 * ██████╔╝███████║██║   ██║    ███████╗   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██╔══██╗██╔══██║██║   ██║    ╚════██║   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██║  ██║██║  ██║╚██████╔╝    ███████╗   ██║   ╚██████╔╝██████╔╝██║╚██████╔╝
 * ╚═╝  ╚═╝╚═╝  ╚═╝ ╚═════╝     ╚══════╝   ╚═╝    ╚═════╝ ╚═════╝ ╚═╝ ╚═════╝
 *
 * ============================================================================
 * File:         FakeSessionRepository.kt
 * Author:       Alexis Tercero
 * Email:        alexis.tercero@rho.studio
 * Date:         2026-12-08
 * ============================================================================
 * Description:
 *      Stateful fake implementation of SessionRepository for unit and integration
 *      testing without DataStore disk I/O.
 * ============================================================================
 */
package com.rho.studio.ui.core.data.fakes

import com.rho.studio.ui.core.domain.model.User
import com.rho.studio.ui.core.domain.repository.SessionRepository

class FakeSessionRepository : SessionRepository {

    private var currentUser: User? = null
    private var onboardingCompleted: Boolean = false

    override suspend fun saveUser(user: User) {
        currentUser = user
    }

    override suspend fun getUser(): User? {
        return currentUser
    }

    override suspend fun clearSession() {
        currentUser = null
        onboardingCompleted = false
    }

    override suspend fun isOnboardingCompleted(): Boolean {
        return onboardingCompleted
    }

    override suspend fun setOnboardingCompleted(completed: Boolean) {
        onboardingCompleted = completed
    }
}
