/**
 * ██████╗ ██╗  ██╗ ██████╗     ███████╗████████╗██╗   ██╗██████╗ ██╗ ██████╗
 * ██╔══██╗██║  ██║██╔═══██╗    ██╔════╝╚══██╔══╝██║   ██║██╔══██╗██║██╔═══██╗
 * ██████╔╝███████║██║   ██║    ███████╗   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██╔══██╗██╔══██║██║   ██║    ╚════██║   ██║   ██║   ██║██║  ██║██║██║   ██║
 * ██║  ██║██║  ██║╚██████╔╝    ███████╗   ██║   ╚██████╔╝██████╔╝██║╚██████╔╝
 * ╚═╝  ╚═╝╚═╝  ╚═╝ ╚═════╝     ╚══════╝   ╚═╝    ╚═════╝ ╚═════╝ ╚═╝ ╚═════╝
 *
 * ============================================================================
 * File:         PrivacyNotice.kt
 * Author:       Alexis Tercero
 * Email:        alexis.tercero@rho.studio
 * Date:         2026-12-11
 * ============================================================================
 * Description:
 *      Domain entity representing dynamic privacy notice and legal terms
 *      for user onboarding under Mexican LFPDPPP compliance rules.
 * ============================================================================
 */
package com.rho.studio.ui.core.domain.model

/**
 * Domain entity holding Privacy Notice legal terms and version metadata.
 *
 * @property id Unique business identifier for the privacy notice.
 * @property title Header title of the privacy notice.
 * @property content Full legal body text for review.
 * @property version Legal notice version string.
 * @property locale Target region locale string (defaults to "es-MX").
 */
data class PrivacyNotice(
    val id: String,
    val title: String,
    val content: String,
    val version: String,
    val locale: String = "es-MX",
)
