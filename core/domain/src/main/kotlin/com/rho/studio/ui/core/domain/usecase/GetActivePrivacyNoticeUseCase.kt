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
import javax.inject.Inject

/**
 * Interactor for retrieving the active legal privacy notice for user onboarding.
 */
class GetActivePrivacyNoticeUseCase @Inject constructor() : BaseUseCase<Unit, PrivacyNotice>() {

    override suspend fun execute(parameters: Unit): PrivacyNotice {
        return PrivacyNotice(
            id = "NOTICE-MX-2026-V1",
            title = "Aviso de Privacidad Integral Rho Studio",
            content = "En cumplimiento con la Ley Federal de Protección de Datos Personales en Posesión de los Particulares (LFPDPPP Art. 7 y 15), Rho Studio recaba y protege sus datos financieros, RFC y CURP exclusivamente para la verificación de identidad, prevención de lavado de dinero y la prestación de servicios financieros digitales.",
            version = "2026.1.0",
            locale = "es-MX",
        )
    }
}
