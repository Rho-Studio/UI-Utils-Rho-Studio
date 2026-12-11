/**
 * ██████╗ ██╗  ██╗ ██████╗     ███████╗████████╗██╗   ██╗██████╗ ██╗ ██████╗
 * ██╔══██╗██║  ██║██╔═══██╗    ██╔════╝╚══██╔══╝██║   ██║██╔══██╗██║██╔═══██╗
 * ██████╔╝███████║██║   ██║    ███████╗   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██╔══██╗██╔══██║██║   ██║    ╚════██║   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██║  ██║██║  ██║╚██████╔╝    ███████╗   ██║   ╚██████╔╝██████╔╝██║╚██████╔╝
 * ╚═╝  ╚═╝╚═╝  ╚═╝ ╚═════╝     ╚══════╝   ╚═╝    ╚═════╝ ╚═════╝ ╚═╝ ╚═════╝
 *
 * ============================================================================
 * File:         ConsentRequest.kt
 * Author:       Alexis Tercero
 * Email:        alexis.tercero@rho.studio
 * Date:         2026-12-11
 * ============================================================================
 * Description:
 *      Domain entity representing express legal consent submission payload
 *      under LFPDPPP Art. 7 & 15 regulations.
 * ============================================================================
 */
package com.rho.studio.ui.core.domain.model

/**
 * Domain entity representing express privacy notice consent submission payload.
 *
 * @property noticeId Target privacy notice identifier.
 * @property isAccepted Acceptance boolean state.
 * @property consentType Type of consent granted (defaults to "express").
 * @property timestamp Epoch timestamp when consent was granted.
 */
data class ConsentRequest(
    val noticeId: String,
    val isAccepted: Boolean,
    val consentType: String = "express",
    val timestamp: Long = System.currentTimeMillis(),
)
