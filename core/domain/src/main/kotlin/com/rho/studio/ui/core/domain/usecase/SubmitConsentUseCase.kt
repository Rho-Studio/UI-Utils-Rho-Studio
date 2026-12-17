/**
 * ██████╗ ██╗  ██╗ ██████╗     ███████╗████████╗██╗   ██╗██████╗ ██╗ ██████╗
 * ██╔══██╗██║  ██║██╔═══██╗    ██╔════╝╚══██╔══╝██║   ██║██╔══██╗██║██╔═══██╗
 * ██████╔╝███████║██║   ██║    ███████╗   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██╔══██╗██╔══██║██║   ██║    ╚════██║   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██║  ██║██║  ██║╚██████╔╝    ███████╗   ██║   ╚██████╔╝██████╔╝██║╚██████╔╝
 * ╚═╝  ╚═╝╚═╝  ╚═╝ ╚═════╝     ╚══════╝   ╚═╝    ╚═════╝ ╚═════╝ ╚═╝ ╚═════╝
 *
 * ============================================================================
 * File:         SubmitConsentUseCase.kt
 * Author:       Alexis Tercero
 * Email:        alexis.tercero@rho.studio
 * Date:         2026-12-11
 * ============================================================================
 * Description:
 *      Domain interactor submitting express consent for LFPDPPP compliance.
 * ============================================================================
 */
package com.rho.studio.ui.core.domain.usecase

import com.rho.studio.ui.core.domain.model.ConsentRequest
import com.rho.studio.ui.core.domain.repository.ConsentRepository
import javax.inject.Inject

/**
 * Interactor for submitting express privacy notice consent payload.
 */
class SubmitConsentUseCase @Inject constructor(
    private val repository: ConsentRepository,
) : BaseUseCase<ConsentRequest, Boolean>() {

    override suspend fun execute(parameters: ConsentRequest): Boolean {
        if (!parameters.isAccepted) {
            throw IllegalArgumentException("Express consent must be explicitly granted (LFPDPPP Art. 7).")
        }
        return repository.submitConsent(parameters)
    }
}
