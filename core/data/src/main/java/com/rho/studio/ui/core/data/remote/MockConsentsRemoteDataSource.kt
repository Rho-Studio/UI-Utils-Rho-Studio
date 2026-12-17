/**
 * ██████╗ ██╗  ██╗ ██████╗     ███████╗████████╗██╗   ██╗██████╗ ██╗ ██████╗
 * ██╔══██╗██║  ██║██╔═══██╗    ██╔════╝╚══██╔══╝██║   ██║██╔══██╗██║██╔═══██╗
 * ██████╔╝███████║██║   ██║    ███████╗   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██╔══██╗██╔══██║██║   ██║    ╚════██║   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██║  ██║██║  ██║╚██████╔╝    ███████╗   ██║   ╚██████╔╝██████╔╝██║╚██████╔╝
 * ╚═╝  ╚═╝╚═╝  ╚═╝ ╚═════╝     ╚══════╝   ╚═╝    ╚═════╝ ╚═════╝ ╚═╝ ╚═════╝
 *
 * ============================================================================
 * File:         MockConsentsRemoteDataSource.kt
 * Author:       Alexis Tercero
 * Email:        alexis.tercero@rho.studio
 * Date:         2026-12-17
 * ============================================================================
 * Description:
 *      Mock remote data source simulating GET /api/v1/consents/notices and
 *      POST /api/v1/consents endpoints.
 * ============================================================================
 */
package com.rho.studio.ui.core.data.remote

import com.rho.studio.ui.core.domain.model.ConsentRequest
import com.rho.studio.ui.core.domain.model.PrivacyNotice
import kotlinx.coroutines.delay
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Mock remote data source providing simulated HTTP responses for consents endpoints.
 */
@Singleton
class MockConsentsRemoteDataSource @Inject constructor() {

    suspend fun getActivePrivacyNotice(locale: String): PrivacyNotice {
        // Simulate network latency for GET /api/v1/consents/notices?locale=es-MX
        delay(400)
        val noticeLocale = if (locale.isBlank()) "es-MX" else locale
        return PrivacyNotice(
            id = "NOTICE-MX-2026-V1",
            title = "Aviso de Privacidad Integral Rho Studio",
            content = "En cumplimiento con la Ley Federal de Protección de Datos Personales en Posesión de los Particulares (LFPDPPP Art. 7 y 15), Rho Studio recaba y protege sus datos financieros, RFC y CURP exclusivamente para la verificación de identidad, prevención de lavado de dinero y la prestación de servicios financieros digitales.",
            version = "2026.1.0",
            locale = noticeLocale,
        )
    }

    suspend fun submitConsent(request: ConsentRequest): Boolean {
        // Simulate network latency for POST /api/v1/consents
        delay(300)
        return request.isAccepted
    }
}
