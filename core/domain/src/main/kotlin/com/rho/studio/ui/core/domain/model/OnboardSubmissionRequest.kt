/**
 * ██████╗ ██╗  ██╗ ██████╗     ███████╗████████╗██╗   ██╗██████╗ ██╗ ██████╗
 * ██╔══██╗██║  ██║██╔═══██╗    ██╔════╝╚══██╔══╝██║   ██║██╔══██╗██║██╔═══██╗
 * ██████╔╝███████║██║   ██║    ███████╗   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██╔══██╗██╔══██║██║   ██║    ╚════██║   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██║  ██║██║  ██║╚██████╔╝    ███████╗   ██║   ╚██████╔╝██████╔╝██║╚██████╔╝
 * ╚═╝  ╚═╝╚═╝  ╚═╝ ╚═════╝     ╚══════╝   ╚═╝    ╚═════╝ ╚═════╝ ╚═╝ ╚═════╝
 * ============================================================================
 * File:         OnboardSubmissionRequest.kt
 * Author:       Alexis Tercero
 * Email:        alexis.tercero@rho.studio
 * Date:         2026-12-15
 * ============================================================================
 * Description:
 *      Domain payload entity submitted to POST /api/v1/RhoStudioOnboard backend service.
 * ============================================================================
 */
package com.rho.studio.ui.core.domain.model

/**
 * Domain request payload for customer onboarding submission.
 *
 * @property fullName Full legal name of the applicant.
 * @property documentNumber Government issued document number (e.g. INE).
 * @property rfc Mexican RFC tax identification.
 * @property curp Mexican CURP population code.
 * @property isCompleted Flag confirming onboarding completion (defaults to true).
 * @property timestamp Submission epoch timestamp.
 */
data class OnboardSubmissionRequest(
    val fullName: String,
    val documentNumber: String,
    val rfc: String,
    val curp: String,
    val isCompleted: Boolean = true,
    val timestamp: Long = System.currentTimeMillis(),
)
