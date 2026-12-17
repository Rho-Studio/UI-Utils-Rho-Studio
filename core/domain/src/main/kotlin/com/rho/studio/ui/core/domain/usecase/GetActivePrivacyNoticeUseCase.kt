/**
 * ██████╗ ██╗  ██╗ ██████╗     ███████╗████████╗██╗   ██╗██████╗ ██╗ ██████╗
 * ██╔══██╗██║  ██║██╔═══██╗    ██╔════╝╚══██╔══╝██║   ██║██╔══██╗██║██╔═══██╗
 * ██████╔╝███████║██║   ██║    ███████╗   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██╔══██╗██╔══██║██║   ██║    ╚════██║   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██║  ██║██║  ██║╚██████╔╝    ███████╗   ██║   ╚██████╔╝██████╔╝██║╚██████╔╝
 * ╚═╝  ╚═╝╚═╝  ╚═╝ ╚═════╝     ╚══════╝   ╚═╝    ╚═════╝ ╚═════╝ ╚═╝ ╚═════╝
 *
 * ============================================================================
 * File:         GetActivePrivacyNoticeUseCase.kt
 * Author:       Alexis Tercero
 * Email:        alexis.tercero@rho.studio
 * Date:         2026-12-11
 * ============================================================================
 * Description:
 *      Domain interactor fetching active privacy notice terms under LFPDPPP.
 * ============================================================================
 */
package com.rho.studio.ui.core.domain.usecase

import com.rho.studio.ui.core.domain.model.PrivacyNotice
import com.rho.studio.ui.core.domain.repository.ConsentRepository
import javax.inject.Inject

/**
 * Interactor for retrieving the active legal privacy notice for user onboarding.
 *
 * Accept input parameter `locale: String` (defaults to "es-MX").
 */
class GetActivePrivacyNoticeUseCase @Inject constructor(
    private val repository: ConsentRepository,
) : BaseUseCase<String, PrivacyNotice>() {

    override suspend fun execute(parameters: String): PrivacyNotice {
        val targetLocale = parameters.ifBlank { "es-MX" }
        return repository.getActivePrivacyNotice(targetLocale)
    }
}
