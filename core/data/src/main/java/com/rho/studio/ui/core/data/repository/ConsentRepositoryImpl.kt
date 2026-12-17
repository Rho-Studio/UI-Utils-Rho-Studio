/**
 * ██████╗ ██╗  ██╗ ██████╗     ███████╗████████╗██╗   ██╗██████╗ ██╗ ██████╗
 * ██╔══██╗██║  ██║██╔═══██╗    ██╔════╝╚══██╔══╝██║   ██║██╔══██╗██║██╔═══██╗
 * ██████╔╝███████║██║   ██║    ███████╗   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██╔══██╗██╔══██║██║   ██║    ╚════██║   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██║  ██║██║  ██║╚██████╔╝    ███████╗   ██║   ╚██████╔╝██████╔╝██║╚██████╔╝
 * ╚═╝  ╚═╝╚═╝  ╚═╝ ╚═════╝     ╚══════╝   ╚═╝    ╚═════╝ ╚═════╝ ╚═╝ ╚═════╝
 * ============================================================================
 * File:         ConsentRepositoryImpl.kt
 * Author:       Alexis Tercero
 * Email:        alexis.tercero@rho.studio
 * Date:         2026-12-17
 * ============================================================================
 * Description:
 *      Implementation of ConsentRepository delegating
 *      API operations to MockConsentsRemoteDataSource.
 * ============================================================================
 */
package com.rho.studio.ui.core.data.repository

import com.rho.studio.ui.core.data.remote.MockConsentsRemoteDataSource
import com.rho.studio.ui.core.domain.model.ConsentRequest
import com.rho.studio.ui.core.domain.model.PrivacyNotice
import com.rho.studio.ui.core.domain.repository.ConsentRepository
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of [ConsentRepository] using mock consents remote endpoints.
 */
@Singleton
class ConsentRepositoryImpl @Inject constructor(
    private val remoteDataSource: MockConsentsRemoteDataSource,
) : ConsentRepository {

    override suspend fun getActivePrivacyNotice(locale: String): PrivacyNotice {
        return remoteDataSource.getActivePrivacyNotice(locale)
    }

    override suspend fun submitConsent(request: ConsentRequest): Boolean {
        return remoteDataSource.submitConsent(request)
    }
}
