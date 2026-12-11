/**
 * ██████╗ ██╗  ██╗ ██████╗     ███████╗████████╗██╗   ██╗██████╗ ██╗ ██████╗
 * ██╔══██╗██║  ██║██╔═══██╗    ██╔════╝╚══██╔══╝██║   ██║██╔══██╗██║██╔═══██╗
 * ██████╔╝███████║██║   ██║    ███████╗   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██╔══██╗██╔══██║██║   ██║    ╚════██║   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██║  ██║██║  ██║╚██████╔╝    ███████╗   ██║   ╚██████╔╝██████╔╝██║╚██████╔╝
 * ╚═╝  ╚═╝╚═╝  ╚═╝ ╚═════╝     ╚══════╝   ╚═╝    ╚═════╝ ╚═════╝ ╚═╝ ╚═════╝
 *
 * ============================================================================
 * File:         SubmitKycDataUseCase.kt
 * Author:       Alexis Tercero
 * Email:        alexis.tercero@rho.studio
 * Date:         2026-12-11
 * ============================================================================
 * Description:
 *      Domain interactor submitting customer identity KYC data (RFC/CURP).
 * ============================================================================
 */
package com.rho.studio.ui.core.domain.usecase

import com.rho.studio.ui.core.domain.model.KycData
import javax.inject.Inject

/**
 * Interactor for submitting customer identity verification data.
 */
class SubmitKycDataUseCase @Inject constructor() : BaseUseCase<KycData, Boolean>() {

    override suspend fun execute(parameters: KycData): Boolean {
        if (parameters.fullName.isBlank()) {
            throw IllegalArgumentException("Full name cannot be blank.")
        }
        if (parameters.rfc.isNotBlank() && parameters.rfc.length != 13) {
            throw IllegalArgumentException("RFC must be exactly 13 characters.")
        }
        if (parameters.curp.isNotBlank() && parameters.curp.length != 18) {
            throw IllegalArgumentException("CURP must be exactly 18 characters.")
        }
        return true
    }
}
